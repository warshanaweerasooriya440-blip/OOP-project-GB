package com.mycompany.feedbacksystemg19simple;

import java.util.List;

// Interface for analyzing a list of student comments
public interface CommentAnalyzer {
    CommentAnalysisResult analyze(List<String> rawComments);
}
