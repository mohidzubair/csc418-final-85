
package pk.edu.comsats.csc418;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class ScoreTest {

    @Test
    void testScoreWithTwo() {
        assertEquals(19, App.calculateScore(2));
    }

    @Test
    void testScoreWithFive() {
        assertEquals(37, App.calculateScore(5));
    }

    @Test
    void testScoreWithZero() {
        assertEquals(7, App.calculateScore(0));
    }
}
