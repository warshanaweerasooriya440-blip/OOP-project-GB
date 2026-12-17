package com.feedback.admin.web;

import demo.Admin;
import demo.Dean;
import demo.UserType;
import group56.SecurityService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.util.List;
import org.springframework.context.annotation.Configuration;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.HandlerInterceptor;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * Staff login controller wired to G56's SecurityService (salted password hashing
 * and role-based access). Routes Admin to / and Dean to /dean while keeping /feedback open (FR23, FR24).
 */
@Controller
public class LoginController {

    private final SecurityService securityService;

    public LoginController() {
        String adminSalt = SecurityService.generateSalt();
        String deanSalt = SecurityService.generateSalt();
        Admin defaultAdmin = new Admin("A01", "admin@sliit.lk",
                SecurityService.hashPassword("AdminPass123!", adminSalt), adminSalt);
        Dean defaultDean = new Dean("D01", "dean@sliit.lk",
                SecurityService.hashPassword("DeanPass123!", deanSalt), deanSalt);
        this.securityService = new SecurityService(List.of(defaultAdmin, defaultDean));
    }

    @GetMapping("/login")
    public String showLogin(HttpSession session) {
        Object role = session.getAttribute("staffRole");
        if ("DEAN".equals(role)) {
            return "redirect:/dean";
        }
        if ("ADMIN".equals(role)) {
            return "redirect:/";
        }
        return "login";
    }

    @PostMapping("/login")
    public String doLogin(@RequestParam String email,
                          @RequestParam String password,
                          HttpSession session,
                          Model model) {
        try {
            UserType user = securityService.authenticate(email.trim(), password);
            session.setAttribute("loggedInStaff", user.getId());
            session.setAttribute("staffEmail", user.getEmail());
            if (user instanceof Dean) {
                session.setAttribute("staffRole", "DEAN");
                return "redirect:/dean";
            }
            session.setAttribute("staffRole", "ADMIN");
            return "redirect:/";
        } catch (SecurityException e) {
            model.addAttribute("error", "Invalid email or password.");
            return "login";
        }
    }

    @GetMapping("/logout")
    public String logout(HttpSession session) {
        session.invalidate();
        return "redirect:/login";
    }

    /** Protects Admin Panel (/) and Dean Portal (/dean) by role while leaving /feedback open (FR23). */
    @Configuration
    public static class AdminAuthInterceptorConfig implements WebMvcConfigurer {
        @Override
        public void addInterceptors(InterceptorRegistry registry) {
            registry.addInterceptor(new HandlerInterceptor() {
                @Override
                public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler)
                        throws Exception {
                    HttpSession session = request.getSession(false);
                    if (session == null || session.getAttribute("loggedInStaff") == null) {
                        response.sendRedirect("/login");
                        return false;
                    }
                    String role = (String) session.getAttribute("staffRole");
                    String path = request.getRequestURI();
                    if (path.startsWith("/dean") && !"DEAN".equals(role)) {
                        response.sendRedirect("/");
                        return false;
                    }
                    if (!path.startsWith("/dean") && "DEAN".equals(role)) {
                        response.sendRedirect("/dean");
                        return false;
                    }
                    return true;
                }
            }).excludePathPatterns("/login", "/logout", "/feedback", "/feedback/**", "/error");
        }
    }
}
