package feedback.dean;

//Notify the email service about the approval event

public interface ApprovalEventPublisher {
    void publishApproved(String reportId);
}
