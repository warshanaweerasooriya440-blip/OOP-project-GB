package com.feedback.report.util;

import com.feedback.report.exception.ReportGenerationException;
import java.time.LocalDate;

// Builds the report file name, for example EC2493_2026S2_Perera_2026-12-15.txt
public final class ReportFileNamer {

    // builds the file name from the module, year, semester, lecturer surname and date
    public String buildName(String moduleCode, int year, int semesterNumber,
                            String licSurname, LocalDate date) {

        // remove spaces and symbols from the two texts
        String module = clean(moduleCode);
        String surname = clean(licSurname);

        // stop with an error if anything is missing or wrong
        if (module.isEmpty()) {
            throw new ReportGenerationException("Module code is required");
        }
        if (surname.isEmpty()) {
            throw new ReportGenerationException("LIC surname is required");
        }
        if (semesterNumber < 1 || semesterNumber > 2) {
            throw new ReportGenerationException("Semester number must be 1 or 2");
        }
        if (date == null) {
            throw new ReportGenerationException("Report date is required");
        }

        // join the pieces into one file name
        return module + "_" + year + "S" + semesterNumber + "_" + surname + "_" + date + ".txt";
    }

    // removes spaces and symbols, so the name is safe to use as a file name
    private static String clean(String text) {
        if (text == null) {
            return "";
        }
        String trimmed = text.trim();                       // remove spaces at both ends
        return trimmed.replaceAll("[^A-Za-z0-9]", "");      // keep only letters and digits
    }

    // test only
    public static void main(String[] args) {
        ReportFileNamer namer = new ReportFileNamer();
        String name = namer.buildName("EC2493", 2026, 2, "Perera", LocalDate.of(2026, 12, 15));
        System.out.println(name);
    }
}