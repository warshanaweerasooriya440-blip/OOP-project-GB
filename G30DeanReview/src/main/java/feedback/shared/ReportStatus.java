package feedback.shared;


 //define the possible states of a feedback report.

public enum ReportStatus {
    PENDING_APPROVAL,                //report is waiting for the dean's approval
    APPROVED,                        //dean has approved the report
    REJECTED                         //dean has rejected the report
}
