package com.feedback.admin.repository;

import com.feedback.admin.common.Common.ResourceNotFoundException;
import com.feedback.admin.domain.Domain.Alert;
import com.feedback.admin.stub.Stubs.EmailDelivery;
import com.feedback.admin.stub.Stubs.FeedbackReport;
import com.feedback.admin.stub.Stubs.ReportStatus;
import com.feedback.admin.domain.Domain.FeedbackSession;
import com.feedback.admin.domain.Domain.LIC;
import com.feedback.admin.domain.Domain.Module;
import com.feedback.admin.domain.Domain.Semester;
import com.feedback.admin.stub.Stubs.Questions;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Repository interfaces (how data is saved and read) and their in-memory implementations. G18 writes the database versions behind the same interfaces.
 * Each class is a public static nested class, so its name did not change.
 */
public final class Repositories {
    private Repositories() { }

    /** Saves and reads modules. G18 writes the database version later. */
    public interface ModuleRepository {
        void save(Module module);

        Optional<Module> findByCode(String code);

        List<Module> findAll();
    }

    /** Saves and reads LICs. G18 writes the database version later. */
    public interface LICRepository {
        void save(LIC lic);

        Optional<LIC> findById(String id);

        Optional<LIC> findByEmail(String email);

        List<LIC> findAll();
    }

    /** Saves and reads semesters. G18 writes the database version later. */
    public interface SemesterRepository {
        void save(Semester semester);

        Optional<Semester> findByLabel(String label);

        void deleteByLabel(String label);

        List<Semester> findAll();
    }

    /** Saves and reads feedback sessions (shared with G69). G18 writes the database version later. */
    public interface SessionRepository {
        void save(FeedbackSession session);

        Optional<FeedbackSession> findById(String id);

        List<FeedbackSession> findAll();
    }

    /** Saves and reads questions (the Questions class belongs to G8). */
    public interface QuestionRepository {
        void save(Questions question);

        Optional<Questions> findById(String id);

        List<Questions> findAllActive();

        List<Questions> findAll();
    }

    /**
     * Stores access code HASHES for each session. There is deliberately no method that returns
     * who used a code or when. markUsedByHash is what G8's Annonimity and G69 call when a student
     * enters a code.
     */
    public interface AccessCodeRepository {
        void saveHashes(String sessionId, List<String> hashes);

        int countTotal(String sessionId);

        int countUsed(String sessionId);

        /** @return true if the hash existed and was unused (it is now used), otherwise false. */
        boolean markUsedByHash(String hash);
    }

    /** Keeps modules in memory, so the Admin Panel works without a database. */
    public static class InMemoryModuleRepository implements ModuleRepository {
        private final Map<String, Module> data = new LinkedHashMap<>();

        @Override
        public void save(Module module) {
            data.put(module.getCode(), module);
        }

        @Override
        public Optional<Module> findByCode(String code) {
            return Optional.ofNullable(data.get(code));
        }

        @Override
        public List<Module> findAll() {
            return new ArrayList<>(data.values());
        }
    }

    /** Keeps LICs in memory, so the Admin Panel works without a database. */
    public static class InMemoryLICRepository implements LICRepository {
        private final Map<String, LIC> data = new LinkedHashMap<>();

        @Override
        public void save(LIC lic) {
            data.put(lic.getUserId(), lic);
        }

        @Override
        public Optional<LIC> findById(String id) {
            return Optional.ofNullable(data.get(id));
        }

        @Override
        public Optional<LIC> findByEmail(String email) {
            for (LIC lic : data.values()) {
                if (lic.getEmail().equalsIgnoreCase(email.trim())) {
                    return Optional.of(lic);
                }
            }
            return Optional.empty();
        }

        @Override
        public List<LIC> findAll() {
            return new ArrayList<>(data.values());
        }
    }

    /** Keeps semesters in memory, so the Admin Panel works without a database. */
    public static class InMemorySemesterRepository implements SemesterRepository {
        private final Map<String, Semester> data = new LinkedHashMap<>();

        @Override
        public void save(Semester semester) {
            data.put(semester.getLabel(), semester);
        }

        @Override
        public Optional<Semester> findByLabel(String label) {
            return Optional.ofNullable(data.get(label));
        }

        @Override
        public void deleteByLabel(String label) {
            data.remove(label);
        }

        @Override
        public List<Semester> findAll() {
            return new ArrayList<>(data.values());
        }
    }

    /** Keeps sessions in memory, so the Admin Panel works without a database. */
    public static class InMemorySessionRepository implements SessionRepository {
        private final Map<String, FeedbackSession> data = new LinkedHashMap<>();

        @Override
        public void save(FeedbackSession session) {
            data.put(session.getSessionId(), session);
        }

        @Override
        public Optional<FeedbackSession> findById(String id) {
            return Optional.ofNullable(data.get(id));
        }

        @Override
        public List<FeedbackSession> findAll() {
            return new ArrayList<>(data.values());
        }
    }

    /** Keeps questions in memory, so the Admin Panel works without a database. */
    public static class InMemoryQuestionRepository implements QuestionRepository {
        private final Map<String, Questions> data = new LinkedHashMap<>();

        @Override
        public void save(Questions question) {
            data.put(question.getId(), question);
        }

        @Override
        public Optional<Questions> findById(String id) {
            return Optional.ofNullable(data.get(id));
        }

        @Override
        public List<Questions> findAllActive() {
            List<Questions> result = new ArrayList<>();
            for (Questions q : data.values()) {
                if (q.isActive()) {
                    result.add(q);
                }
            }
            return result;
        }

        @Override
        public List<Questions> findAll() {
            return new ArrayList<>(data.values());
        }
    }

    /**
     * Keeps code hashes in memory. A plain HashMap is used on purpose, so the stored order does
     * not follow the order in which codes were created or used.
     */
    public static class InMemoryAccessCodeRepository implements AccessCodeRepository {
        /** session id -> (hash -> used?) */
        private final Map<String, Map<String, Boolean>> data = new HashMap<>();

        @Override
        public void saveHashes(String sessionId, List<String> hashes) {
            for (String hash : hashes) {
                for (Map<String, Boolean> codes : data.values()) {
                    if (codes.containsKey(hash)) {
                        throw new IllegalStateException("Duplicate access code hash");
                    }
                }
            }
            Map<String, Boolean> codes = data.computeIfAbsent(sessionId, k -> new HashMap<>());
            for (String hash : hashes) {
                codes.put(hash, Boolean.FALSE);
            }
        }

        @Override
        public int countTotal(String sessionId) {
            return data.getOrDefault(sessionId, new HashMap<>()).size();
        }

        @Override
        public int countUsed(String sessionId) {
            int used = 0;
            for (Boolean flag : data.getOrDefault(sessionId, new HashMap<>()).values()) {
                if (flag) {
                    used++;
                }
            }
            return used;
        }

        @Override
        public boolean markUsedByHash(String hash) {
            for (Map<String, Boolean> codes : data.values()) {
                Boolean used = codes.get(hash);
                if (used != null) {
                    if (used) {
                        return false;
                    }
                    codes.put(hash, Boolean.TRUE);
                    return true;
                }
            }
            return false;
        }
    }

    /** Saves and reads alerts. */
    public interface AlertRepository {
        void save(Alert alert);
        List<Alert> findAll();
    }

    /** Keeps alerts in memory, so the Admin Panel works without a database. */
    public static class InMemoryAlertRepository implements AlertRepository {
        private final List<Alert> data = new ArrayList<>();

        @Override
        public void save(Alert alert) {
            data.add(alert);
        }

        @Override
        public List<Alert> findAll() {
            return new ArrayList<>(data);
        }
    }

    /** Shared report storage (G56, G45, G30, G71, G77). */
    public interface ReportRepository {
        void save(FeedbackReport report);
        List<FeedbackReport> findAll();
        Optional<FeedbackReport> findById(String id);
        void updateStatus(String id, ReportStatus status);
    }

    /** Keeps reports in memory, so the Admin Panel works without a database. */
    public static class InMemoryReportRepository implements ReportRepository {
        private final Map<String, FeedbackReport> data = new LinkedHashMap<>();

        @Override
        public void save(FeedbackReport report) {
            data.put(report.getReportId(), report);
        }

        @Override
        public List<FeedbackReport> findAll() {
            return new ArrayList<>(data.values());
        }

        @Override
        public Optional<FeedbackReport> findById(String id) {
            return Optional.ofNullable(data.get(id));
        }

        @Override
        public void updateStatus(String id, ReportStatus status) {
            FeedbackReport report = data.get(id);
            if (report == null) {
                throw new ResourceNotFoundException("Report " + id + " not found");
            }
            report.setStatus(status);
        }
    }

    /** E-mail delivery records written by G71. The Admin Panel only reads them (FR22). */
    public interface DeliveryRepository {
        void save(EmailDelivery delivery);
        List<EmailDelivery> findAll();
    }

    /** Keeps delivery records in memory, so the Admin Panel works without a database. */
    public static class InMemoryDeliveryRepository implements DeliveryRepository {
        private final List<EmailDelivery> data = new ArrayList<>();

        @Override
        public void save(EmailDelivery delivery) {
            data.add(delivery);
        }

        @Override
        public List<EmailDelivery> findAll() {
            return new ArrayList<>(data);
        }
    }
}
