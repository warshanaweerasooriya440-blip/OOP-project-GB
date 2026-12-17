package com.feedback.database;

import com.feedback.analysis.AnalysisEngine;
import com.feedback.analysis.CategoryQuestionResult;
import com.feedback.analysis.QuestionResult;
import com.feedback.analysis.RatingQuestionResult;
import com.feedback.analysis.SectionResults;
import com.feedback.analysis.SessionResults;
import com.feedback.analysis.noResponseException;
import com.mycompany.feedbacksystemg19simple.CommentAnalysisEngine;
import com.mycompany.feedbacksystemg19simple.CommentSummary;
import com.mycompany.feedbacksystemg19simple.ConsoleAlertService;
import com.mycompany.feedbacksystemg19simple.ThresholdNotMetException;
import com.mycompany.feedbacksystemg19simple.WordListCommentAnalyzer;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Reads anonymous feedback data from G18's SQLite database (G18_learning.db)
 * and passes plain Java Lists to G9 (AnalysisEngine) and G19 (CommentAnalysisEngine).
 */
public class FeedbackDatabaseRepository {

    private final DatabaseConnection db;

    public FeedbackDatabaseRepository(DatabaseConnection db) {
        this.db = db;
    }

    public int getEnrolment(String sessionId) throws SQLException {
        String sql = "SELECT enrolment FROM feedback_sessions WHERE session_id = ?";
        try (Connection conn = db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, sessionId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt("enrolment") : 0;
            }
        }
    }

    public int getResponseCount(String sessionId) throws SQLException {
        String sql = "SELECT COUNT(*) AS cnt FROM responses WHERE session_id = ?";
        try (Connection conn = db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, sessionId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt("cnt") : 0;
            }
        }
    }

    public List<Integer> getRatingAnswers(String sessionId, String questionId) throws SQLException {
        String sql = "SELECT rating FROM answers WHERE session_id = ? AND question_id = ? AND question_type = 'RATING'";
        List<Integer> results = new ArrayList<>();
        try (Connection conn = db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, sessionId);
            ps.setString(2, questionId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    results.add(rs.getInt("rating"));
                }
            }
        }
        return results;
    }

    public List<Object> getMcqAnswers(String sessionId, String questionId) throws SQLException {
        String sql = """
                SELECT COALESCE(o.option_text, a.option_letter) AS choice
                FROM answers a
                LEFT JOIN mcq_options o
                  ON o.question_id = a.question_id AND o.option_letter = a.option_letter
                WHERE a.session_id = ? AND a.question_id = ? AND a.question_type = 'MCQ'
                """;
        List<Object> results = new ArrayList<>();
        try (Connection conn = db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, sessionId);
            ps.setString(2, questionId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    results.add(rs.getString("choice"));
                }
            }
        }
        return results;
    }

    public List<String> getTextComments(String sessionId, String questionId) throws SQLException {
        String sql = "SELECT comment_text FROM answers WHERE session_id = ? AND question_id = ? AND question_type = 'TEXT'";
        List<String> results = new ArrayList<>();
        try (Connection conn = db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, sessionId);
            ps.setString(2, questionId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    results.add(rs.getString("comment_text"));
                }
            }
        }
        return results;
    }

    /**
     * Saves one anonymous student submission into G18_learning.db (responses + answers tables)
     * in a single transaction, with no student ID, access code, IP, or timestamp.
     */
    public void saveAnonymousSubmission(
            String sessionId,
            Map<String, Integer> ratings,
            Map<String, String> mcqOptionLetters,
            Map<String, String> mcqOptionTexts,
            Map<String, String> textComments,
            Map<String, String> questionPrompts,
            Map<String, String> questionSections) throws SQLException {

        String formId = UUID.randomUUID().toString().replace("-", "");

        try (Connection conn = db.getConnection()) {
            conn.setAutoCommit(false);
            try {
                // Ensure session row exists (allows both S001 and AdminWebApp sessions like SES-0001)
                try (PreparedStatement ps = conn.prepareStatement("""
                        INSERT OR IGNORE INTO feedback_sessions
                        (session_id, module_code, lecturer_id, semester_id, study_level,
                         feedback_period, opens_at, closes_at, enrolment, status)
                        VALUES (?, 'EC2493', 'L004', 'SEM2026S2', 2, 'END',
                                '2026-12-01 08:00', '2026-12-30 17:00', 40, 'OPEN')
                        """)) {
                    ps.setString(1, sessionId);
                    ps.executeUpdate();
                }

                // Insert anonymous response row (random UUID, no identity link)
                try (PreparedStatement ps = conn.prepareStatement(
                        "INSERT INTO responses (form_id, session_id) VALUES (?, ?)")) {
                    ps.setString(1, formId);
                    ps.setString(2, sessionId);
                    ps.executeUpdate();
                }

                int order = 100;
                for (Map.Entry<String, Integer> entry : ratings.entrySet()) {
                    String qId = entry.getKey();
                    ensureQuestionExists(conn, sessionId, qId, "RATING",
                            questionSections.getOrDefault(qId, "General"),
                            questionPrompts.getOrDefault(qId, qId), order++);
                    try (PreparedStatement ps = conn.prepareStatement(
                            "INSERT INTO answers (form_id, session_id, question_id, question_type, rating) VALUES (?, ?, ?, 'RATING', ?)")) {
                        ps.setString(1, formId);
                        ps.setString(2, sessionId);
                        ps.setString(3, qId);
                        ps.setInt(4, entry.getValue());
                        ps.executeUpdate();
                    }
                }

                for (Map.Entry<String, String> entry : mcqOptionLetters.entrySet()) {
                    String qId = entry.getKey();
                    String letter = entry.getValue();
                    String optText = mcqOptionTexts.getOrDefault(qId, letter);
                    ensureQuestionExists(conn, sessionId, qId, "MCQ",
                            questionSections.getOrDefault(qId, "Demographics"),
                            questionPrompts.getOrDefault(qId, qId), order++);
                    try (PreparedStatement ps = conn.prepareStatement(
                            "INSERT OR IGNORE INTO mcq_options (question_id, option_letter, option_text, question_type) VALUES (?, ?, ?, 'MCQ')")) {
                        ps.setString(1, qId);
                        ps.setString(2, letter);
                        ps.setString(3, optText);
                        ps.executeUpdate();
                    }
                    try (PreparedStatement ps = conn.prepareStatement(
                            "INSERT INTO answers (form_id, session_id, question_id, question_type, option_letter) VALUES (?, ?, ?, 'MCQ', ?)")) {
                        ps.setString(1, formId);
                        ps.setString(2, sessionId);
                        ps.setString(3, qId);
                        ps.setString(4, letter);
                        ps.executeUpdate();
                    }
                }

                for (Map.Entry<String, String> entry : textComments.entrySet()) {
                    String qId = entry.getKey();
                    String text = entry.getValue().trim();
                    if (text.length() > 250) {
                        text = text.substring(0, 250);
                    }
                    ensureQuestionExists(conn, sessionId, qId, "TEXT",
                            questionSections.getOrDefault(qId, "Comments"),
                            questionPrompts.getOrDefault(qId, qId), order++);
                    try (PreparedStatement ps = conn.prepareStatement(
                            "INSERT INTO answers (form_id, session_id, question_id, question_type, comment_text) VALUES (?, ?, ?, 'TEXT', ?)")) {
                        ps.setString(1, formId);
                        ps.setString(2, sessionId);
                        ps.setString(3, qId);
                        ps.setString(4, text);
                        ps.executeUpdate();
                    }
                }

                conn.commit();
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            }
        }
    }

    private void ensureQuestionExists(Connection conn, String sessionId, String qId,
                                      String type, String section, String prompt, int order) throws SQLException {
        try (PreparedStatement ps = conn.prepareStatement(
                "INSERT OR IGNORE INTO questions (question_id, question_type, section_name, prompt, active) VALUES (?, ?, ?, ?, 1)")) {
            ps.setString(1, qId);
            ps.setString(2, type);
            ps.setString(3, section);
            ps.setString(4, prompt);
            ps.executeUpdate();
        }
        try (PreparedStatement ps = conn.prepareStatement(
                "INSERT OR IGNORE INTO session_questions (session_id, question_id, required, display_order) VALUES (?, ?, 0, ?)")) {
            ps.setString(1, sessionId);
            ps.setString(2, qId);
            ps.setInt(3, order);
            ps.executeUpdate();
        }
    }

    public static void main(String[] args) {
        String sessionId = "S001";
        FeedbackDatabaseRepository repo = new FeedbackDatabaseRepository(new DatabaseConnection());

        try {
            int enrolled = repo.getEnrolment(sessionId);
            int totalResponses = repo.getResponseCount(sessionId);
            List<Integer> q1Ratings = repo.getRatingAnswers(sessionId, "Q001");
            List<Object> q2Choices = repo.getMcqAnswers(sessionId, "Q002");
            List<String> q3Comments = repo.getTextComments(sessionId, "Q003");

            System.out.println("=== Loaded from G18_learning.db (Session " + sessionId + ") ===");
            System.out.println("Enrolled: " + enrolled + " | Responses: " + totalResponses);

            // G19 threshold & comment analysis
            CommentAnalysisEngine commentEngine = new CommentAnalysisEngine(
                    5, new WordListCommentAnalyzer(), new ConsoleAlertService());
            CommentSummary summary = commentEngine.processSessionComments(
                    totalResponses, sessionId, q3Comments);
            System.out.println("Comments -> Total: " + summary.getTotalComments()
                    + " | Pos: " + summary.getPositiveCount()
                    + " | Neu: " + summary.getNeutralCount()
                    + " | Neg: " + summary.getNegativeCount());

            // G9 statistical analysis
            AnalysisEngine engine = new AnalysisEngine();
            RatingQuestionResult q1 = (RatingQuestionResult) engine.analyzeQuestion("Q001", "RATING", q1Ratings);
            CategoryQuestionResult q2 = (CategoryQuestionResult) engine.analyzeQuestion("Q002", "MCQ", q2Choices);

            List<QuestionResult> sectionItems = List.of(q1, q2);
            SectionResults section = new SectionResults("EC2493 Evaluation",
                    engine.calculateSectionAverage(sectionItems), sectionItems);
            SessionResults session = engine.analyzeSession(
                    sessionId, enrolled, totalResponses, List.of(section));

            System.out.printf("Response Rate : %.2f%%%n", session.getResponseRate());
            System.out.printf("Overall Score : %.2f / 5.0%n", session.getOverallScore());
            System.out.printf("Q001 Stats    : Mean=%.2f, Median=%.2f, Mode=%d, StdDev=%.2f%n",
                    q1.getMean(), q1.getMedian(), q1.getMode(), q1.getstandardDeviation());
            System.out.println("Q001 Dist (%) : " + q1.getDistribution());
            System.out.println("Q002 Mode     : " + q2.getModeOption() + " | " + q2.getPercentages());

        } catch (SQLException | noResponseException | ThresholdNotMetException e) {
            System.err.println("Database/analysis error: " + e.getMessage());
        }
    }
}
