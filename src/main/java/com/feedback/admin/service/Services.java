package com.feedback.admin.service;

import com.feedback.admin.domain.Domain.Alert;
import com.feedback.admin.domain.Domain.AlertType;
import com.feedback.admin.repository.Repositories.AlertRepository;
import com.feedback.admin.repository.Repositories.DeliveryRepository;
import com.feedback.admin.repository.Repositories.ReportRepository;
import com.feedback.admin.stub.Stubs.EmailDelivery;
import com.feedback.admin.stub.Stubs.FeedbackReport;
import com.feedback.admin.stub.Stubs.ReportRegenerator;
import com.feedback.admin.stub.Stubs.ReportStatus;
import com.feedback.admin.common.Common.AdminConfig;
import com.feedback.admin.common.Common.IdGenerator;
import com.feedback.admin.common.Common.LICRequest;
import com.feedback.admin.common.Common.ModuleRequest;
import com.feedback.admin.common.Common.QuestionRequest;
import com.feedback.admin.common.Common.QuestionType;
import com.feedback.admin.common.Common.ResourceNotFoundException;
import com.feedback.admin.common.Common.Rules;
import com.feedback.admin.common.Common.SemesterRequest;
import com.feedback.admin.common.Common.SessionRequest;
import com.feedback.admin.common.Common.SessionStateException;
import com.feedback.admin.common.Common.ValidationException;
import com.feedback.admin.domain.Domain.AccessCodeBatch;
import com.feedback.admin.domain.Domain.CodeSummary;
import com.feedback.admin.domain.Domain.FeedbackSession;
import com.feedback.admin.domain.Domain.LIC;
import com.feedback.admin.domain.Domain.Module;
import com.feedback.admin.domain.Domain.Semester;
import com.feedback.admin.domain.Domain.SessionStatus;
import com.feedback.admin.repository.Repositories.AccessCodeRepository;
import com.feedback.admin.repository.Repositories.LICRepository;
import com.feedback.admin.repository.Repositories.ModuleRepository;
import com.feedback.admin.repository.Repositories.QuestionRepository;
import com.feedback.admin.repository.Repositories.SemesterRepository;
import com.feedback.admin.repository.Repositories.SessionRepository;
import com.feedback.admin.stub.Stubs.MCQ;
import com.feedback.admin.stub.Stubs.Questions;
import com.feedback.admin.stub.Stubs.Rate_type_question;
import com.feedback.admin.stub.Stubs.Text_Question;
import java.nio.charset.StandardCharsets;
import java.io.ByteArrayOutputStream;
import com.google.zxing.BarcodeFormat;
import com.google.zxing.EncodeHintType;
import com.google.zxing.WriterException;
import com.google.zxing.client.j2se.MatrixToImageWriter;
import com.google.zxing.qrcode.QRCodeWriter;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.HexFormat;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * The business rules of the Admin Panel: validation, modules, LICs, semesters, question bank, sessions and access codes.
 * Each class is a public static nested class, so its name did not change.
 */
public final class Services {
    private Services() { }

    /** Checks a request and reports every mistake at once. */
    public static class RequestValidator {

        public void validate(Object request) {
            if (request == null) {
                throw new ValidationException("Request is required");
            }
            List<String> errors = new ArrayList<>();
            if (request instanceof ModuleRequest) {
                checkModule((ModuleRequest) request, errors);
            } else if (request instanceof LICRequest) {
                checkLic((LICRequest) request, errors);
            } else if (request instanceof SemesterRequest) {
                checkSemester((SemesterRequest) request, errors);
            } else if (request instanceof SessionRequest) {
                checkSession((SessionRequest) request, errors);
            } else if (request instanceof QuestionRequest) {
                checkQuestion((QuestionRequest) request, errors);
            } else {
                throw new ValidationException("Unsupported request type");
            }
            if (!errors.isEmpty()) {
                throw new ValidationException(errors);
            }
        }

        private void checkModule(ModuleRequest r, List<String> errors) {
            if (r.getCode() == null || !Rules.MODULE_CODE.matcher(r.getCode()).matches()) {
                errors.add("Module code must look like EC1022");
            }
            if (Rules.blank(r.getName()) || r.getName().length() > Rules.MAX_NAME) {
                errors.add("Module name is required (max " + Rules.MAX_NAME + " characters)");
            }
            if (r.getLevel() < Rules.MIN_LEVEL || r.getLevel() > Rules.MAX_LEVEL) {
                errors.add("Level must be between " + Rules.MIN_LEVEL + " and " + Rules.MAX_LEVEL);
            }
        }

        private void checkLic(LICRequest r, List<String> errors) {
            if (Rules.blank(r.getName()) || r.getName().length() > Rules.MAX_NAME) {
                errors.add("LIC name is required (max " + Rules.MAX_NAME + " characters)");
            }
            if (r.getEmail() == null || !Rules.EMAIL.matcher(r.getEmail().trim()).matches()) {
                errors.add("LIC e-mail is not valid");
            }
        }

        private void checkSemester(SemesterRequest r, List<String> errors) {
            if (r.getYear() < 2000 || r.getYear() > 2100) {
                errors.add("Year must be between 2000 and 2100");
            }
            if (r.getSemesterNumber() < 1 || r.getSemesterNumber() > 2) {
                errors.add("Semester number must be 1 or 2");
            }
        }

        private void checkSession(SessionRequest r, List<String> errors) {
            if (r.getModuleCode() == null || !Rules.MODULE_CODE.matcher(r.getModuleCode()).matches()) {
                errors.add("Module code must look like EC1022");
            }
            if (r.getYear() < 2000 || r.getYear() > 2100) {
                errors.add("Year must be between 2000 and 2100");
            }
            if (r.getSemesterNumber() < 1 || r.getSemesterNumber() > 2) {
                errors.add("Semester number must be 1 or 2");
            }
            if (Rules.blank(r.getLicId())) {
                errors.add("LIC id is required");
            }
            if (r.getOpenDate() == null || r.getCloseDate() == null) {
                errors.add("Open and close dates are required");
            } else if (!r.getCloseDate().isAfter(r.getOpenDate())) {
                errors.add("Close date must be after open date");
            }
            if (r.getEnrolmentCount() < 1) {
                errors.add("Enrolment count must be at least 1");
            }
            if (r.getMinResponseThreshold() < 1 || r.getMinResponseThreshold() > r.getEnrolmentCount()) {
                errors.add("Minimum response threshold must be between 1 and the enrolment count");
            }
        }

        private void checkQuestion(QuestionRequest r, List<String> errors) {
            if (r.getType() == null) {
                errors.add("Question type is required");
            }
            if (Rules.blank(r.getText()) || r.getText().length() > Rules.MAX_TEXT) {
                errors.add("Question text is required (max " + Rules.MAX_TEXT + " characters)");
            }
            if (Rules.blank(r.getSectionType())) {
                errors.add("Section is required");
            }
            if (r.getType() == QuestionType.MULTIPLE_CHOICE) {
                checkOptions(r.getOptions(), errors);
            }
            if (r.getType() == QuestionType.TEXT && r.getMaxLength() != null
                    && (r.getMaxLength() < 1 || r.getMaxLength() > 1000)) {
                errors.add("Maximum answer length must be between 1 and 1000");
            }
        }

        private void checkOptions(List<String> options, List<String> errors) {
            if (options == null || options.size() < 2) {
                errors.add("A multiple-choice question needs at least 2 options");
                return;
            }
            if (options.size() > 6) {
                errors.add("A multiple-choice question can have at most 6 options");
            }
            Set<String> seen = new HashSet<>();
            for (String option : options) {
                if (Rules.blank(option)) {
                    errors.add("Options must not be blank");
                    return;
                }
                if (!seen.add(option.trim().toLowerCase())) {
                    errors.add("Options must not repeat");
                    return;
                }
            }
        }
    }

    /** Creates, changes and deactivates modules (FR7). Data goes through a ModuleRepository. */
    public static class ModuleService {
        private final ModuleRepository modules;
        private final RequestValidator validator;

        public ModuleService(ModuleRepository modules, RequestValidator validator) {
            this.modules = modules;
            this.validator = validator;
        }

        public Module createModule(ModuleRequest request) {
            validator.validate(request);
            if (modules.findByCode(request.getCode()).isPresent()) {
                throw new ValidationException("Module " + request.getCode() + " already exists");
            }
            Module m = new Module(request.getCode(), request.getName(), request.getLevel());
            modules.save(m);
            return m;
        }

        /** Changes the name and level. The code can never change. */
        public Module updateModule(String code, ModuleRequest request) {
            validator.validate(request);
            Module m = find(code);
            if (!code.equals(request.getCode())) {
                throw new ValidationException("Module code cannot be changed");
            }
            m.setName(request.getName());
            m.setLevel(request.getLevel());
            modules.save(m);
            return m;
        }

        public void deactivateModule(String code) {
            Module m = find(code);
            m.deactivate();
            modules.save(m);
        }

        /** Extra helper (not in the UML): other services use it to look up a module. */
        public Module find(String code) {
            return modules.findByCode(code)
                    .orElseThrow(() -> new ResourceNotFoundException("Module " + code + " not found"));
        }

        public List<Module> listModules() {
            return modules.findAll();
        }
    }

    /** Creates and changes Lecturers in Charge and their e-mail addresses (FR7). */
    public static class LICService {
        private final LICRepository lics;
        private final RequestValidator validator;

        public LICService(LICRepository lics, RequestValidator validator) {
            this.lics = lics;
            this.validator = validator;
        }

        public LIC createLIC(LICRequest request) {
            validator.validate(request);
            if (lics.findByEmail(request.getEmail()).isPresent()) {
                throw new ValidationException(
                        "E-mail " + request.getEmail().trim() + " is already registered");
            }
            LIC lic = new LIC(IdGenerator.next("LIC"), request.getName(), request.getEmail());
            lics.save(lic);
            return lic;
        }

        /** Changes the name and e-mail. The e-mail must not belong to another LIC. */
        public LIC updateLIC(String id, LICRequest request) {
            validator.validate(request);
            LIC lic = find(id);
            for (LIC other : lics.findAll()) {
                boolean sameEmail = other.getEmail().equalsIgnoreCase(request.getEmail().trim());
                if (sameEmail && !other.getUserId().equals(id)) {
                    throw new ValidationException(
                            "E-mail " + request.getEmail().trim() + " is already registered");
                }
            }
            lic.setName(request.getName());
            lic.updateEmail(request.getEmail());
            lics.save(lic);
            return lic;
        }

        public void deactivateLIC(String id) {
            LIC lic = find(id);
            lic.deactivate();
            lics.save(lic);
        }

        /** Extra helper (not in the UML): other services use it to look up an LIC. */
        public LIC find(String id) {
            return lics.findById(id)
                    .orElseThrow(() -> new ResourceNotFoundException("LIC " + id + " not found"));
        }

        public List<LIC> listLICs() {
            return lics.findAll();
        }
    }

    /** Creates semesters (FR7). A session can only use a semester that was created here. */
    public static class SemesterService {
        private final SemesterRepository semesters;
        private final RequestValidator validator;

        public SemesterService(SemesterRepository semesters, RequestValidator validator) {
            this.semesters = semesters;
            this.validator = validator;
        }

        public Semester createSemester(SemesterRequest request) {
            validator.validate(request);
            Semester s = new Semester(request.getYear(), request.getSemesterNumber());
            if (semesters.findByLabel(s.getLabel()).isPresent()) {
                throw new ValidationException("Semester " + s.getLabel() + " already exists");
            }
            semesters.save(s);
            return s;
        }

        /** Updates a semester key. The controller prevents edits after sessions reference it. */
        public Semester updateSemester(int oldYear, int oldSemesterNumber, SemesterRequest request) {
            validator.validate(request);
            String oldLabel = new Semester(oldYear, oldSemesterNumber).getLabel();
            Semester old = semesters.findByLabel(oldLabel)
                    .orElseThrow(() -> new ResourceNotFoundException("Semester " + oldLabel + " not found"));
            Semester updated = new Semester(request.getYear(), request.getSemesterNumber());
            if (!oldLabel.equals(updated.getLabel()) && semesters.findByLabel(updated.getLabel()).isPresent()) {
                throw new ValidationException("Semester " + updated.getLabel() + " already exists");
            }
            semesters.deleteByLabel(oldLabel);
            semesters.save(updated);
            return updated;
        }

        /** Extra helper (not in the UML): other services use it to look up a semester. */
        public Semester find(int year, int semesterNumber) {
            String label = new Semester(year, semesterNumber).getLabel();
            return semesters.findByLabel(label)
                    .orElseThrow(() -> new ResourceNotFoundException("Semester " + label + " not found"));
        }

        public List<Semester> listSemesters() {
            return semesters.findAll();
        }
    }

    /** Builds the right kind of question from the editor form (Factory pattern). */
    public static final class QuestionFactory {
        /** Default longest answer for a free-text question. */
        public static final int DEFAULT_TEXT_LENGTH = 250;

        private QuestionFactory() { }

        /** @param r a request that has already passed the validator */
        public static Questions create(String id, QuestionRequest r) {
            String text = r.getText().trim();
            String section = r.getSectionType().trim();
            switch (r.getType()) {
                case RATING:
                    return new Rate_type_question(id, text, r.isCompulsory(), section);
                case MULTIPLE_CHOICE:
                    List<String> options = new ArrayList<>();
                    for (String option : r.getOptions()) {
                        options.add(option.trim());
                    }
                    return new MCQ(id, text, r.isCompulsory(), section, options);
                default:
                    int max = r.getMaxLength() == null ? DEFAULT_TEXT_LENGTH : r.getMaxLength();
                    return new Text_Question(id, text, r.isCompulsory(), section, max);
            }
        }
    }

    /** Manages the question bank: add, edit and deactivate (FR8). Questions are never deleted. */
    public static class QuestionBankService {
        private final QuestionRepository questions;
        private final RequestValidator validator;

        public QuestionBankService(QuestionRepository questions, RequestValidator validator) {
            this.questions = questions;
            this.validator = validator;
        }

        public Questions addQuestion(QuestionRequest request) {
            validator.validate(request);
            Questions q = QuestionFactory.create(IdGenerator.next("Q"), request);
            questions.save(q);
            return q;
        }

        /** Replaces the content but keeps the id and the active state. The type cannot change. */
        public Questions editQuestion(String id, QuestionRequest request) {
            validator.validate(request);
            Questions old = find(id);
            if (typeOf(old) != request.getType()) {
                throw new ValidationException("The type of an existing question cannot be changed");
            }
            Questions updated = QuestionFactory.create(id, request);
            if (!old.isActive()) {
                updated.deactivate();
            }
            questions.save(updated);
            return updated;
        }

        public void deactivateQuestion(String id) {
            Questions q = find(id);
            q.deactivate();
            questions.save(q);
        }

        /** Extra helper (not in the UML): other services use it to look up a question. */
        public Questions find(String id) {
            return questions.findById(id)
                    .orElseThrow(() -> new ResourceNotFoundException("Question " + id + " not found"));
        }

        public List<Questions> listActive() {
            return questions.findAllActive();
        }

        public List<Questions> listAll() {
            return questions.findAll();
        }

        private static QuestionType typeOf(Questions q) {
            if (q instanceof Rate_type_question) {
                return QuestionType.RATING;
            }
            if (q instanceof MCQ) {
                return QuestionType.MULTIPLE_CHOICE;
            }
            if (q instanceof Text_Question) {
                return QuestionType.TEXT;
            }
            throw new IllegalStateException("Unknown question class " + q.getClass().getName());
        }
    }

    /**
     * Observer contract: a class that must react when feedback collection ends. G19 uses it to
     * check the minimum-response threshold, and G45 uses it to start the report. It is called only
     * when an OPEN session is closed, never when a SCHEDULED session is cancelled (no responses).
     */
    @FunctionalInterface
    public interface SessionClosedListener {
        void onSessionClosed(FeedbackSession session);
    }

    /**
     * Creates feedback sessions, edits them, assigns their questions, opens and closes them
     * (FR2, FR7, FR8, FR9). A session that is no longer SCHEDULED can never be edited.
     */
    public static class SessionService {
        private static final Logger LOG = Logger.getLogger(SessionService.class.getName());

        private final List<SessionClosedListener> listeners = new ArrayList<>();
        private final RequestValidator validator;
        private final SessionRepository sessions;
        private final ModuleService moduleService;
        private final LICService licService;
        private final SemesterService semesterService;
        private final QuestionBankService questionService;

        public SessionService(RequestValidator validator, SessionRepository sessions,
                              ModuleService moduleService, LICService licService,
                              SemesterService semesterService, QuestionBankService questionService) {
            this.validator = validator;
            this.sessions = sessions;
            this.moduleService = moduleService;
            this.licService = licService;
            this.semesterService = semesterService;
            this.questionService = questionService;
        }

        public FeedbackSession createSession(SessionRequest request) {
            validator.validate(request);
            Module module = moduleService.find(request.getModuleCode());
            if (!module.isActive()) {
                throw new ValidationException("Module " + module.getCode() + " is deactivated");
            }
            LIC lic = licService.find(request.getLicId());
            if (!lic.isActive()) {
                throw new ValidationException("LIC " + lic.getName() + " is deactivated");
            }
            Semester semester = semesterService.find(request.getYear(), request.getSemesterNumber());
            for (FeedbackSession s : sessions.findAll()) {
                boolean same = s.getModule().getCode().equals(module.getCode())
                        && s.getLicId().equals(lic.getUserId())
                        && s.getSemester().getLabel().equals(semester.getLabel());
                if (same && s.getStatus() != SessionStatus.CLOSED) {
                    throw new ValidationException(
                            "A live session already exists for this module, LIC and semester");
                }
            }
            FeedbackSession s = new FeedbackSession(module, semester, lic.getUserId(),
                    request.getOpenDate(), request.getCloseDate(),
                    request.getEnrolmentCount(), request.getMinResponseThreshold());
            sessions.save(s);
            return s;
        }

        /** Changes dates, enrolment and threshold. Module, LIC and semester cannot change. */
        public FeedbackSession updateSession(String sessionId, SessionRequest request) {
            validator.validate(request);
            FeedbackSession s = find(sessionId);
            String label = new Semester(request.getYear(), request.getSemesterNumber()).getLabel();
            if (!s.getModule().getCode().equals(request.getModuleCode())
                    || !s.getLicId().equals(request.getLicId())
                    || !s.getSemester().getLabel().equals(label)) {
                throw new ValidationException("Module, LIC and semester of a session cannot be changed");
            }
            s.reschedule(request.getOpenDate(), request.getCloseDate(),
                    request.getEnrolmentCount(), request.getMinResponseThreshold());
            sessions.save(s);
            return s;
        }

        /** Assigns the question set. Every question must exist and be active. */
        public void assignQuestions(String sessionId, List<String> qIds) {
            FeedbackSession s = find(sessionId);
            if (qIds == null || qIds.isEmpty()) {
                throw new ValidationException("At least one question is required");
            }
            for (String id : new LinkedHashSet<>(qIds)) {
                Questions q = questionService.find(id);
                if (!q.isActive()) {
                    throw new ValidationException("Question " + id + " is deactivated");
                }
            }
            s.assignQuestions(qIds);
            sessions.save(s);
        }

        public void openSession(String sessionId) {
            FeedbackSession s = find(sessionId);
            s.open();
            sessions.save(s);
        }

        public void closeSession(String sessionId) {
            FeedbackSession s = find(sessionId);
            boolean wasOpen = s.getStatus() == SessionStatus.OPEN;
            s.close();
            sessions.save(s);
            if (wasOpen) {
                notifyClosed(s);
            }
        }

        /** Registers a listener (G19, G45) that is told when an OPEN session closes (Observer pattern). */
        public void addSessionClosedListener(SessionClosedListener listener) {
            if (listener == null) {
                throw new ValidationException("Listener is required");
            }
            listeners.add(listener);
        }

        /** One failing listener must not stop the others or undo the close, so errors are logged. */
        private void notifyClosed(FeedbackSession s) {
            for (SessionClosedListener listener : listeners) {
                try {
                    listener.onSessionClosed(s);
                } catch (RuntimeException e) {
                    LOG.log(Level.WARNING, "A listener failed for closed session " + s.getSessionId(), e);
                }
            }
        }

        /**
         * Applies the schedule for one day: sessions whose close date has passed are closed, and
         * SCHEDULED sessions whose open date has arrived are opened (if they have questions).
         * @return how many sessions changed status
         */
        public int applySchedule(LocalDate today) {
            int changed = 0;
            for (FeedbackSession s : sessions.findAll()) {
                if (s.getStatus() == SessionStatus.CLOSED) {
                    continue;
                }
                if (today.isAfter(s.getCloseDate())) {
                    boolean wasOpen = s.getStatus() == SessionStatus.OPEN;
                    s.close();
                    sessions.save(s);
                    changed++;
                    if (wasOpen) {
                        notifyClosed(s);
                    }
                } else if (s.getStatus() == SessionStatus.SCHEDULED && !today.isBefore(s.getOpenDate())) {
                    try {
                        s.open();
                        sessions.save(s);
                        changed++;
                    } catch (SessionStateException noQuestionsYet) {
                        // stays SCHEDULED until questions are assigned
                    }
                }
            }
            return changed;
        }

        /** Extra helper (not in the UML): other services look up a session with it. */
        public FeedbackSession find(String sessionId) {
            return sessions.findById(sessionId)
                    .orElseThrow(() -> new ResourceNotFoundException("Session " + sessionId + " not found"));
        }

        public List<FeedbackSession> listSessions() {
            return sessions.findAll();
        }
    }

    /** Makes access codes and their hashes. Only the hash is stored, so codes stay anonymous. */
    public interface CodeGenerator {
        String newCode();
        String hash(String code);
    }

    /**
     * Makes random codes with SecureRandom and hashes them with SHA-256. Letters and digits that
     * look alike (0/O, 1/I) are left out, so students can type the codes easily.
     */
    public static class SecureCodeGenerator implements CodeGenerator {
        private static final String ALPHABET = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789";
        private final SecureRandom random = new SecureRandom();
        private final int length;

        /** @param length number of characters in a code (without the dash), at least 6 */
        public SecureCodeGenerator(int length) {
            if (length < 6) {
                throw new IllegalArgumentException("Code length must be at least 6");
            }
            this.length = length;
        }

        @Override
        public String newCode() {
            StringBuilder sb = new StringBuilder();
            for (int i = 0; i < length; i++) {
                if (i > 0 && i % 5 == 0) {
                    sb.append('-');
                }
                sb.append(ALPHABET.charAt(random.nextInt(ALPHABET.length())));
            }
            return sb.toString();
        }

        @Override
        public String hash(String code) {
            String normal = code == null ? "" : code.replace("-", "").replace(" ", "");
            normal = normal.toUpperCase(Locale.ROOT);
            try {
                MessageDigest md = MessageDigest.getInstance("SHA-256");
                return HexFormat.of().formatHex(md.digest(normal.getBytes(StandardCharsets.UTF_8)));
            } catch (NoSuchAlgorithmException e) {
                throw new IllegalStateException("SHA-256 is not available", e);
            }
        }
    }

    /** Turns a link into a QR code image (as bytes). */
    public interface QrCodeGenerator {
        byte[] generate(String link);
    }

    /** Generates a real PNG QR image containing the shared feedback-session URL. */
    public static class RealQrCodeGenerator implements QrCodeGenerator {
        @Override
        public byte[] generate(String link) {
            try {
                var hints = new java.util.EnumMap<EncodeHintType, Object>(EncodeHintType.class);
                hints.put(EncodeHintType.CHARACTER_SET, "UTF-8");
                hints.put(EncodeHintType.MARGIN, 2);
                var matrix = new QRCodeWriter().encode(link, BarcodeFormat.QR_CODE, 320, 320, hints);
                ByteArrayOutputStream output = new ByteArrayOutputStream();
                MatrixToImageWriter.writeToStream(matrix, "PNG", output);
                return output.toByteArray();
            } catch (WriterException | java.io.IOException e) {
                throw new IllegalStateException("Could not generate the session QR image", e);
            }
        }
    }

    /**
     * Makes single-use access codes and the session QR code (FR9, Section 8).
     * Anonymity rules: only HASHES are stored, the plain codes are returned once, the hashes are
     * shuffled before saving, and the summary shows counts only.
     */
    public static class AccessCodeService {
        private final AccessCodeRepository codes;
        private final SessionService sessionService;
        private final CodeGenerator generator;
        private final QrCodeGenerator qr;
        private final AdminConfig config;
        private final SecureRandom random = new SecureRandom();

        public AccessCodeService(AccessCodeRepository codes, SessionService sessionService,
                                 CodeGenerator generator, QrCodeGenerator qr, AdminConfig config) {
            this.codes = codes;
            this.sessionService = sessionService;
            this.generator = generator;
            this.qr = qr;
            this.config = config;
        }

        /**
         * Makes a batch of codes. The total for a session may not pass its enrolment count,
         * otherwise a student could submit twice.
         * @return the plain codes, to be shown or downloaded ONCE
         */
        public AccessCodeBatch generateBatch(String sessionId, int count) {
            FeedbackSession session = sessionService.find(sessionId);
            if (session.getStatus() == SessionStatus.CLOSED) {
                throw new SessionStateException("Cannot generate codes for a closed session");
            }
            if (count < 1) {
                throw new ValidationException("Number of codes must be greater than 0");
            }
            if (count > config.getMaxCodesPerBatch()) {
                throw new ValidationException(
                        "At most " + config.getMaxCodesPerBatch() + " codes can be made at once");
            }
            int existing = codes.countTotal(sessionId);
            if (existing + count > session.getEnrolmentCount()) {
                throw new ValidationException("Codes would pass the enrolment count (" + existing
                        + " already made, enrolment " + session.getEnrolmentCount() + ")");
            }
            Set<String> plain = new LinkedHashSet<>();
            while (plain.size() < count) {
                plain.add(generator.newCode());
            }
            List<String> hashes = new ArrayList<>();
            for (String code : plain) {
                hashes.add(generator.hash(code));
            }
            Collections.shuffle(hashes, random);
            codes.saveHashes(sessionId, hashes);
            return new AccessCodeBatch(sessionId, new ArrayList<>(plain));
        }

        /** Makes the remaining codes, up to the enrolment count. */
        public AccessCodeBatch generateBatch(String sessionId) {
            FeedbackSession session = sessionService.find(sessionId);
            int remaining = session.getEnrolmentCount() - codes.countTotal(sessionId);
            if (remaining < 1) {
                throw new ValidationException("All codes for this session were already generated");
            }
            return generateBatch(sessionId, remaining);
        }

        /** @return counts only: made, used and unused. Never who used a code or when. */
        public CodeSummary getSummary(String sessionId) {
            sessionService.find(sessionId);
            return new CodeSummary(codes.countTotal(sessionId), codes.countUsed(sessionId));
        }

        /** @return the link students open. It is the same for everyone and holds no code. */
        public String getSessionLink(String sessionId) {
            sessionService.find(sessionId);
            return config.getBaseUrl() + "/feedback?session=" + sessionId;
        }

        public byte[] getQr(String sessionId) {
            return qr.generate(getSessionLink(sessionId));
        }
    }

    /**
     * Alerts for the Administrator. G19 raises LOW_RESPONSES and G71 raises EMAIL_FAILURE by
     * calling raiseAlert. The Administrator reads them with listAlerts (FR15, FR21).
     */
    public static class AlertService {
        private final AlertRepository alerts;

        public AlertService(AlertRepository alerts) {
            this.alerts = alerts;
        }

        /** The message must never contain student-identifying data. */
        public void raiseAlert(AlertType type, String message) {
            alerts.save(new Alert(type, message));
        }

        public List<Alert> listAlerts() {
            return alerts.findAll();
        }
    }

    /**
     * Lets the Administrator see reports and handle rejected ones (FR16, FR18). A rejected report
     * can be regenerated (G45 builds it again, status DRAFT) and then resubmitted
     * (status PENDING_APPROVAL). Resubmitting straight from REJECTED is also allowed.
     * NOTE: these transitions must be confirmed with G56.
     */
    public static class ReportManagementService {
        private final ReportRepository reports;
        private final ReportRegenerator regenerator;

        public ReportManagementService(ReportRepository reports, ReportRegenerator regenerator) {
            this.reports = reports;
            this.regenerator = regenerator;
        }

        public List<FeedbackReport> listReports() {
            return reports.findAll();
        }

        public List<FeedbackReport> listByStatus(ReportStatus status) {
            List<FeedbackReport> result = new ArrayList<>();
            for (FeedbackReport r : reports.findAll()) {
                if (r.getStatus() == status) {
                    result.add(r);
                }
            }
            return result;
        }

        public void regenerate(String reportId) {
            FeedbackReport r = find(reportId);
            if (r.getStatus() != ReportStatus.REJECTED) {
                throw new ValidationException(
                        "Only a REJECTED report can be regenerated (now " + r.getStatus() + ")");
            }
            regenerator.regenerate(reportId);
            reports.updateStatus(reportId, ReportStatus.DRAFT);
        }

        public void resubmit(String reportId) {
            FeedbackReport r = find(reportId);
            if (r.getStatus() != ReportStatus.DRAFT && r.getStatus() != ReportStatus.REJECTED) {
                throw new ValidationException(
                        "Only a DRAFT or REJECTED report can be resubmitted (now " + r.getStatus() + ")");
            }
            reports.updateStatus(reportId, ReportStatus.PENDING_APPROVAL);
        }

        private FeedbackReport find(String reportId) {
            return reports.findById(reportId)
                    .orElseThrow(() -> new ResourceNotFoundException("Report " + reportId + " not found"));
        }
    }

    /** Lets the Administrator see SENT, FAILED or RETRYING for each e-mailed report (FR22). */
    public static class DeliveryStatusService {
        private final DeliveryRepository deliveries;

        public DeliveryStatusService(DeliveryRepository deliveries) {
            this.deliveries = deliveries;
        }

        public List<EmailDelivery> listDeliveries() {
            return deliveries.findAll();
        }
    }
}
