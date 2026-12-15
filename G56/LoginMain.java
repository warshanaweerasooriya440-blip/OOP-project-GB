package demo;

import group56.SecurityService;
import java.util.List;

public class LoginMain {
    public static void main(String[] args) {
        String adminSalt = SecurityService.generateSalt();
        String deanSalt = SecurityService.generateSalt();
        Admin admin = new Admin("A01", "admin@example.test",
                SecurityService.hashPassword("DemoAdmin123!", adminSalt), adminSalt);
        Dean dean = new Dean("D01", "dean@example.test",
                SecurityService.hashPassword("DemoDean123!", deanSalt), deanSalt);
        SecurityService security = new SecurityService(List.of(admin, dean));
        UserType a = security.authenticate(admin.getEmail(), "DemoAdmin123!");
        UserType d = security.authenticate(dean.getEmail(), "DemoDean123!");
        System.out.println("Admin login successful: " + a.getId());
        System.out.println("Dean login successful: " + d.getId());
        expectDenied(security, admin.getEmail(), "wrong-password", "Wrong password rejected");
        expectDenied(security, "unknown@example.test", "DemoAdmin123!", "Unknown email rejected");
        if (!security.hasPermission(a, "SUBMIT") || security.hasPermission(a, "APPROVE")
                || !security.hasPermission(d, "APPROVE") || !security.hasPermission(d, "REJECT")
                || security.hasPermission(d, "SUBMIT")) {
            throw new AssertionError("Permission test failed");
        }
        System.out.println("Role permission checks passed");
        System.out.println("ALL LOGIN TESTS PASSED");
    }
    private static void expectDenied(SecurityService security, String email, String password, String message) {
        try {
            security.authenticate(email, password);
            throw new AssertionError("Invalid login accepted");
        } catch (SecurityException expected) {
            System.out.println(message);
        }
    }
}
