package com.mycompany.feedbacksystemg19simple;

import java.util.ArrayList;
import java.util.List;

// Standalone demo for testing WordListCommentAnalyzer
public class CommentAnalysisDemo {
    public static void main(String[] args) {
        List<String> sampleComments = new ArrayList<>();
        sampleComments.add("Lectures are clear and very helpful, though labs felt a bit fast.");
        sampleComments.add("Very confusing tutorial instructions and too rushed.");
        sampleComments.add("Good pace overall.");
        sampleComments.add("Slides are available on time.");
        sampleComments.add("student are very bad.");

        WordListCommentAnalyzer analyzer = new WordListCommentAnalyzer();
        CommentAnalysisResult result = analyzer.analyze(sampleComments);

        System.out.println("Total comments: " + result.getTotalComments());
        System.out.println("Sentiment counts: " + result.getSentimentCounts());
        System.out.println("Keyword frequency: " + result.getKeywordFrequency());
        System.out.println("Anonymous tagged comments:");

        List<CommentAnalysisResult.TaggedComment> taggedList = result.getAnonymousComments();
        for (int i = 0; i < taggedList.size(); i++) {
            CommentAnalysisResult.TaggedComment c = taggedList.get(i);
            System.out.println(" - [" + c.getSentiment() + "] " + c.getCommentText());
        }
    }
}
