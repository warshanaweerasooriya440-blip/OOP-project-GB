package com.feedback.admin.web;

import com.feedback.admin.domain.Domain.FeedbackSession;
import com.feedback.admin.service.Services.QuestionBankService;
import com.feedback.admin.service.Services.SessionService;
import com.feedback.admin.stub.Stubs.MCQ;
import com.feedback.admin.stub.Stubs.Questions;
import com.feedback.admin.stub.Stubs.Rate_type_question;
import com.feedback.analysis.AnalysisEngine;
import com.feedback.analysis.CategoryQuestionResult;
import com.feedback.analysis.RatingQuestionResult;
import com.feedback.analysis.noResponseException;
import com.feedback.database.DatabaseConnection;
import com.feedback.database.FeedbackDatabaseRepository;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

/**
 * Dynamic student feedback web form wired directly to:
 *   1) G77 SessionService & QuestionBankService (loads assigned/default questions)
 *   2) G18 FeedbackDatabaseRepository (saves anonymous answers into G18_learning.db)
 *   3) G9 AnalysisEngine (reads saved answers back from G18_learning.db and computes stats)
 */
@Controller
public class FeedbackWebController {

    private final SessionService sessionService;
    private final QuestionBankService questionBankService;
    private final FeedbackDatabaseRepository dbRepo = new FeedbackDatabaseRepository(new DatabaseConnection());
    private final AnalysisEngine analysisEngine = new AnalysisEngine();

    public FeedbackWebController(SessionService sessionService, QuestionBankService questionBankService) {
        this.sessionService = sessionService;
        this.questionBankService = questionBankService;
    }

    public record FormQuestion(
            String id,
            String text,
            String section,
            String type,
            boolean required,
            List<String> options
    ) {}

    public record LiveStat(
            String questionId,
            String questionText,
            String type,
            int count,
            String summary
    ) {}

    @GetMapping("/feedback")
    public String showForm(@RequestParam(name = "session", defaultValue = "SES-0001") String sessionId,
                           Model model) {
        List<FormQuestion> formQuestions = loadQuestionsForSession(sessionId);
        model.addAttribute("sessionId", sessionId);
        model.addAttribute("questions", formQuestions);
        model.addAttribute("submitted", false);
        return "feedback";
    }

    @PostMapping("/feedback")
    public String submitForm(@RequestParam(name = "session") String sessionId,
                             @RequestParam Map<String, String> allParams,
                             Model model) {
        List<FormQuestion> formQuestions = loadQuestionsForSession(sessionId);

        Map<String, Integer> ratings = new LinkedHashMap<>();
        Map<String, String> mcqLetters = new LinkedHashMap<>();
        Map<String, String> mcqTexts = new LinkedHashMap<>();
        Map<String, String> textComments = new LinkedHashMap<>();
        Map<String, String> prompts = new LinkedHashMap<>();
        Map<String, String> sections = new LinkedHashMap<>();

        for (FormQuestion q : formQuestions) {
            prompts.put(q.id(), q.text());
            sections.put(q.id(), q.section());
            String value = allParams.get("q_" + q.id());
            if (value == null || value.isBlank()) {
                continue;
            }
            switch (q.type()) {
                case "RATING" -> {
                    try {
                        int rating = Integer.parseInt(value.trim());
                        if (rating >= 1 && rating <= 5) {
                            ratings.put(q.id(), rating);
                        }
                    } catch (NumberFormatException ignored) { }
                }
                case "MCQ" -> {
                    int idx = q.options().indexOf(value.trim());
                    String letter = idx >= 0 ? String.valueOf((char) ('a' + idx)) : "a";
                    mcqLetters.put(q.id(), letter);
                    mcqTexts.put(q.id(), value.trim());
                }
                default -> textComments.put(q.id(), value.trim());
            }
        }

        int totalCount = 0;
        List<LiveStat> liveStats = new ArrayList<>();

        try {
            // 1. Save anonymous submission into G18_learning.db
            dbRepo.saveAnonymousSubmission(
                    sessionId, ratings, mcqLetters, mcqTexts, textComments, prompts, sections);

            // 2. Read back from G18_learning.db and calculate with G9 AnalysisEngine
            totalCount = dbRepo.getResponseCount(sessionId);
            for (FormQuestion q : formQuestions) {
                if ("RATING".equals(q.type())) {
                    List<Integer> dbRatings = dbRepo.getRatingAnswers(sessionId, q.id());
                    if (!dbRatings.isEmpty()) {
                        RatingQuestionResult r = (RatingQuestionResult) analysisEngine.analyzeQuestion(
                                q.id(), "RATING", dbRatings);
                        String summary = String.format("Mean: %.2f | Median: %.2f | Mode: %d | StdDev: %.2f",
                                r.getMean(), r.getMedian(), r.getMode(), r.getstandardDeviation());
                        liveStats.add(new LiveStat(q.id(), q.text(), q.type(), r.getResponseCount(), summary));
                    }
                } else if ("MCQ".equals(q.type())) {
                    List<Object> dbChoices = dbRepo.getMcqAnswers(sessionId, q.id());
                    if (!dbChoices.isEmpty()) {
                        CategoryQuestionResult c = (CategoryQuestionResult) analysisEngine.analyzeQuestion(
                                q.id(), "MCQ", dbChoices);
                        String summary = "Mode: " + c.getModeOption() + " | %: " + c.getPercentages();
                        liveStats.add(new LiveStat(q.id(), q.text(), q.type(), c.getResponseCount(), summary));
                    }
                } else {
                    List<String> dbComments = dbRepo.getTextComments(sessionId, q.id());
                    if (!dbComments.isEmpty()) {
                        liveStats.add(new LiveStat(q.id(), q.text(), q.type(), dbComments.size(),
                                dbComments.size() + " anonymous comment(s) stored in G18_learning.db"));
                    }
                }
            }
        } catch (SQLException | noResponseException e) {
            model.addAttribute("analysisError", "Database error: " + e.getMessage());
        }

        model.addAttribute("sessionId", sessionId);
        model.addAttribute("questions", formQuestions);
        model.addAttribute("submitted", true);
        model.addAttribute("totalCount", totalCount);
        model.addAttribute("liveStats", liveStats);
        return "feedback";
    }

    private List<FormQuestion> loadQuestionsForSession(String sessionId) {
        List<Questions> source = new ArrayList<>();
        try {
            FeedbackSession session = sessionService.find(sessionId);
            if (session != null && session.getQuestionIds() != null && !session.getQuestionIds().isEmpty()) {
                for (String qId : session.getQuestionIds()) {
                    try {
                        Questions q = questionBankService.find(qId);
                        if (q != null) {
                            source.add(q);
                        }
                    } catch (RuntimeException ignored) { }
                }
            }
        } catch (RuntimeException ignored) { }

        if (source.isEmpty()) {
            source.addAll(questionBankService.listActive());
        }

        List<FormQuestion> result = new ArrayList<>();
        for (Questions q : source) {
            if (q instanceof Rate_type_question) {
                result.add(new FormQuestion(q.getId(), q.getQuestion(), q.getSectionType(),
                        "RATING", q.isCompulsory(), List.of()));
            } else if (q instanceof MCQ mcq) {
                result.add(new FormQuestion(q.getId(), q.getQuestion(), q.getSectionType(),
                        "MCQ", q.isCompulsory(), mcq.getOptions()));
            } else {
                result.add(new FormQuestion(q.getId(), q.getQuestion(), q.getSectionType(),
                        "TEXT", q.isCompulsory(), List.of()));
            }
        }
        return result;
    }
}
