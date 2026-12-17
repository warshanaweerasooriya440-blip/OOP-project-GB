package com.feedback.analysis;

import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class AnalysisEngineTest {

    private AnalysisEngine engine;
    private RatingAnalysis ratingAnalysis;
    private CategoryAnalysis categoryAnalysis;

    @BeforeEach
    void setUp() {
        engine = new AnalysisEngine();
        ratingAnalysis = new RatingAnalysis();
        categoryAnalysis = new CategoryAnalysis();
    }

    @Test
    void testRatingAnalyzeWithSampleGenerator() throws noResponseException {
        List<Integer> ratings = sampleGenerator.Q1Ratings();
        RatingQuestionResult res = ratingAnalysis.analyze("Q1", ratings);

        assertEquals("Q1", res.getQuestionID());
        assertEquals(40, res.getResponseCount());
        assertEquals(4.2, res.getMean(), 0.01);
        assertEquals(5.0, res.getMedian(), 0.01);
        assertEquals(5, res.getMode());
        assertTrue(res.getstandardDeviation() > 0);
        assertEquals(62.5, res.getDistribution().get(5), 0.01);
    }

    @Test
    void testRatingNullAndEmptyExceptions() {
        assertThrows(noResponseException.class, () -> ratingAnalysis.mean(null));
        assertThrows(noResponseException.class, () -> ratingAnalysis.median(null));
        assertThrows(noResponseException.class, () -> ratingAnalysis.median(List.of()));
        assertThrows(noResponseException.class, () -> ratingAnalysis.stDev(null));
        assertThrows(noResponseException.class, () -> ratingAnalysis.stDev(List.of()));
        assertThrows(noResponseException.class, () -> ratingAnalysis.analyze("Q1", null));
        assertThrows(noResponseException.class, () -> ratingAnalysis.analyze("Q1", List.of()));
        assertThrows(noResponseException.class, () -> ratingAnalysis.mode(List.of()));
    }

    @Test
    void testCategoryAnalysisMcqAndYesNo() throws noResponseException {
        CategoryQuestionResult res = categoryAnalysis.analyze(
                "Grade", List.of("A", "A", "B", "C"));

        assertEquals("Grade", res.getQuestionID());
        assertEquals(4, res.getResponseCount());
        assertEquals("A", res.getModeOption());
        assertEquals(50.0, res.getPercentages().get("A"), 0.01);
        assertEquals(25.0, res.getPercentages().get("B"), 0.01);

        assertThrows(noResponseException.class, () -> categoryAnalysis.analyze("Grade", List.of()));
        assertThrows(noResponseException.class, () -> categoryAnalysis.analyze("Grade", null));
    }

    @Test
    void testPickStrategyAndUnknownType() {
        assertTrue(engine.pickStrategy("RATING") instanceof RatingAnalysis);
        assertTrue(engine.pickStrategy("MCQ") instanceof CategoryAnalysis);
        assertTrue(engine.pickStrategy("YES/NO") instanceof CategoryAnalysis);
        assertThrows(IllegalArgumentException.class, () -> engine.pickStrategy("UNKNOWN"));
    }

    @Test
    void testAnalyzeSessionAndResponseRate() throws noResponseException {
        assertEquals(75.0, engine.calculateResponseRate(30, 40), 0.01);
        assertEquals(0.0, engine.calculateResponseRate(30, 0), 0.01);

        QuestionResult q1 = engine.analyzeQuestion("Q1", "RATING", List.of(5, 4, 3));
        QuestionResult q2 = engine.analyzeQuestion("Q2", "YES/NO", List.of("YES", "YES", "NO"));
        List<QuestionResult> qList = List.of(q1, q2);

        double secAvg = engine.calculateSectionAverage(qList);
        assertEquals(4.0, secAvg, 0.01);
        assertEquals(0.0, engine.calculateSectionAverage(List.of(q2)), 0.01);
        assertEquals(0.0, engine.calculateOverallScore(List.of()), 0.01);

        SectionResults section = new SectionResults("Lecturer", secAvg, qList);
        assertEquals("Lecturer", section.getSectionName());
        assertEquals(4.0, section.getSectionAverageScore(), 0.01);
        assertEquals(2, section.getQuestionResults().size());

        SessionResults session = engine.analyzeSession("S001", 40, 30, List.of(section));
        assertEquals("S001", session.getSessionId());
        assertEquals(75.0, session.getResponseRate(), 0.01);
        assertEquals(4.0, session.getOverallScore(), 0.01);
        assertEquals(1, session.getSections().size());

        assertThrows(noResponseException.class, () -> engine.analyzeSession("S001", 40, 0, List.of(section)));
        assertThrows(noResponseException.class, () -> engine.analyzeSession("S001", 40, 10, List.of()));
    }
}
