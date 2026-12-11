package com.feedback.report.generator;

import com.feedback.report.domain.ReportData;

/** Builds the report content from the data. Wojethma writes the real versions. */
public interface ReportGenerator {

    /** @return the content of the finished report, ready to be saved */
    byte[] generate(ReportData data);
}