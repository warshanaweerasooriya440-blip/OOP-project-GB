package com.feedback.analysis;

/*JUPITER TESTING
verifies the statistics calculating methods in RatingAnalysis class using samples
and edge case checks

@Test - marks a method as a unit test. Checks whether if its assertions pass.
If the assertion fails, its marked as failed. 
In this case, assertEquals is used which compares two values to see if they match.
assertEquals(The expected return value from the method, The actual value the code produces with sample data)

@BeforeEach - Runs automatically before every test case. This creates a new object
for every test state so one test cannot accidentally affect another one.
*/

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test; 
import static org.junit.jupiter.api.Assertions.*;
import java.util.List;

public class RatingAnalysisTest {
    private RatingAnalysis analyzer;
    
    @BeforeEach
    void setUp(){
        analyzer = new RatingAnalysis();
    }
    //Check Mean of five ratings. Expected result is 4.0
    @Test
    void testMean() throws noResponseException {
        assertEquals(4.0, analyzer.mean(List.of(5,4,3,4,4)));
    }
    //Middle value of a list with odd number of values. Expected result = 3.0
    @Test
    void testMedianOddCase() throws noResponseException {
        assertEquals(3.0, analyzer.median(List.of(1,3,5)));
}
    //Middle value of a list with even number of values. Expected result = 3.5
    @Test
    void testMedianEvenCase() throws noResponseException {
        assertEquals(3.5, analyzer.median(List.of(1,3,4,6)));
    }
    //Testing standard deviation. Expected result = 0.0 (No spread when all values are identical)
    @Test
    void testStDev() throws noResponseException {
        assertEquals(0.0, analyzer.stDev(List.of(5,5,5,5)));
    }
    //Verifies if mean rejects an empty list instead of dividing by zero or returning a misleading value
    @Test
    void testEmptyException(){
         assertThrows(noResponseException.class, () -> analyzer.mean(List.of()));
    }
}
