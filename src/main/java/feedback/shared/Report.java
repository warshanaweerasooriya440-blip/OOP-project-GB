package feedback.shared;

public class Report {
    private String id;
    private String fileName;
    private String licId;
    private ReportStatus status;
    private String approvedBy;
    private String approvedDate;

    public Report(String id, String fileName, String licId, ReportStatus status,
                  String approvedBy, String approvedDate) {
        this.id = id;
        this.fileName = fileName;
        this.licId = licId;
        this.status = status;
        this.approvedBy = approvedBy;
        this.approvedDate = approvedDate;
    }

    public String getId() { return id; }
    public String getFileName() { return fileName; }
    public String getLicId() { return licId; }
    public ReportStatus getStatus() { return status; }
    public String getApprovedBy() { return approvedBy; }
    public String getApprovedDate() { return approvedDate; }
}
