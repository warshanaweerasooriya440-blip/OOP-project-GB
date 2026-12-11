package com.mycompany.g45_report_generator;

import com.feedback.report.domain.SectionResult;
import com.feedback.report.generator.TextReportGenerator;
import com.feedback.report.service.ReportService;
import com.feedback.report.storage.FileReportStorage;
import com.feedback.report.util.HighlightCalculator;
import com.feedback.report.util.ReportFileNamer;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;

/** Demo entry point for the G45 text report generator. */
public class G45_Report_Generator {
    public static void main(String[] args) {
        SectionResult lecturer = new SectionResult("Lecturer", 4.4, Map.of(
                "Explains topics clearly", 4.5,
                "Answers student questions", 3.9,
                "Comes to class on time", 4.8));
        SectionResult module = new SectionResult("Module", 3.8, Map.of(
                "Course materials are useful", 4.1,
                "Resources are available", 3.6,
                "Workload is appropriate", 3.2));

        ReportService service = new ReportService(new TextReportGenerator(),
                new FileReportStorage(Path.of("reports")),
                new ReportFileNamer(), new HighlightCalculator());

        String savedPath = service.generateReport(
                "EC2493", "Object Oriented Programming", "Perera", "Perera",
                2026, 2, 82.5, 4.1, List.of(lecturer, module),
                List.of("The lecturer explains concepts clearly.",
                        "More practical examples would be helpful."));
        System.out.println("Text report generated successfully.");
        System.out.println("Saved at: " + savedPath);
    }
}