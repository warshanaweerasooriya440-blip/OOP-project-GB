package group56;
public class FeedbackReport {
    private final String reportId, moduleCode;
    private ReportStatus status = ReportStatus.DRAFT;
    private String rejectionComment = "";
    public FeedbackReport(String reportId,String moduleCode){this.reportId=reportId;this.moduleCode=moduleCode;}
    public String getReportId(){return reportId;}
    public String getModuleCode(){return moduleCode;}
    public ReportStatus getStatus(){return status;}
    public String getRejectionComment(){return rejectionComment;}
    void setStatus(ReportStatus status){this.status=status;}
    void setRejectionComment(String comment){this.rejectionComment=comment;}
}
