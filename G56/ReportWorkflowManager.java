package group56;
import demo.*;
public class ReportWorkflowManager {
    private final AuditLogService auditLogger;
    private final SecurityService security;
    public ReportWorkflowManager(SecurityService security,AuditLogService auditLogger){this.security=security;this.auditLogger=auditLogger;}
    private void check(UserType actor,String action){if(!security.hasPermission(actor,action))throw new SecurityException("Access denied");}
    private void transition(FeedbackReport report,UserType actor,ReportStatus next,String comment){
        ReportStatus old=report.getStatus();
        report.setStatus(next);report.setRejectionComment(comment);
        auditLogger.recordTransition(report.getReportId(),actor.getId(),old,next);
    }
    public void submitForApproval(FeedbackReport report,UserType actor){
        check(actor,"SUBMIT");
        if(report.getStatus()!=ReportStatus.DRAFT && report.getStatus()!=ReportStatus.REJECTED)throw new IllegalStateException("Cannot submit this report");
        transition(report,actor,ReportStatus.PENDING_APPROVAL,"");
    }
    public void approveReport(FeedbackReport report,Dean dean,String comment){
        check(dean,"APPROVE");requirePending(report);transition(report,dean,ReportStatus.APPROVED,"");
    }
    public void rejectReport(FeedbackReport report,Dean dean,String reason){
        check(dean,"REJECT");requirePending(report);
        if(reason==null || reason.isBlank())throw new IllegalArgumentException("Rejection reason required");
        transition(report,dean,ReportStatus.REJECTED,reason);
    }
    private void requirePending(FeedbackReport report){if(report.getStatus()!=ReportStatus.PENDING_APPROVAL)throw new IllegalStateException("Report must be pending");}
}
