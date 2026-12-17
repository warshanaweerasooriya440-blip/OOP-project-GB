package feedback.shared;

public interface ReportRepository {
    Report findById(String reportId);
}
