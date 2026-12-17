package group56;
import java.time.Instant;
import java.util.*;
public class AuditLogService {
    private final Map<String,List<String>> logs=new HashMap<>();
    public void recordTransition(String reportId,String actorId,ReportStatus fromStatus,ReportStatus toStatus){
        logs.computeIfAbsent(reportId,k->new ArrayList<>()).add(Instant.now()+" | "+actorId+" | "+fromStatus+" -> "+toStatus);
    }
    public List<String> getLogsForReport(String reportId){return List.copyOf(logs.getOrDefault(reportId,List.of()));}
}
