package org.example;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

/**
 * 棒球成績檢驗工具。
 */
public class BaseballScoreChecker {

    private static final Logger LOGGER = LogManager.getLogger(BaseballScoreChecker.class);
    private static final int TEAM_COUNT = 2;
    private static final int MAX_INNINGS = 12;

    private BaseballScoreChecker() {
        // 工具類不提供實例化
    }

    /**
     * 檢查並驗證比賽成績。
     *
     * @param score score[0] 表示先攻隊伍A，score[1] 表示後攻隊伍B。
     *              index 0 為總分 (會於驗證後重新計算)，index 1~N 為各局分數。
     * @return 正規化後的分數陣列 (僅保留實際進行的局數)。
     */
    public static int[][] checkScore(int[][] score) {
        LOGGER.info("開始檢查比分資料。");

        validateInput(score);

        int inningsProvided = score[0].length - 1;
        int[][] working = new int[TEAM_COUNT][score[0].length];
        int teamATotal = 0;
        int teamBTotal = 0;
        int gameEndInning = 0;

        for (int inning = 1; inning <= inningsProvided; inning++) {
            int scoreA = score[0][inning];
            int scoreB = score[1][inning];

            if (gameEndInning > 0) {
                throw new GameException("超過局數: 比賽已於第" + gameEndInning + "局結束，卻仍提供第" + inning + "局資料。");
            }

            validateInningScores(inning, scoreA, scoreB);

            working[0][inning] = scoreA;
            working[1][inning] = scoreB;

            teamATotal += scoreA;
            if (scoreB != -1) {
                teamBTotal += scoreB;
            }

            if (scoreB == -1) {
                validateSkippedBottom(inning, teamATotal, teamBTotal);
            }

            if (inning >= 7 && Math.abs(teamATotal - teamBTotal) >= 10) {
                if (scoreB != -1) {
                    throw new GameException("異常的提前結束: 第" + inning + "局已達十分差，但後攻隊伍仍有出賽紀錄。");
                }
                gameEndInning = inning;
                LOGGER.info("第{}局達成十分差提前結束。", inning);
            } else if (inning >= 9) {
                if (teamATotal != teamBTotal) {
                    gameEndInning = inning;
                    LOGGER.info("比賽於第{}局結束，比分 {}:{}。", inning, teamATotal, teamBTotal);
                } else if (inning == MAX_INNINGS) {
                    gameEndInning = inning;
                    LOGGER.info("比賽於第12局結束，結果為平手。");
                }
            }
        }

        if (gameEndInning == 0) {
            if (inningsProvided < 9) {
                throw new GameException("異常的未結束: 比賽不足九局。");
            }
            if (inningsProvided == 9 && teamATotal == teamBTotal) {
                throw new GameException("異常的未結束: 九局結束時平手，應進入延長賽。");
            }
            if (inningsProvided > 9 && inningsProvided < MAX_INNINGS && teamATotal == teamBTotal) {
                throw new GameException("異常的未結束: 第" + inningsProvided + "局結束仍平手，應繼續延長賽。");
            }
            throw new GameException("異常的未結束: 未能判定比賽結果。");
        }

        int[][] normalized = new int[TEAM_COUNT][gameEndInning + 1];
        normalized[0][0] = teamATotal;
        normalized[1][0] = teamBTotal;
        for (int inning = 1; inning <= gameEndInning; inning++) {
            normalized[0][inning] = working[0][inning];
            normalized[1][inning] = working[1][inning];
        }

        logOutcome(normalized);
        return normalized;
    }

    /**
     * 將分數表輸出到控制台。
     *
     * @param score 包含分數的二維陣列 (包含 index 0 的總分)。
     */
    public static void displayScores(int[][] score) {
        int displayLength = score[0].length;

        System.out.println("\n---------------------------------------------------");
        System.out.print("|   隊伍   | 總分 |");
        for (int i = 1; i < displayLength; i++) {
            System.out.printf("%2d |", i);
        }
        System.out.println(" 狀態 |");
        System.out.println("---------------------------------------------------");

        String[] teamNames = {"A (先攻)", "B (後攻)"};

        for (int team = 0; team < TEAM_COUNT; team++) {
            System.out.printf("| %s |%4d |", teamNames[team], score[team][0]);
            for (int i = 1; i < displayLength; i++) {
                int s = score[team][i];
                if (s == -1) {
                    System.out.print(" X |");
                } else {
                    System.out.printf("%2d |", s);
                }
            }

            String status = "";
            if (score[0][0] > score[1][0] && team == 0) {
                status = "獲勝";
            } else if (score[1][0] > score[0][0] && team == 1) {
                status = "獲勝";
            } else if (score[0][0] == score[1][0]) {
                status = "平手";
            }

            System.out.printf(" %s |", status);
            System.out.println();
        }
        System.out.println("---------------------------------------------------");
    }

    public static void main(String[] args) {
        LOGGER.info("棒球成績檢驗範例開始。");

        int[][][] testCases = {
                {
                        {0, 2, 1, 0, 3, 2, 1, 3, 3, 0},
                        {0, 1, 0, 2, 1, 0, 3, 1, 2, 0}
                },
                {
                        {0, 0, 1, 0, 0, 1, 0, 0},
                        {0, 2, 5, 0, 1, 0, 4, -1}
                },
                {
                        {0, 0, 1, 0, 1, 0, 0, 0, 2, 0, 0, 0, 0},
                        {0, 1, 0, 0, 1, 0, 1, 0, 1, 0, 0, 0, 1}
                },
                {
                        {0, 1, 0, 1, 0, 0, 0, 1, 0, 0},
                        {0, 0, 1, 0, 1, 0, 1, 0, 0, 0}
                },
                {
                        {0, 100, 1, 0, 0, 0, 0, 0, 0, 0},
                        {0, 0, 1, 0, 1, 0, 1, 0, 0, 0}
                },
                {
                        {0, 0, 1, 0, 1, 0, 1, 0, 1},
                        {0, 1, 0, 1, 0, 1, 0, 1, -1}
                },
                {
                        {0, 1, 0, 1, 0, 0, 0, 1, 0, 1, 0, 0},
                        {0, 0, 1, 0, 1, 0, 1, 0, 1, 1, 0, 0}
                },
                {
                        {0, 1, 0, 1, 0, 0, 0, 1, 0, 1, 0, 1, 0},
                        {0, 0, 1, 0, 1, 0, 1, 0, 1, 1, 0, 1, 0}
                }
        };

        String[] descriptions = {
                "案例1: 正常 9 局 A 獲勝 (15-10)",
                "案例2: 7 局提前結束 B 獲勝 (12-2, B 下半場 X)",
                "案例3: 12 局延長賽 B 獲勝 (5-4)",
                "案例4: 9 局平手，應進入延長賽 (預期異常)",
                "案例5: 異常分數 (100 分)",
                "案例6: 異常的提前結束",
                "案例7: 異常的未結束 - 九局已分勝負",
                "案例8: 異常的未結束 - 11 局已分勝負"
        };

        for (int i = 0; i < testCases.length; i++) {
            LOGGER.info("===== 開始 {} =====", descriptions[i]);
            try {
                int[][] finalScore = checkScore(testCases[i]);
                displayScores(finalScore);
            } catch (GameException ex) {
                LOGGER.error("案例失敗: {}", ex.getMessage());
            }
        }

        LOGGER.info("範例執行結束。");
    }

    private static void validateInput(int[][] score) {
        if (score == null) {
            throw new GameException("分數陣列不能為空。");
        }
        if (score.length != TEAM_COUNT) {
            throw new GameException("必須提供兩隊 (A 與 B) 的分數資料。");
        }
        if (score[0] == null || score[1] == null) {
            throw new GameException("分數陣列不可為空值。");
        }
        if (score[0].length != score[1].length) {
            throw new GameException("兩隊分數資料長度不一致。");
        }
        if (score[0].length < 2) {
            throw new GameException("缺少局數資料。");
        }
        if (score[0].length - 1 > MAX_INNINGS) {
            throw new GameException("局數超過上限 12 局。");
        }
    }

    private static void validateInningScores(int inning, int scoreA, int scoreB) {
        if (scoreA < 0 || scoreA > 99) {
            throw new GameException("異常分數超出範圍: 第" + inning + "局先攻隊伍得分必須介於 0 到 99。");
        }
        if (scoreB < -1 || scoreB > 99) {
            throw new GameException("異常分數超出範圍: 第" + inning + "局後攻隊伍得分必須介於 -1 到 99。");
        }
        if (scoreA == -1) {
            throw new GameException("異常末局分數: 先攻隊伍不得使用 -1。");
        }
    }

    private static void validateSkippedBottom(int inning, int teamATotal, int teamBTotal) {
        boolean mercyRule = inning >= 7 && Math.abs(teamATotal - teamBTotal) >= 10;
        boolean walkOff = inning >= 9 && teamBTotal > teamATotal;

        if (!(mercyRule || walkOff)) {
            throw new GameException("異常的提前結束: 第" + inning + "局標記 X 不符合規則。");
        }
    }

    private static void logOutcome(int[][] score) {
        String outcome;
        if (score[0][0] > score[1][0]) {
            outcome = "隊伍A獲勝 (" + score[0][0] + "-" + score[1][0] + ")";
        } else if (score[1][0] > score[0][0]) {
            outcome = "隊伍B獲勝 (" + score[1][0] + "-" + score[0][0] + ")";
        } else {
            outcome = "平手 (" + score[0][0] + "-" + score[1][0] + ")";
        }
        LOGGER.info("比分表處理完成。最終結果: {}", outcome);
    }
}

