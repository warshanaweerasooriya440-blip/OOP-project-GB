package demo;
import group56.*;
import java.util.List;
public class Main {
    public static void main(String[] args){
        String a=SecurityService.generateSalt(),d=SecurityService.generateSalt();
        Admin admin=new Admin("A01","admin@example.test",SecurityService.hashPassword("DemoAdmin123!",a),a);
        Dean dean=new Dean("D01","dean@example.test",SecurityService.hashPassword("DemoDean123!",d),d);
        SecurityService security=new SecurityService(List.of(admin,dean));
        AuditLogService audit=new AuditLogService();
        ReportWorkflowManager workflow=new ReportWorkflowManager(security,audit);
        UserType actor=security.authenticate(admin.getEmail(),"DemoAdmin123!");
        Dean reviewer=(Dean)security.authenticate(dean.getEmail(),"DemoDean123!");
        FeedbackReport report=new FeedbackReport("R001","EC2493");
        System.out.println(report.getStatus());
        workflow.submitForApproval(report,actor);System.out.println(report.getStatus());
        workflow.rejectReport(report,reviewer,"Update report");System.out.println(report.getStatus());
        workflow.submitForApproval(report,actor);System.out.println(report.getStatus());
        workflow.approveReport(report,reviewer,"");System.out.println(report.getStatus());
        audit.getLogsForReport("R001").forEach(System.out::println);
        try{workflow.submitForApproval(new FeedbackReport("R002","EC2493"),reviewer);throw new AssertionError("Permission check failed");}catch(SecurityException expected){System.out.println("Permission check passed");}
        try{workflow.rejectReport(report,reviewer,"test");throw new AssertionError("State check failed");}catch(IllegalStateException expected){System.out.println("State check passed");}
    }
}
