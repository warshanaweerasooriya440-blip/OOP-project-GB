package com.feedback.report.service;

import com.feedback.report.domain.ReportData;
import com.feedback.report.domain.SectionResult;
import com.feedback.report.exception.ReportGenerationException;
import com.feedback.report.generator.ReportGenerator;
import com.feedback.report.generator.TextReportGenerator;
import com.feedback.report.storage.FileReportStorage;
import com.feedback.report.storage.ReportStorage;
import com.feedback.report.util.HighlightCalculator;
import com.feedback.report.util.ReportFileNamer;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

/** Runs the whole report process in order: highlights, data, file name, content, saving. */
public final class ReportService {

    private static final int TOP_N = 3;

    private final ReportGenerator generator;
    private final ReportStorage storage;
    private final ReportFileNamer namer;
    private final HighlightCalculator highlights;

    /** Receives its four helpers, so any generator or storage can be plugged in. */
    public ReportService(ReportGenerator generator, ReportStorage storage,
                         ReportFileNamer namer, HighlightCalculator highlights) {
        if (generator == null || storage == null || namer == null || highlights == null) {
            throw new ReportGenerationException("ReportService needs all its parts");
        }
        this.generator = generator;
        this.storage = storage;
        this.namer = namer;
        this.highlights = highlights;
    }

    /**
     * Creates and saves one report.
     *
     * @return the path where the report was saved
     */
    public String generateReport(String moduleCode, String moduleName, String lecturerName,
                                 String licSurname, int year, int semesterNumber,
                                 double responseRate, double overallScore,
                                 List<SectionResult> sections, List<String> comments) {
        if (sections == null || sections.isEmpty()) {
            throw new ReportGenerationException("At least one section is required");
        }
        // 1. Find the best and worst questions.
        List<String> strengths = highlights.topStrengths(sections, TOP_N);
        List<String> improvements = highlights.topImprovements(sections, TOP_N);

        // 2. Put everything into one bundle (not approved yet, so no approval details).
        ReportData data = new ReportData(moduleCode, moduleName, lecturerName,
                year + " Semester " + semesterNumber, responseRate, overallScore,
                sections, strengths, improvements, comments, null, null);

        // 3. Work out the file name, create the content, and save it.
        String fileName = namer.buildName(moduleCode, year, semesterNumber,
                licSurname, LocalDate.now());
        byte[] content = generator.generate(data);
        return storage.save(fileName, content);
    }

    public static void main(String[] args) {
        SectionResult lecturer = new SectionResult("Lecturer", 4.4, Map.of(
                "Explanations given by the lecturer", 4.5,
                "Responds to students' questions", 3.9,
                "Comes to class on time", 4.8));
        SectionResult module = new SectionResult("Module", 3.4, Map.of(
                "Course materials are well prepared", 4.1,
                "Resources available when needed", 2.8,
                "Workload of the subject", 3.2));

        ReportService service = new ReportService(new TextReportGenerator(),
                new FileReportStorage(Path.of("reports")),
                new ReportFileNamer(), new HighlightCalculator());

        String saved = service.generateReport("EC2493", "Object Oriented Programming",
                "Perera", "Perera", 2026, 2, 82.5, 3.9,
                List.of(lecturer, module), List.of("Great module"));
        System.out.println("Saved to: " + saved);
    }
}