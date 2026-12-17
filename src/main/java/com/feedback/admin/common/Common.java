package com.feedback.admin.common;


import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.Properties;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;
import java.util.regex.Pattern;

/**
 * Shared building blocks: custom exceptions, request objects (what the Administrator types in), validation constants, the id generator and the configuration.
 * Each class is a public static nested class, so its name did not change.
 */
public final class Common {
    private Common() { }

    /** Thrown when input from the Administrator is invalid. */
    public static class ValidationException extends RuntimeException {
        private final List<String> errors;

        public ValidationException(String message) {
            super(message);
            this.errors = List.of(message);
        }

        public ValidationException(List<String> errors) {
            super(String.join("; ", errors));
            this.errors = List.copyOf(errors);
        }

        public List<String> getErrors() {
            return errors;
        }
    }

    /** Thrown when an action is not allowed in the session's current state. */
    public static class SessionStateException extends RuntimeException {
        public SessionStateException(String message) {
            super(message);
        }
    }

    /** Thrown when a module, LIC, session or question cannot be found. */
    public static class ResourceNotFoundException extends RuntimeException {
        public ResourceNotFoundException(String message) {
            super(message);
        }
    }

    /** The data the Administrator types in to create a module. */
    public static final class ModuleRequest {
        private final String code;
        private final String name;
        private final int level;

        public ModuleRequest(String code, String name, int level) {
            this.code = code;
            this.name = name;
            this.level = level;
        }

        public String getCode() { return code; }
        public String getName() { return name; }
        public int getLevel() { return level; }
    }

    /** The data the Administrator types in to create or change an LIC. */
    public static final class LICRequest {
        private final String name;
        private final String email;

        public LICRequest(String name, String email) {
            this.name = name;
            this.email = email;
        }

        public String getName() { return name; }
        public String getEmail() { return email; }
    }

    /** The data the Administrator types in to create a semester. */
    public static final class SemesterRequest {
        private final int year;
        private final int semesterNumber;

        public SemesterRequest(int year, int semesterNumber) {
            this.year = year;
            this.semesterNumber = semesterNumber;
        }

        public int getYear() { return year; }
        public int getSemesterNumber() { return semesterNumber; }
    }

    /** The data the Administrator types in to create a feedback session. */
    public static final class SessionRequest {
        private final String moduleCode;
        private final int year;
        private final int semesterNumber;
        private final String licId;
        private final LocalDate openDate;
        private final LocalDate closeDate;
        private final int enrolmentCount;
        private final int minResponseThreshold;

        public SessionRequest(String moduleCode, int year, int semesterNumber, String licId,
                              LocalDate openDate, LocalDate closeDate,
                              int enrolmentCount, int minResponseThreshold) {
            this.moduleCode = moduleCode;
            this.year = year;
            this.semesterNumber = semesterNumber;
            this.licId = licId;
            this.openDate = openDate;
            this.closeDate = closeDate;
            this.enrolmentCount = enrolmentCount;
            this.minResponseThreshold = minResponseThreshold;
        }

        public String getModuleCode() { return moduleCode; }
        public int getYear() { return year; }
        public int getSemesterNumber() { return semesterNumber; }
        public String getLicId() { return licId; }
        public LocalDate getOpenDate() { return openDate; }
        public LocalDate getCloseDate() { return closeDate; }
        public int getEnrolmentCount() { return enrolmentCount; }
        public int getMinResponseThreshold() { return minResponseThreshold; }
    }

    /** The three question kinds required by FR3. */
    public enum QuestionType { RATING, MULTIPLE_CHOICE, TEXT }

    /**
     * The data the Administrator types in on the question editor.
     * options is used by MULTIPLE_CHOICE, maxLength by TEXT (null means the default of 250).
     */
    public static final class QuestionRequest {
        private final QuestionType type;
        private final String text;
        private final boolean compulsory;
        private final String sectionType;
        private final List<String> options;
        private final Integer maxLength;

        public QuestionRequest(QuestionType type, String text, boolean compulsory,
                               String sectionType, List<String> options, Integer maxLength) {
            this.type = type;
            this.text = text;
            this.compulsory = compulsory;
            this.sectionType = sectionType;
            this.options = options;
            this.maxLength = maxLength;
        }

        public QuestionType getType() { return type; }
        public String getText() { return text; }
        public boolean isCompulsory() { return compulsory; }
        public String getSectionType() { return sectionType; }
        public List<String> getOptions() { return options; }
        public Integer getMaxLength() { return maxLength; }
    }

    /** Validation constants and small checks shared by the domain classes and the validator. */
    public static final class Rules {
        /** Module code such as EC1022. */
        public static final Pattern MODULE_CODE = Pattern.compile("^[A-Z]{2,4}[0-9]{3,4}$");
        /** Simple e-mail format check. */
        public static final Pattern EMAIL =
                Pattern.compile("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");
        public static final int MAX_NAME = 100;
        public static final int MAX_TEXT = 300;
        public static final int MIN_LEVEL = 1;
        public static final int MAX_LEVEL = 4;

        private Rules() { }

        /** @return true if the text is null or contains only spaces. */
        public static boolean blank(String s) {
            return s == null || s.isBlank();
        }
    }

    /** Makes readable ids such as SES-0001. */
    public static final class IdGenerator {
        private static final Map<String, AtomicLong> COUNTERS = new ConcurrentHashMap<>();

        private IdGenerator() { }

        /** @return the next id for the given prefix, for example "SES" gives SES-0001. */
        public static String next(String prefix) {
            long n = COUNTERS.computeIfAbsent(prefix, k -> new AtomicLong()).incrementAndGet();
            return String.format("%s-%04d", prefix, n);
        }
    }

    /**
     * Settings for the Admin Panel. They can be read from a properties file, so nothing is
     * hard-coded (non-functional requirement). Missing keys fall back to the defaults.
     */
    public static class AdminConfig {
        private final String baseUrl;
        private final int maxCodesPerBatch;
        private final int codeLength;

        public AdminConfig(String baseUrl, int maxCodesPerBatch, int codeLength) {
            this.baseUrl = baseUrl;
            this.maxCodesPerBatch = maxCodesPerBatch;
            this.codeLength = codeLength;
        }

        public static AdminConfig defaults() {
            return new AdminConfig("http://localhost:8080", 1000, 10);
        }

        /** Reads config/admin.properties (or any file). Never put passwords in it and commit it. */
        public static AdminConfig load(Path file) throws IOException {
            Properties p = new Properties();
            try (InputStream in = Files.newInputStream(file)) {
                p.load(in);
            }
            AdminConfig d = defaults();
            return new AdminConfig(
                    read(p, "admin.baseUrl", d.baseUrl),
                    Integer.parseInt(read(p, "admin.maxCodesPerBatch", String.valueOf(d.maxCodesPerBatch))),
                    Integer.parseInt(read(p, "admin.codeLength", String.valueOf(d.codeLength))));
        }

        /** Reads one setting and removes spaces around it (a trailing space would break the number). */
        private static String read(Properties p, String key, String fallback) {
            return p.getProperty(key, fallback).trim();
        }

        public String getBaseUrl() { return baseUrl; }
        public int getMaxCodesPerBatch() { return maxCodesPerBatch; }
        public int getCodeLength() { return codeLength; }
    }
}
