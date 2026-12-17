package feedback.email;

import feedback.shared.AlertService;
import feedback.shared.AlertType;
import feedback.shared.LIC;
import feedback.shared.LICRepository;
import feedback.shared.Report;
import feedback.shared.ReportRepository;
import feedback.shared.ReportStatus;
import java.util.HashMap;
import java.util.Map;

/**
 * Runnable demo to verify G71 EmailDeliveryService without real SMTP credentials.
 */
public class EmailDeliveryDemo {

    public static void main(String[] args) {
        // Sample reports and LIC data
        Map<String, Report> reports = new HashMap<>();
        reports.put("RPT-PENDING", new Report(
                "RPT-PENDING", "EC1022_2026S2_Kulasekere.txt", "LIC-001",
                ReportStatus.PENDING_APPROVAL, null, null));
        reports.put("RPT-APPROVED", new Report(
                "RPT-APPROVED", "EC1022_2026S2_Kulasekere_2026-12-15.txt", "LIC-001",
                ReportStatus.APPROVED, "Dr. Perera", "2026-12-15"));

        Map<String, LIC> lics = new HashMap<>();
        lics.put("LIC-001", new LIC("LIC-001", "Prof. Chulantha Kulasekere", "kulasekere@sliit.lk"));

        ReportRepository reportRepo = reports::get;
        LICRepository licRepo = lics::get;
        AlertService alertService = (type, msg) ->
                System.out.println("  [ALERT - " + type + "] " + msg);
        EmailMessageBuilder messageBuilder = new EmailMessageBuilder("reports");
        // Use 0-second delay so retries complete immediately during the demo
        RetryPolicy retryPolicy = new RetryPolicy(3, 0);

        // Test 1: Unapproved report must NEVER be emailed
        System.out.println("=== Test 1: Block Unapproved Report ===");
        InMemoryDeliveryRepository repo1 = new InMemoryDeliveryRepository();
        NotificationService successSender = msg -> {
            System.out.println("  [MOCK SMTP] To      : " + msg.getTo());
            System.out.println("  [MOCK SMTP] Subject : " + msg.getSubject());
            return true;
        };
        EmailDeliveryService service1 = new EmailDeliveryService(
                successSender, messageBuilder, retryPolicy, repo1, reportRepo, licRepo, alertService);
        boolean sentPending = service1.deliver("RPT-PENDING");
        System.out.println("  Result (expected false): " + sentPending);

        // Test 2: Approved report sends successfully -> SENT
        System.out.println("\n=== Test 2: Send Approved Report ===");
        boolean sentApproved = service1.deliver("RPT-APPROVED");
        EmailDelivery rec2 = repo1.findByReportId("RPT-APPROVED");
        System.out.println("  Result (expected true): " + sentApproved);
        System.out.println("  Delivery Status       : " + (rec2 != null ? rec2.getStatus() : "NONE"));

        // Test 3: Failed SMTP triggers retries -> FAILED + EMAIL_FAILURE alert
        System.out.println("\n=== Test 3: Retry & Alert on SMTP Failure ===");
        InMemoryDeliveryRepository repo3 = new InMemoryDeliveryRepository();
        NotificationService failingSender = msg -> false;
        EmailDeliveryService service3 = new EmailDeliveryService(
                failingSender, messageBuilder, retryPolicy, repo3, reportRepo, licRepo, alertService);
        boolean sentFail = service3.deliver("RPT-APPROVED");
        EmailDelivery rec3 = repo3.findByReportId("RPT-APPROVED");
        System.out.println("  Result (expected false): " + sentFail);
        System.out.println("  Delivery Status        : " + (rec3 != null ? rec3.getStatus() : "NONE"));
        System.out.println("  Retries Attempted      : " + (rec3 != null ? rec3.getRetryCount() : 0));
    }
}
