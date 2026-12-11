package com.feedback.report.storage;

/** Saves a finished report somewhere and tells you where it went. */
public interface ReportStorage {

    /**
     * Saves the report content under the given file name.
     *
     * @return the full path where the report was saved
     */
    String save(String fileName, byte[] content);
}