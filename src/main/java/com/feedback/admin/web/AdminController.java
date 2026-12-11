package com.feedback.admin.web;

import com.feedback.admin.common.Common.LICRequest;
import com.feedback.admin.common.Common.ModuleRequest;
import com.feedback.admin.common.Common.QuestionRequest;
import com.feedback.admin.common.Common.QuestionType;
import com.feedback.admin.common.Common.ResourceNotFoundException;
import com.feedback.admin.common.Common.SemesterRequest;
import com.feedback.admin.common.Common.SessionRequest;
import com.feedback.admin.common.Common.SessionStateException;
import com.feedback.admin.common.Common.ValidationException;
import com.feedback.admin.domain.Domain.AccessCodeBatch;
import com.feedback.admin.domain.Domain.CodeSummary;
import com.feedback.admin.domain.Domain.FeedbackSession;
import com.feedback.admin.domain.Domain.SessionStatus;
import com.feedback.admin.service.Services.AccessCodeService;
import com.feedback.admin.service.Services.AlertService;
import com.feedback.admin.service.Services.DeliveryStatusService;
import com.feedback.admin.service.Services.LICService;
import com.feedback.admin.service.Services.ModuleService;
import com.feedback.admin.service.Services.QuestionBankService;
import com.feedback.admin.service.Services.ReportManagementService;
import com.feedback.admin.service.Services.SemesterService;
import com.feedback.admin.service.Services.SessionService;
import com.feedback.admin.stub.Stubs.MCQ;
import com.feedback.admin.stub.Stubs.Questions;
import com.feedback.admin.stub.Stubs.Rate_type_question;
import com.feedback.admin.stub.Stubs.Text_Question;
import jakarta.servlet.http.HttpServletResponse;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/**
 * The pages of the Admin Panel. A controller only reads the form, calls a service and shows the
 * result. All rules (validation, session states) stay in the services. Every change redirects back
 * to the same tab; validation errors are shown together at the top (FR4).
 */
@Controller
public class AdminController {
    private final ModuleService modules;
    private final LICService lics;
    private final SemesterService semesters;
    private final QuestionBankService questions;
    private final SessionService sessions;
    private final AccessCodeService codes;
    private final AlertService alerts;
    private final ReportManagementService reports;
    private final DeliveryStatusService deliveries;

    public AdminController(ModuleService modules, LICService lics, SemesterService semesters,
                           QuestionBankService questions, SessionService sessions,
                           AccessCodeService codes, AlertService alerts,
                           ReportManagementService reports, DeliveryStatusService deliveries) {
        this.modules = modules;
        this.lics = lics;
        this.semesters = semesters;
        this.questions = questions;
        this.sessions = sessions;
        this.codes = codes;
        this.alerts = alerts;
        this.reports = reports;
        this.deliveries = deliveries;
    }

    /** One page with ten tabs. The tab name decides which part is shown. */
    @GetMapping("/")
    public String home(@RequestParam(defaultValue = "dashboard") String tab, Model model) {
        fill(model, tab);
        return "admin";
    }

    /** Puts everything the page needs into the model. */
    private void fill(Model model, String tab) {
        List<Questions> allQuestions = questions.listAll();
        Map<String, String> types = new HashMap<>();
        Map<String, String> questionOptions = new HashMap<>();
        Map<String, Integer> questionMaxLengths = new HashMap<>();
        for (Questions q : allQuestions) {
            types.put(q.getId(), typeOf(q));
            if (q instanceof MCQ mcq) questionOptions.put(q.getId(), String.join("\n", mcq.getOptions()));
            if (q instanceof Text_Question textQuestion) questionMaxLengths.put(q.getId(), textQuestion.getMaxLength());
        }
        model.addAttribute("tab", tab);
        model.addAttribute("modules", modules.listModules());
        model.addAttribute("lics", lics.listLICs());
        model.addAttribute("semesters", semesters.listSemesters());
        model.addAttribute("questions", allQuestions);
        model.addAttribute("qtype", types);
        model.addAttribute("questionOptions", questionOptions);
        model.addAttribute("questionMaxLengths", questionMaxLengths);
        model.addAttribute("sessions", sessions.listSessions());
        model.addAttribute("codeRows", codeRows());
        model.addAttribute("alerts", alerts.listAlerts());
        model.addAttribute("reports", reports.listReports());
        model.addAttribute("deliveries", deliveries.listDeliveries());
        // only active items can be chosen when a session is created
        model.addAttribute("activeModules", modules.listModules().stream().filter(m -> m.isActive()).toList());
        model.addAttribute("activeLics", lics.listLICs().stream().filter(l -> l.isActive()).toList());
        model.addAttribute("activeQuestions", questions.listActive());
    }

    // ---------- modules ----------

    @PostMapping("/modules")
    public String addModule(@RequestParam String code, @RequestParam String name,
                            @RequestParam int level, RedirectAttributes ra) {
        return run(ra, "modules", () -> modules.createModule(new ModuleRequest(code, name, level)),
                "Module " + code + " created");
    }

    @PostMapping("/modules/update")
    public String updateModule(@RequestParam String code, @RequestParam String name,
                               @RequestParam int level, RedirectAttributes ra) {
        return run(ra, "modules", () -> modules.updateModule(code, new ModuleRequest(code, name, level)),
                "Module " + code + " updated");
    }

    @PostMapping("/modules/deactivate")
    public String deactivateModule(@RequestParam String code, RedirectAttributes ra) {
        return run(ra, "modules", () -> modules.deactivateModule(code), "Module " + code + " deactivated");
    }

    // ---------- lecturers (LICs) ----------

    @PostMapping("/lics")
    public String addLic(@RequestParam String name, @RequestParam String email, RedirectAttributes ra) {
        return run(ra, "lics", () -> lics.createLIC(new LICRequest(name, email)), "Lecturer " + name + " created");
    }

    @PostMapping("/lics/update")
    public String updateLic(@RequestParam String id, @RequestParam String name,
                            @RequestParam String email, RedirectAttributes ra) {
        return run(ra, "lics", () -> lics.updateLIC(id, new LICRequest(name, email)),
                "Lecturer " + id + " updated");
    }

    @PostMapping("/lics/deactivate")
    public String deactivateLic(@RequestParam String id, RedirectAttributes ra) {
        return run(ra, "lics", () -> lics.deactivateLIC(id), "Lecturer " + id + " deactivated");
    }

    // ---------- semesters ----------

    @PostMapping("/semesters")
    public String addSemester(@RequestParam int year, @RequestParam int semesterNumber, RedirectAttributes ra) {
        return run(ra, "semesters", () -> semesters.createSemester(new SemesterRequest(year, semesterNumber)),
                "Semester created");
    }

    @PostMapping("/semesters/update")
    public String updateSemester(@RequestParam int oldYear, @RequestParam int oldSemesterNumber,
                                 @RequestParam int year, @RequestParam int semesterNumber,
                                 RedirectAttributes ra) {
        return run(ra, "semesters", () -> {
            String oldLabel = oldYear + " Semester " + oldSemesterNumber;
            String newLabel = year + " Semester " + semesterNumber;
            boolean inUse = !oldLabel.equals(newLabel) && sessions.listSessions().stream()
                    .anyMatch(session -> session.getSemester().getLabel().equals(oldLabel));
            if (inUse) {
                throw new ValidationException("This semester is already used by a feedback session and cannot be edited");
            }
            semesters.updateSemester(oldYear, oldSemesterNumber, new SemesterRequest(year, semesterNumber));
        }, "Semester updated");
    }

    // ---------- question bank ----------

    @PostMapping("/questions")
    public String addQuestion(@RequestParam QuestionType type, @RequestParam String text,
                              @RequestParam String section,
                              @RequestParam(defaultValue = "false") boolean compulsory,
                              @RequestParam(required = false) String options,
                              @RequestParam(required = false) Integer maxLength,
                              RedirectAttributes ra) {
        List<String> optionList = new ArrayList<>();
        if (options != null) {
            for (String line : options.split("\\R")) {
                if (!line.isBlank()) {
                    optionList.add(line.trim());
                }
            }
        }
        return run(ra, "questions",
                () -> questions.addQuestion(new QuestionRequest(type, text, compulsory, section, optionList, maxLength)),
                "Question added");
    }

    @PostMapping("/questions/update")
    public String updateQuestion(@RequestParam String id, @RequestParam QuestionType type,
                                 @RequestParam String text, @RequestParam String section,
                                 @RequestParam(defaultValue = "false") boolean compulsory,
                                 @RequestParam(required = false) String options,
                                 @RequestParam(required = false) Integer maxLength,
                                 RedirectAttributes ra) {
        List<String> optionList = new ArrayList<>();
        if (options != null) {
            for (String line : options.split("\\R")) {
                if (!line.isBlank()) optionList.add(line.trim());
            }
        }
        return run(ra, "questions", () -> questions.editQuestion(id,
                new QuestionRequest(type, text, compulsory, section, optionList, maxLength)),
                "Question " + id + " updated");
    }

    @PostMapping("/questions/deactivate")
    public String deactivateQuestion(@RequestParam String id, RedirectAttributes ra) {
        return run(ra, "questions", () -> questions.deactivateQuestion(id), "Question " + id + " deactivated");
    }

    // ---------- feedback sessions ----------

    @PostMapping("/sessions")
    public String addSession(@RequestParam String moduleCode, @RequestParam String licId,
                             @RequestParam String semester,
                             @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate openDate,
                             @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate closeDate,
                             @RequestParam int enrolmentCount, @RequestParam int minResponseThreshold,
                             @RequestParam(required = false) List<String> questionIds,
                             RedirectAttributes ra) {
        return run(ra, "sessions", () -> {
            String[] parts = semester.split("-");   // the form sends "2026-1"
            FeedbackSession s = sessions.createSession(new SessionRequest(moduleCode,
                    Integer.parseInt(parts[0]), Integer.parseInt(parts[1]), licId,
                    openDate, closeDate, enrolmentCount, minResponseThreshold));
            if (questionIds != null && !questionIds.isEmpty()) {
                sessions.assignQuestions(s.getSessionId(), questionIds);
            }
        }, "Session created");
    }

    @PostMapping("/sessions/{id}/update")
    public String updateSession(@PathVariable String id,
                                @RequestParam String moduleCode, @RequestParam String licId,
                                @RequestParam String semester,
                                @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate openDate,
                                @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate closeDate,
                                @RequestParam int enrolmentCount, @RequestParam int minResponseThreshold,
                                @RequestParam(required = false) List<String> questionIds,
                                RedirectAttributes ra) {
        return run(ra, "sessions", () -> {
            if (questionIds == null || questionIds.isEmpty()) {
                throw new ValidationException("At least one question is required");
            }
            String[] parts = semester.split("-");
            sessions.updateSession(id, new SessionRequest(moduleCode, Integer.parseInt(parts[0]),
                    Integer.parseInt(parts[1]), licId, openDate, closeDate, enrolmentCount, minResponseThreshold));
            sessions.assignQuestions(id, questionIds);
        }, "Session " + id + " updated");
    }

    @PostMapping("/sessions/{id}/open")
    public String openSession(@PathVariable String id, RedirectAttributes ra) {
        return run(ra, "sessions", () -> sessions.openSession(id), "Session " + id + " opened");
    }

    @PostMapping("/sessions/{id}/close")
    public String closeSession(@PathVariable String id, RedirectAttributes ra) {
        return run(ra, "sessions", () -> sessions.closeSession(id), "Session " + id + " closed");
    }

    // ---------- access codes ----------

    /**
     * Makes a batch of codes and shows the plain codes ONCE, in this response only. There is no
     * redirect and no flash attribute on purpose: a redirect would keep the codes in the user's
     * session. The page is marked no-store so the browser does not keep it either.
     */
    @PostMapping("/codes/generate")
    public String generateCodes(@RequestParam String sessionId, @RequestParam int count,
                                Model model, HttpServletResponse response) {
        response.setHeader("Cache-Control", "no-store");
        try {
            AccessCodeBatch batch = codes.generateBatch(sessionId, count);
            model.addAttribute("batch", batch.getPlainCodes());
            model.addAttribute("batchSession", sessionId);
            model.addAttribute("message", batch.getTotalCodes() + " codes made for " + sessionId);
        } catch (RuntimeException e) {
            model.addAttribute("errors", errorsOf(e));
        }
        fill(model, "codes");
        return "admin";
    }

    /** Returns the real PNG QR image for the shared session URL (no individual code is embedded). */
    @GetMapping(value = "/codes/{sessionId}/qr", produces = MediaType.IMAGE_PNG_VALUE)
    @ResponseBody
    public ResponseEntity<byte[]> sessionQr(@PathVariable String sessionId) {
        byte[] png = codes.getQr(sessionId);
        return ResponseEntity.ok()
                .contentType(MediaType.IMAGE_PNG)
                .header("Cache-Control", "no-store")
                .body(png);
    }

    // ---------- rejected reports (FR18) ----------

    @PostMapping("/reports/{id}/regenerate")
    public String regenerateReport(@PathVariable String id, RedirectAttributes ra) {
        return run(ra, "reports", () -> reports.regenerate(id), "Report " + id + " sent to be regenerated");
    }

    @PostMapping("/reports/{id}/resubmit")
    public String resubmitReport(@PathVariable String id, RedirectAttributes ra) {
        return run(ra, "reports", () -> reports.resubmit(id), "Report " + id + " resubmitted for approval");
    }

    // ---------- helpers ----------

    /** Runs one action and puts either a success message or the error list into the next page. */
    private String run(RedirectAttributes ra, String tab, Runnable action, String success) {
        try {
            action.run();
            ra.addFlashAttribute("message", success);
        } catch (RuntimeException e) {
            ra.addFlashAttribute("errors", errorsOf(e));
        }
        return "redirect:/?tab=" + tab;
    }

    /** Validation errors are listed one by one; any other problem becomes one readable message. */
    private static List<String> errorsOf(RuntimeException e) {
        if (e instanceof ValidationException) {
            return ((ValidationException) e).getErrors();
        }
        if (e instanceof ResourceNotFoundException || e instanceof SessionStateException) {
            return List.of(e.getMessage());
        }
        return List.of("Could not complete the action: " + e.getMessage());
    }

    /** One row of the Access Codes table. It holds counts only, never who used a code. */
    private List<CodeRow> codeRows() {
        List<CodeRow> rows = new ArrayList<>();
        for (FeedbackSession s : sessions.listSessions()) {
            CodeSummary sum = codes.getSummary(s.getSessionId());
            int remaining = s.getEnrolmentCount() - sum.getTotal();
            boolean can = s.getStatus() != SessionStatus.CLOSED && remaining > 0;
            rows.add(new CodeRow(s.getSessionId(), s.getModule().getCode(), s.getStatus().name(),
                    s.getEnrolmentCount(), sum.getTotal(), sum.getUsed(), sum.getUnused(), remaining,
                    codes.getSessionLink(s.getSessionId()), can));
        }
        return rows;
    }

    /** Read-only data for the Access Codes table (the page reads it through the getters). */
    public static class CodeRow {
        private final String sessionId;
        private final String moduleCode;
        private final String status;
        private final int enrolment;
        private final int total;
        private final int used;
        private final int unused;
        private final int remaining;
        private final String link;
        private final boolean canGenerate;

        CodeRow(String sessionId, String moduleCode, String status, int enrolment, int total,
                int used, int unused, int remaining, String link, boolean canGenerate) {
            this.sessionId = sessionId;
            this.moduleCode = moduleCode;
            this.status = status;
            this.enrolment = enrolment;
            this.total = total;
            this.used = used;
            this.unused = unused;
            this.remaining = remaining;
            this.link = link;
            this.canGenerate = canGenerate;
        }

        public String getSessionId() { return sessionId; }
        public String getModuleCode() { return moduleCode; }
        public String getStatus() { return status; }
        public int getEnrolment() { return enrolment; }
        public int getTotal() { return total; }
        public int getUsed() { return used; }
        public int getUnused() { return unused; }
        public int getRemaining() { return remaining; }
        public String getLink() { return link; }
        public boolean isCanGenerate() { return canGenerate; }
    }

    private static String typeOf(Questions q) {
        if (q instanceof Rate_type_question) {
            return "Rating (1 to 5)";
        }
        if (q instanceof MCQ) {
            return "Multiple choice";
        }
        if (q instanceof Text_Question) {
            return "Free text";
        }
        return "Other";
    }
}

