package feedback.email;

import feedback.shared.AlertService;
import feedback.shared.AlertType;
import feedback.shared.LIC;
import feedback.shared.LICRepository;
import feedback.shared.Report;
import feedback.shared.ReportRepository;
import feedback.shared.ReportStatus;

import jakarta.mail.Message;
import jakarta.mail.Multipart;
import jakarta.mail.Session;
import jakarta.mail.Transport;
import jakarta.mail.internet.InternetAddress;
import jakarta.mail.internet.MimeBodyPart;
import jakarta.mail.internet.MimeMessage;
import jakarta.mail.internet.MimeMultipart;

import java.io.File;
import java.io.FileInputStream;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Properties;


interface ApprovalGet{

    void onApproved(String reportId);
}


interface NotificationService {

    boolean send(EmailMessage msg) ;
}


enum DeliveryStatus {
    SENT,
    FAILED,
    RETRYING
}


class EmailMessage {

    private final String to;
    private final String subject;
    private final String body;
    private final File attachment;

    public EmailMessage(String to, String subject, String body, File attachment) {
        this.to = to;
        this.subject = subject;
        this.body = body;
        this.attachment = attachment;
    }

    public String getTo() { return to; }
    public String getSubject() { return subject; }
    public String getBody() { return body; }
    public File getAttachment() { return attachment; }
}


class EmailConfig {

private String host;
private int port;
private String username;
private String password;
private int maxRetries;
private int retryDelaySeconds;

public EmailConfig(String filePath) {
  try {
        Properties props = new Properties();
        FileInputStream input = new FileInputStream(filePath);
        props.load(input);
        input.close();

        host = props.getProperty("mail.host");
        port = Integer.parseInt(props.getProperty("mail.port"));
        username = props.getProperty("mail.username");
        password = props.getProperty("mail.password");
        maxRetries = Integer.parseInt(props.getProperty("mail.maxRetries"));
        retryDelaySeconds = Integer.parseInt(props.getProperty ("mail.retryDelaySeconds"));
        
} catch (Exception e) {
        System.out.println("Could not read config file: " + e.getMessage());
}
}
    public String getHost() { return host; }
    public int getPort() { return port; }
    public String getUsername() { return username; }
    public String getPassword() { return password; }
    public int getMaxRetries(){return maxRetries;}
    public int getRetryDelaySeconds(){return retryDelaySeconds;}

}


class RetryPolicy {

    private int maxRetries;
    private int delaySeconds;

public RetryPolicy(int maxRetries, int delaySeconds) {
        this.maxRetries = maxRetries;
        this.delaySeconds = delaySeconds;
    }

public RetryPolicy(EmailConfig config) {
        this(config.getMaxRetries(), config.getRetryDelaySeconds());
    }

public boolean shouldRetry(int retriesDone) {
        return retriesDone < maxRetries;
    }

public int getMaxRetries() { return maxRetries; }
public int getDelaySeconds() { return delaySeconds; }
}


class EmailDelivery {

    private final String reportId;
    private DeliveryStatus status;
    private int retryCount;
    private LocalDateTime lastAttemptDate;

    public EmailDelivery(String reportId) {
        this.reportId = reportId;
        this.status = DeliveryStatus.RETRYING;
        this.retryCount = 0;
    }

    public String getReportId() { return reportId; }
    public DeliveryStatus getStatus() { return status; }
    public int getRetryCount() { return retryCount; }
    public LocalDateTime getLastAttemptDate() { return lastAttemptDate; }

    public void setStatus(DeliveryStatus status) { this.status = status; }
    public void setRetryCount(int retryCount) { this.retryCount = retryCount; }
    public void setLastAttemptDate(LocalDateTime lastAttemptDate) { this.lastAttemptDate = lastAttemptDate; }
}


interface DeliveryRepository {

    void save(EmailDelivery delivery);

    EmailDelivery findByReportId(String reportId);

    List<EmailDelivery> findAll();   
}


class InMemoryDeliveryRepository implements DeliveryRepository {

        private final List<EmailDelivery> records = new ArrayList<>();

        @Override
        public void save(EmailDelivery delivery) {

            for (int i = 0; i < records.size(); i++) {
                if (records.get(i).getReportId().equals(delivery.getReportId())) {
                records.set(i, delivery);
        return;
    }
}

            records.add(delivery);
   }

        @Override
        public EmailDelivery findByReportId(String reportId) {
            for (EmailDelivery d : records) {
                if (d.getReportId().equals(reportId)) {
                    return d;
}
}
        return null; 
}

        @Override
        public List<EmailDelivery> findAll() {
            return records;
}
}


class EmailMessageBuilder {

    private final String reportFolder;

    public EmailMessageBuilder(String reportFolder) {
        this.reportFolder = reportFolder;
    }

    public EmailMessage build(Report report, LIC lic) {
        String subject = "Student Feedback Report - " + report.getFileName();

        StringBuilder body = new StringBuilder();
        body.append("Dear ").append(lic.getName()).append(",\n\n");
        body.append("The student Feedback Report for your module has been approved");
    if (report.getApprovedBy() != null) {
        body.append(" by ").append(report.getApprovedBy());
        }
    if (report.getApprovedDate() != null) {
            body.append(" on ").append(report.getApprovedDate());
        }
        body.append(".\n\n");
        body.append("Please find the report attached.\n\n");
        body.append("Regards,\nStudent Feedback System");

    File attachment = new File(reportFolder, report.getFileName());
        return new EmailMessage(lic.getEmail(), subject, body.toString(), attachment);
    }
}


class SmtpEmailService implements NotificationService {

private final EmailConfig config;

public SmtpEmailService(EmailConfig config) {
    this.config = config;
}

@Override
public boolean send(EmailMessage msg) {
try {

    // connecion sttings
        Properties props = new Properties();
        props.put("mail.smtp.auth", "true");
        props.put("mail.smtp.starttls.enable", "true");
        Session session = Session.getInstance(props);
    //create email
    
        MimeMessage mail = new MimeMessage(session);
        mail.setFrom(new InternetAddress(config.getUsername()));
        mail.setRecipients(Message.RecipientType.TO,
                InternetAddress.parse(msg.getTo()));
        mail.setSubject(msg.getSubject());
        
    //Text part

        MimeBodyPart textPart = new MimeBodyPart();
        textPart.setText(msg.getBody());

        Multipart parts = new MimeMultipart();
        parts.addBodyPart(textPart);
    
    //If pdf has then attached it 
        File file = msg.getAttachment();
        if (file != null && file.exists()) {
            MimeBodyPart filePart = new MimeBodyPart();
            filePart.attachFile(file);
            parts.addBodyPart(filePart);
}
        mail.setContent(parts);
        
    // connect the server and sent
    
        Transport transport = session.getTransport("smtp");
        transport.connect(config.getHost(), config.getPort(),
        config.getUsername(), config.getPassword());
        transport.sendMessage(mail, mail.getAllRecipients());
        transport.close();

        return true;

}    catch (Exception e) {
        System.out.println("Email failed: " + e.getMessage());
        return false;
}
}
}


public class EmailDeliveryService implements ApprovalGet{

    private final NotificationService notificationService;
    private final EmailMessageBuilder messageBuilder;
    private final RetryPolicy retryPolicy;
    private final DeliveryRepository deliveryRepository;
    private final ReportRepository reportRepository;
    private final LICRepository licRepository;
    private final AlertService alertService;

public EmailDeliveryService(NotificationService notificationService,
                            EmailMessageBuilder messageBuilder,
                            RetryPolicy retryPolicy,
                            DeliveryRepository deliveryRepository,
                            ReportRepository reportRepository,
                            LICRepository licRepository,
                            AlertService alertService) {
        this.notificationService = notificationService;
        this.messageBuilder = messageBuilder;
        this.retryPolicy = retryPolicy;
        this.deliveryRepository = deliveryRepository;
        this.reportRepository = reportRepository;
        this.licRepository = licRepository;
        this.alertService = alertService;
}

@Override
public void onApproved(String reportId) {
    deliver(reportId);
}

public boolean deliver(String reportId) {
    Report report = reportRepository.findById(reportId);

    if (report == null) {
        System.out.println("Report is not found: " + reportId);
        return false;
}

    if (report.getStatus() != ReportStatus.APPROVED) {
        System.out.println("Report isn't approved.So Email not sent.");
        return false;
}

    LIC lic = licRepository.findById(report.getLicId());
    if (lic == null) {
        System.out.println("LIC not found for report " + reportId);
        return false;
}

EmailMessage message = messageBuilder.build(report, lic);

EmailDelivery delivery = new EmailDelivery(reportId);
boolean sent = attempt(message);
int retries = 0;

while (!sent && retryPolicy.shouldRetry(retries)) {
    retries++;
    delivery.setStatus(DeliveryStatus.RETRYING);
    delivery.setRetryCount(retries);
    deliveryRepository.save(delivery);
    waitBeforeRetry();
    sent = attempt(message);
}

    if (sent) {
        delivery.setStatus(DeliveryStatus.SENT);
    } else {
        delivery.setStatus(DeliveryStatus.FAILED);
        alertService.raiseAlert(AlertType.EMAIL_FAILURE,
            "Report " + reportId + " couldn't be emailed.");
}
           delivery.setLastAttemptDate(LocalDateTime.now());
           deliveryRepository.save(delivery);
return sent;
}

public boolean attempt(EmailMessage message) {
    return notificationService.send(message);
}

private void waitBeforeRetry() {
try {
        Thread.sleep(retryPolicy.getDelaySeconds() * 1000L);
} catch (Exception e) {
        System.out.println("Wait was interrupted.");
       }
    }
}
