package org.example;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import org.junit.jupiter.api.Test;

class BaseballScoreCheckerTest {

    @Test
    void testCase1NormalNineInnings() {
        int[][] score = {
                {0, 2, 1, 0, 3, 2, 1, 3, 3, 0},
                {0, 1, 0, 2, 1, 0, 3, 1, 2, 0}
        };

        int[][] result = BaseballScoreChecker.checkScore(score);

        assertEquals(10, result[0].length);
        assertEquals(15, result[0][0]);
        assertEquals(10, result[1][0]);
        assertEquals(0, result[1][9]);
    }

    @Test
    void testCase2MercyRule() {
        int[][] score = {
                {0, 0, 1, 0, 0, 1, 0, 0},
                {0, 2, 5, 0, 1, 0, 4, -1}
        };

        int[][] result = BaseballScoreChecker.checkScore(score);

        assertEquals(8, result[0].length);
        assertEquals(2, result[0][0]);
        assertEquals(12, result[1][0]);
        assertEquals(-1, result[1][7]);
    }

    @Test
    void testCase3ExtraInnings() {
        int[][] score = {
                {0, 0, 1, 0, 1, 0, 0, 0, 2, 0, 0, 0, 0},
                {0, 1, 0, 0, 1, 0, 1, 0, 1, 0, 0, 0, 1}
        };

        int[][] result = BaseballScoreChecker.checkScore(score);

        assertEquals(13, result[0].length);
        assertEquals(4, result[0][0]);
        assertEquals(5, result[1][0]);
        assertEquals(1, result[1][12]);
    }

    @Test
    void testCase4TieAfterNineShouldThrow() {
        int[][] score = {
                {0, 1, 0, 1, 0, 0, 0, 1, 0, 0},
                {0, 0, 1, 0, 1, 0, 1, 0, 0, 0}
        };

        GameException ex = assertThrows(GameException.class, () -> BaseballScoreChecker.checkScore(score));
        assertEquals("異常的未結束: 九局結束時平手，應進入延長賽。", ex.getMessage());
    }

    @Test
    void testCase5OutOfRangeScore() {
        int[][] score = {
                {0, 100, 1, 0, 0, 0, 0, 0, 0, 0},
                {0, 0, 1, 0, 1, 0, 1, 0, 0, 0}
        };

        GameException ex = assertThrows(GameException.class, () -> BaseballScoreChecker.checkScore(score));
        assertEquals("異常分數超出範圍: 第1局先攻隊伍得分必須介於 0 到 99。", ex.getMessage());
    }

    @Test
    void testCase6InvalidEarlyTermination() {
        int[][] score = {
                {0, 0, 1, 0, 1, 0, 1, 0, 1},
                {0, 1, 0, 1, 0, 1, 0, 1, -1}
        };

        GameException ex = assertThrows(GameException.class, () -> BaseballScoreChecker.checkScore(score));
        assertEquals("異常的提前結束: 第8局標記 X 不符合規則。", ex.getMessage());
    }

    @Test
    void testCase7ShouldNotHaveExtraInnings() {
        int[][] score = {
                {0, 1, 0, 1, 0, 0, 0, 1, 0, 1, 0, 0},
                {0, 0, 1, 0, 1, 0, 1, 0, 1, 1, 0, 0}
        };

        GameException ex = assertThrows(GameException.class, () -> BaseballScoreChecker.checkScore(score));
        assertEquals("超過局數: 比賽已於第9局結束，卻仍提供第10局資料。", ex.getMessage());
    }

    @Test
    void testCase8ShouldNotHaveExtraInnings() {
        int[][] score = {
                {0, 1, 0, 1, 0, 0, 0, 1, 0, 1, 0, 1, 0},
                {0, 0, 1, 0, 1, 0, 1, 0, 1, 1, 0, 1, 0}
        };

        GameException ex = assertThrows(GameException.class, () -> BaseballScoreChecker.checkScore(score));
        assertEquals("超過局數: 比賽已於第9局結束，卻仍提供第10局資料。", ex.getMessage());
    }
}

