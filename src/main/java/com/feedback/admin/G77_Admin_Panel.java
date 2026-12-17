package com.feedback.admin;

import com.feedback.admin.domain.Domain.AlertType;
import com.feedback.admin.repository.Repositories.InMemoryAlertRepository;
import com.feedback.admin.repository.Repositories.InMemoryDeliveryRepository;
import com.feedback.admin.repository.Repositories.InMemoryReportRepository;
import com.feedback.admin.service.Services.AlertService;
import com.feedback.admin.service.Services.DeliveryStatusService;
import com.feedback.admin.service.Services.ReportManagementService;
import com.feedback.admin.stub.Stubs.DeliveryStatus;
import com.feedback.admin.stub.Stubs.EmailDelivery;
import com.feedback.admin.stub.Stubs.FeedbackReport;
import com.feedback.admin.stub.Stubs.ReportStatus;
import com.feedback.admin.stub.Stubs.StubReportRegenerator;
import com.feedback.admin.common.Common.AdminConfig;
import com.feedback.admin.common.Common.LICRequest;
import com.feedback.admin.common.Common.ModuleRequest;
import com.feedback.admin.common.Common.QuestionRequest;
import com.feedback.admin.common.Common.QuestionType;
import com.feedback.admin.common.Common.SemesterRequest;
import com.feedback.admin.common.Common.SessionRequest;
import com.feedback.admin.common.Common.SessionStateException;
import com.feedback.admin.common.Common.ValidationException;
import com.feedback.admin.domain.Domain.AccessCodeBatch;
import com.feedback.admin.domain.Domain.CodeSummary;
import com.feedback.admin.domain.Domain.FeedbackSession;
import com.feedback.admin.domain.Domain.LIC;
import com.feedback.admin.domain.Domain.Module;
import com.feedback.admin.repository.Repositories.InMemoryAccessCodeRepository;
import com.feedback.admin.repository.Repositories.InMemoryLICRepository;
import com.feedback.admin.repository.Repositories.InMemoryModuleRepository;
import com.feedback.admin.repository.Repositories.InMemoryQuestionRepository;
import com.feedback.admin.repository.Repositories.InMemorySemesterRepository;
import com.feedback.admin.repository.Repositories.InMemorySessionRepository;
import com.feedback.admin.service.Services.AccessCodeService;
import com.feedback.admin.service.Services.LICService;
import com.feedback.admin.service.Services.ModuleService;
import com.feedback.admin.service.Services.RealQrCodeGenerator;
import com.feedback.admin.service.Services.QuestionBankService;
import com.feedback.admin.service.Services.RequestValidator;
import com.feedback.admin.service.Services.SecureCodeGenerator;
import com.feedback.admin.service.Services.SemesterService;
import com.feedback.admin.service.Services.SessionService;
import com.feedback.admin.stub.Stubs.Questions;
import java.time.LocalDate;
import java.util.List;

public class G77_Admin_Panel {

    public static void main(String[] args) {

        AdminConfig config = AdminConfig.defaults();
        RequestValidator validator = new RequestValidator();

        // Repositories
        InMemoryAccessCodeRepository codeRepo =
                new InMemoryAccessCodeRepository();

        // Services
        ModuleService moduleService =
                new ModuleService(new InMemoryModuleRepository(), validator);

        LICService licService =
                new LICService(new InMemoryLICRepository(), validator);

        SemesterService semesterService =
                new SemesterService(new InMemorySemesterRepository(), validator);

        QuestionBankService questionService =
                new QuestionBankService(new InMemoryQuestionRepository(), validator);

        SessionService sessionService = new SessionService(
                validator,
                new InMemorySessionRepository(),
                moduleService,
                licService,
                semesterService,
                questionService
        );

        AccessCodeService codeService = new AccessCodeService(
                codeRepo,
                sessionService,
                new SecureCodeGenerator(config.getCodeLength()),
                new RealQrCodeGenerator(),
                config
        );

        // STEP 1
        heading("1. Set up a module, an LIC and a semester");

        moduleService.createModule(
                new ModuleRequest("EC1022", "Electrical Systems", 1));

        LIC lic = licService.createLIC(
                new LICRequest(
                        "Prof. Chulantha Kulasekere",
                        "chulantha@example.com"
                ));

        semesterService.createSemester(new SemesterRequest(2026, 1));

        System.out.println("Module : " +
                moduleService.find("EC1022").getName());

        System.out.println("LIC    : " +
                lic.getName() + " <" + lic.getEmail() + ">");

        System.out.println("Sem    : " +
                semesterService.listSemesters().get(0).getLabel());


        // STEP 2
        heading("2. Validation shows every mistake at once");

        try {
            moduleService.createModule(
                    new ModuleRequest("bad", "", 9));
        } catch (ValidationException e) {
            for (String error : e.getErrors()) {
                System.out.println(" - " + error);
            }
        }


        // STEP 3
        heading("3. Build the question bank");

        Questions q1 = questionService.addQuestion(
                new QuestionRequest(
                        QuestionType.RATING,
                        "Explanations given by the lecturer",
                        true,
                        "LECTURER",
                        null,
                        null
                ));

        Questions q2 = questionService.addQuestion(
                new QuestionRequest(
                        QuestionType.MULTIPLE_CHOICE,
                        "The workload of the subject was",
                        true,
                        "MODULE",
                        List.of("Too light", "Appropriate", "Too heavy"),
                        null
                ));

        Questions q3 = questionService.addQuestion(
                new QuestionRequest(
                        QuestionType.TEXT,
                        "Additional comments about the lecturer",
                        false,
                        "LECTURER",
                        null,
                        null
                ));

        System.out.println("Active questions: " +
                questionService.listActive().size());


        // STEP 4
        heading("4. Create a session and assign questions");

        LocalDate today = LocalDate.now();

        FeedbackSession session = sessionService.createSession(
                new SessionRequest(
                        "EC1022",
                        2026,
                        1,
                        lic.getUserId(),
                        today,
                        today.plusDays(7),
                        40,
                        5
                ));

        sessionService.assignQuestions(
                session.getSessionId(),
                List.of(q1.getId(), q2.getId(), q3.getId())
        );

        System.out.println("Session " + session.getSessionId() +
                " is " + session.getStatus() +
                ", threshold " + session.getMinResponseThreshold());


        // STEP 5
        heading("5. Access codes (shown once, only hashes are stored)");

        AccessCodeBatch batch =
                codeService.generateBatch(session.getSessionId(), 40);

        System.out.println("Generated " + batch.getTotalCodes() +
                " codes. First three: " +
                batch.getPlainCodes().subList(0, 3));

        CodeSummary summary =
                codeService.getSummary(session.getSessionId());

        System.out.println("Summary: total " + summary.getTotal() +
                ", used " + summary.getUsed() +
                ", unused " + summary.getUnused());

        System.out.println("Link   : " +
                codeService.getSessionLink(session.getSessionId()));


        // STEP 6
        heading("6. The schedule opens the session, and an open session cannot be edited");

        System.out.println("Sessions changed by the schedule: " +
                sessionService.applySchedule(today));

        System.out.println("Status: " +
                sessionService.find(session.getSessionId()).getStatus());

        try {
            sessionService.updateSession(
                    session.getSessionId(),
                    new SessionRequest(
                            "EC1022",
                            2026,
                            1,
                            lic.getUserId(),
                            today,
                            today.plusDays(10),
                            40,
                            5
                    ));
        } catch (SessionStateException e) {
            System.out.println("Blocked: " + e.getMessage());
        }


        // STEP 7
        heading("7. Close the session manually (listeners are told)");

        // stand-in for G19 (threshold check) and G45 (report); they will register the same way
        sessionService.addSessionClosedListener(closed -> System.out.println(
                "[stub] G19 and G45 notified: " + closed.getSessionId() + " is closed"));

        sessionService.closeSession(session.getSessionId());

        System.out.println("Status: " +
                sessionService.find(session.getSessionId()).getStatus());

        // repositories for reports, e-mail delivery and alerts (G18 will write database versions)
        InMemoryReportRepository reportRepo = new InMemoryReportRepository();
        InMemoryDeliveryRepository deliveryRepo = new InMemoryDeliveryRepository();
        ReportManagementService reportService =
                new ReportManagementService(reportRepo, new StubReportRegenerator());
        AlertService alertService = new AlertService(new InMemoryAlertRepository());
        DeliveryStatusService deliveryService = new DeliveryStatusService(deliveryRepo);

        heading("8. A rejected report is regenerated and resubmitted");
        reportRepo.save(new FeedbackReport("REP-1", "EC1022_2026S1_report.pdf",
                ReportStatus.REJECTED, "Chart missing"));
        reportService.regenerate("REP-1");
        reportService.resubmit("REP-1");
        System.out.println("Report status: " + reportService.listReports().get(0).getStatus());

        heading("9. Alerts and e-mail delivery status");
        alertService.raiseAlert(AlertType.LOW_RESPONSES,
                "Session " + session.getSessionId() + " had too few responses");
        deliveryRepo.save(new EmailDelivery("REP-1", DeliveryStatus.RETRYING, 1));
        alertService.listAlerts().forEach(a ->
                System.out.println("Alert " + a.getType() + ": " + a.getMessage()));
        deliveryService.listDeliveries().forEach(d -> System.out.println("Delivery "
                + d.getReportId() + " " + d.getStatus() + " (retries " + d.getRetryCount() + ")"));
    }

    private static void heading(String text) {
        System.out.println();
        System.out.println("=== " + text + " ===");
    }
}
