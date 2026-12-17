package com.feedback.admin.web;

import com.feedback.admin.common.Common.AdminConfig;
import com.feedback.admin.common.Common.LICRequest;
import com.feedback.admin.common.Common.ModuleRequest;
import com.feedback.admin.common.Common.QuestionRequest;
import com.feedback.admin.common.Common.QuestionType;
import com.feedback.admin.common.Common.SemesterRequest;
import java.util.List;
import com.feedback.admin.domain.Domain.AlertType;
import com.feedback.admin.repository.Repositories.InMemoryAccessCodeRepository;
import com.feedback.admin.repository.Repositories.InMemoryAlertRepository;
import com.feedback.admin.repository.Repositories.InMemoryDeliveryRepository;
import com.feedback.admin.repository.Repositories.InMemoryReportRepository;
import com.feedback.admin.repository.Repositories.InMemoryLICRepository;
import com.feedback.admin.repository.Repositories.InMemoryModuleRepository;
import com.feedback.admin.repository.Repositories.InMemoryQuestionRepository;
import com.feedback.admin.repository.Repositories.InMemorySemesterRepository;
import com.feedback.admin.repository.Repositories.InMemorySessionRepository;
import com.feedback.admin.repository.Repositories.DeliveryRepository;
import com.feedback.admin.repository.Repositories.ReportRepository;
import com.feedback.admin.service.Services.AccessCodeService;
import com.feedback.admin.service.Services.AlertService;
import com.feedback.admin.service.Services.DeliveryStatusService;
import com.feedback.admin.service.Services.LICService;
import com.feedback.admin.service.Services.ModuleService;
import com.feedback.admin.service.Services.RealQrCodeGenerator;
import com.feedback.admin.service.Services.QuestionBankService;
import com.feedback.admin.service.Services.ReportManagementService;
import com.feedback.admin.service.Services.RequestValidator;
import com.feedback.admin.service.Services.SecureCodeGenerator;
import com.feedback.admin.service.Services.SemesterService;
import com.feedback.admin.service.Services.SessionService;
import com.feedback.admin.stub.Stubs.DeliveryStatus;
import com.feedback.admin.stub.Stubs.EmailDelivery;
import com.feedback.admin.stub.Stubs.FeedbackReport;
import com.feedback.admin.stub.Stubs.ReportStatus;
import com.feedback.admin.stub.Stubs.StubReportRegenerator;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

/**
 * Starts the Admin Panel web GUI (Spring Boot + Thymeleaf). Run this class, then open
 * http://localhost:8080 in a browser. The services are the same classes the demo uses;
 * the beans below only connect them (constructor injection) with in-memory repositories.
 */
@SpringBootApplication
public class AdminWebApp {

    public static void main(String[] args) {
        SpringApplication.run(AdminWebApp.class, args);
    }

    @Bean
    RequestValidator validator() {
        return new RequestValidator();
    }

    @Bean
    ModuleService moduleService(RequestValidator validator) {
        return new ModuleService(new InMemoryModuleRepository(), validator);
    }

    @Bean
    LICService licService(RequestValidator validator) {
        return new LICService(new InMemoryLICRepository(), validator);
    }

    @Bean
    SemesterService semesterService(RequestValidator validator) {
        return new SemesterService(new InMemorySemesterRepository(), validator);
    }

    @Bean
    QuestionBankService questionService(RequestValidator validator) {
        return new QuestionBankService(new InMemoryQuestionRepository(), validator);
    }

    @Bean
    SessionService sessionService(RequestValidator validator, ModuleService moduleService,
                                  LICService licService, SemesterService semesterService,
                                  QuestionBankService questionService) {
        return new SessionService(validator, new InMemorySessionRepository(), moduleService,
                licService, semesterService, questionService);
    }

    @Bean
    AdminConfig adminConfig() {
        return AdminConfig.defaults();   // AdminConfig.load(path) can read config/admin.properties later
    }

    /** Access codes: only hashes are kept (in memory for now; G18 will provide the database version). */
    @Bean
    AccessCodeService accessCodeService(SessionService sessionService, AdminConfig config) {
        return new AccessCodeService(new InMemoryAccessCodeRepository(), sessionService,
                new SecureCodeGenerator(config.getCodeLength()), new RealQrCodeGenerator(), config);
    }

    // Reports and delivery records are written by G45, G56 and G71. Until they are ready, the
    // Admin Panel reads these in-memory stores (G18 will write the database versions).
    @Bean
    ReportRepository reportRepository() {
        return new InMemoryReportRepository();
    }

    @Bean
    DeliveryRepository deliveryRepository() {
        return new InMemoryDeliveryRepository();
    }

    @Bean
    AlertService alertService() {
        return new AlertService(new InMemoryAlertRepository());
    }

    @Bean
    ReportManagementService reportManagementService(ReportRepository reports) {
        return new ReportManagementService(reports, new StubReportRegenerator());
    }

    @Bean
    DeliveryStatusService deliveryStatusService(DeliveryRepository deliveries) {
        return new DeliveryStatusService(deliveries);
    }

    /** Sample data so the tables are not empty on the first start. Remove when real data exists. */
    @Bean
    CommandLineRunner sampleData(ModuleService modules, LICService lics, SemesterService semesters,
                                 QuestionBankService questions, AlertService alerts,
                                 ReportRepository reports, DeliveryRepository deliveries) {
        return args -> {
            modules.createModule(new ModuleRequest("EC1022", "Electrical Systems", 1));
            lics.createLIC(new LICRequest("Prof. Chulantha Kulasekere", "lecturer@example.com"));
            semesters.createSemester(new SemesterRequest(2026, 1));

            // Standard SLIIT feedback form questions pre-loaded as defaults (FR3 & FR8)
            questions.addQuestion(new QuestionRequest(QuestionType.MULTIPLE_CHOICE,
                    "Expected grade in this module", true, "Demographics",
                    List.of("A", "B", "C", "D", "F"), null));
            questions.addQuestion(new QuestionRequest(QuestionType.MULTIPLE_CHOICE,
                    "Workload of the subject", true, "Demographics",
                    List.of("Too light", "Appropriate", "Too heavy"), null));
            questions.addQuestion(new QuestionRequest(QuestionType.RATING,
                    "Explanations given by the lecturer (1=Poor, 5=Excellent)", true, "Lecturer", List.of(), null));
            questions.addQuestion(new QuestionRequest(QuestionType.RATING,
                    "Conduct of sessions (well organized & planned)", true, "Lecturer", List.of(), null));
            questions.addQuestion(new QuestionRequest(QuestionType.RATING,
                    "Comes to class on time", true, "Lecturer", List.of(), null));
            questions.addQuestion(new QuestionRequest(QuestionType.RATING,
                    "Course materials & assignments are well prepared", true, "Module", List.of(), null));
            questions.addQuestion(new QuestionRequest(QuestionType.TEXT,
                    "Additional comments about the lecturer or module", false, "Comments", List.of(), 250));

            alerts.raiseAlert(AlertType.LOW_RESPONSES, "Sample alert: session SES-0001 had too few responses");
            reports.save(new FeedbackReport("REP-0001", "EC1022_2026S1_report.pdf",
                    ReportStatus.REJECTED, "Sample: chart is missing"));
            deliveries.save(new EmailDelivery("REP-0002", DeliveryStatus.RETRYING, 1));
        };
    }
}
