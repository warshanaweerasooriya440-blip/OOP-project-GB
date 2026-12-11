package feedback.dean;

//Notify the email service about the approval event

interface ApprovalEventPublisher {
    void publishApproved(String reportId);
}
