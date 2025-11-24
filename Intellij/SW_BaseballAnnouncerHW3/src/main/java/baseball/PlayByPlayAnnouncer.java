package baseball;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

/**
 * 棒球速記播報系統 V2
 * 支援雙殺、三殺、上下半場、九局完整比賽
 */
public class PlayByPlayAnnouncer {
    private static final Logger logger = LogManager.getLogger(PlayByPlayAnnouncer.class);

    // --- 球員名單設定 ---
    private static final String[] DODGERS_BATTERS_LIST = {
            "Shohei Ohtani", "Mookie Betts", "Freddie Freeman",
            "Will Smith", "Max Muncy", "Teo. Hernández",
            "Tommy Edman", "Andy Pages", "Miguel Rojas"
    };

    private static final String[] BLUE_JAYS_BATTERS_LIST = {
            "George Springer", "Bo Bichette", "Vladimir Guerrero Jr.",
            "Daulton Varsho", "Alejandro Kirk", "Isiah Kiner-Falefa",
            "Davis Schneider", "Ernie Clement", "Kevin Kiermaier"
    };

    // --- 遊戲狀態 ---
    private static class GameState {
        boolean[] bases = new boolean[3]; // 0:一壘, 1:二壘, 2:三壘
        int runs = 0;
        int hits = 0;
        int outs = 0;
        int batterIndex = 0;
    }

    /**
     * 從速記字串提取得分數字
     */
    public static int extractRuns(String event) {
        Pattern pattern = Pattern.compile("(\\d+)R");
        Matcher matcher = pattern.matcher(event);
        return matcher.find() ? Integer.parseInt(matcher.group(1)) : 0;
    }

    /**
     * 獲取壘上狀態描述
     */
    private static String getBaseStateDesc(boolean[] bases) {
        List<String> runners = new ArrayList<>();
        if (bases[2]) runners.add("三壘");
        if (bases[1]) runners.add("二壘");
        if (bases[0]) runners.add("一壘");

        return runners.isEmpty() ? "無人在壘" : String.join("、", runners) + "有人";
    }

    /**
     * 計算殘壘數
     */
    private static int calculateLOB(boolean[] bases) {
        int count = 0;
        for (boolean base : bases) {
            if (base) count++;
        }
        return count;
    }

    /**
     * 計算壘上跑者數量
     */
    private static int countRunnersOnBase(boolean[] bases) {
        return calculateLOB(bases);
    }

    /**
     * 驗證得分數字是否合理
     * @param bases 當前壘包狀態
     * @param reportedRuns 報告的得分數
     * @param event 事件字串
     * @param isHomeRun 是否為全壘打
     * @param allowSpecialMarking 是否允許特殊得分標記（允許超過正常限制，但最多 3 分且需合理）
     */
    private static void validateRunCount(boolean[] bases, int reportedRuns, String event, boolean isHomeRun, boolean allowSpecialMarking) 
            throws InvalidRunCountException {
        int runnersOnBase = countRunnersOnBase(bases);
        int maxPossibleRuns = isHomeRun ? (runnersOnBase + 1) : runnersOnBase;
        
        // 特殊得分標記時，允許最多 3 分（滿壘情況），但必須合理
        if (allowSpecialMarking) {
            // 允許最多 3 分，但必須至少有 reportedRuns - 1 人在壘（因為打者本身也算）
            // 例如：2 分需要至少 1 人在壘，3 分需要至少 2 人在壘
            int minRunnersNeeded = Math.max(0, reportedRuns - 1);
            if (runnersOnBase < minRunnersNeeded) {
                String message = String.format(
                    "得分數字不合理: 壘上只有 %d 人，卻標記得 %d 分 (至少需要 %d 人在壘)",
                    runnersOnBase, reportedRuns, minRunnersNeeded
                );
                logger.error("{} - Event: {}", message, event);
                throw new InvalidRunCountException(message, event, reportedRuns, runnersOnBase + 1);
            }
            // 特殊得分標記最多允許 3 分
            maxPossibleRuns = Math.min(3, runnersOnBase + 1);
        }

        if (reportedRuns > maxPossibleRuns) {
            String message = String.format(
                "得分數字不合理: 壘上只有 %d 人，卻標記得 %d 分 (最多 %d 分)",
                runnersOnBase, reportedRuns, maxPossibleRuns
            );
            logger.error("{} - Event: {}", message, event);
            throw new InvalidRunCountException(message, event, reportedRuns, maxPossibleRuns);
        }
    }

    /**
     * 更新壘包狀態 - 支援特殊得分標記
     * @param bases 當前壘包狀態
     * @param hitType 安打類型 (1=1B, 2=2B, 3=3B, 4=HR, 0=BB)
     * @param isBB 是否為保送
     * @param specialRuns 特殊得分標記（如果 > 0 則使用此值）
     */
    private static void updateBases(boolean[] bases, int hitType, boolean isBB, int specialRuns) {
        boolean[] newBases = new boolean[3];

        if (isBB) {
            // 保送 - 推進規則：滿壘時三壘跑者得分
            if (bases[0]) {
                if (bases[1]) {
                    if (bases[2]) {
                        // 滿壘保送，三壘跑者得分（已在 processEvent 中處理）
                    }
                    newBases[2] = true;
                }
                newBases[1] = true;
            }
            newBases[0] = true;
        } else if (hitType == 1) {
            // 一壘安打
            if (specialRuns > 0) {
                // 特殊得分標記：從三壘開始讓跑者得分，直到得分數用完
                int runsToScore = specialRuns;
                // 三壘跑者得分
                if (bases[2] && runsToScore > 0) {
                    runsToScore--;
                }
                // 二壘跑者得分
                if (bases[1] && runsToScore > 0) {
                    runsToScore--;
                }
                // 一壘跑者得分（如果還有得分數）
                if (bases[0] && runsToScore > 0) {
                    runsToScore--;
                } else if (bases[0]) {
                    // 一壘跑者沒得分，前進到二壘
                    newBases[1] = true;
                }
                newBases[0] = true; // 打者上一壘
            } else {
                // 一般規則：所有跑者前進一壘，三壘跑者得分
                if (bases[1]) {
                    newBases[2] = true;
                }
                if (bases[0]) {
                    newBases[1] = true;
                }
                newBases[0] = true;
            }
        } else if (hitType == 2) {
            // 二壘安打：所有跑者前進兩壘
            if (bases[0]) {
                newBases[2] = true;
            }
            newBases[1] = true;
        } else if (hitType == 3) {
            // 三壘安打：所有跑者前進三壘
            // 注意：根據測試案例，三壘安打時，跑者前進三壘但不一定得分
            // 這裡只更新壘包狀態，得分在 processEvent 中根據實際情況計算
            if (bases[1]) {
                newBases[2] = true; // 二壘跑者到三壘
            }
            if (bases[0]) {
                newBases[2] = true; // 一壘跑者到三壘（如果三壘沒人）
            }
            newBases[2] = true; // 打者到三壘
        } else if (hitType == 4) {
            // 全壘打，清空壘包
            Arrays.fill(newBases, false);
        }

        System.arraycopy(newBases, 0, bases, 0, 3);
    }

    /**
     * 解析出局數字 (支援雙殺、三殺)
     */
    private static int parseOutCount(String event) {
        // 6-4-3-2 (三殺)
        if (event.matches("^[0-9]+-[0-9]+-[0-9]+-[0-9]+.*")) {
            return 3; // 三殺
        } else if (event.matches("^[0-9]+-[0-9]+-[0-9]+.*")) {
            return 2; // 雙殺
        } else if (event.matches("^[0-9]+-[0-9]+.*")) {
            return 1; // 一般出局
        }
        return 1; // 預設
    }

    /**
     * 取得單局統計摘要 (可測試版本)
     */
    public static InningSummary getInningSummary(String[] events, String[] battersList, int startBatterIndex) 
            throws InvalidScoringException, InningEndedException, InvalidRunCountException {
        GameState state = new GameState();
        state.batterIndex = startBatterIndex;

        for (String event : events) {
            // 在處理事件前檢查是否已達 3 Out
            if (state.outs >= 3) {
                String errorMessage = String.format("局數已達 3 Out，但仍有事件 '%s' 發生", event);
                logger.error(errorMessage);
                throw new InningEndedException(errorMessage, event);
            }

            String currentBatter = battersList[state.batterIndex % battersList.length];
            int eventRuns = extractRuns(event);

            // 處理事件
            try {
                processEvent(state, event, eventRuns, currentBatter);
            } catch (InvalidScoringException | InvalidRunCountException e) {
                logger.error("處理事件時發生錯誤: {}", e.getMessage());
                throw e;
            }

            // 處理完事件後，如果已達 3 Out，結束本局
            // 但不要 break，讓循環繼續檢查下一個事件是否在 3 Out 後
            // 這樣可以在下一個循環迭代時拋出 InningEndedException
        }

        return new InningSummary(
            state.runs,
            state.hits,
            state.outs,
            calculateLOB(state.bases),
            getBaseStateDesc(state.bases),
            state.bases
        );
    }

    /**
     * 處理單一事件
     */
    private static void processEvent(GameState state, String event, int eventRuns, String currentBatter) 
            throws InvalidScoringException, InvalidRunCountException {
        
        boolean[] basesCopy = state.bases.clone();

        if (event.startsWith("BB")) {
            // 保送
            if (eventRuns > 0) {
                // 保送時最多只能得1分（滿壘保送）
                int maxRuns = basesCopy[2] ? 1 : 0;
                if (eventRuns > maxRuns) {
                    validateRunCount(basesCopy, eventRuns, event, false, false);
                }
            }
            int actualRuns = (eventRuns > 0) ? eventRuns : (basesCopy[2] ? 1 : 0);
            state.runs += actualRuns;
            updateBases(state.bases, 0, true, eventRuns);
            state.batterIndex++;
        } else if (event.startsWith("1B")) {
            // 一壘安打
            boolean isHomeRun = false;
            boolean hasSpecialMarking = eventRuns > 0;
            if (hasSpecialMarking) {
                // 特殊得分標記：允許超過正常限制
                validateRunCount(basesCopy, eventRuns, event, isHomeRun, true);
            }
            int actualRuns = (eventRuns > 0) ? eventRuns : (basesCopy[2] ? 1 : 0);
            state.hits++;
            state.runs += actualRuns;
            updateBases(state.bases, 1, false, eventRuns);
            state.batterIndex++;
        } else if (event.startsWith("2B")) {
            // 二壘安打
            boolean hasSpecialMarking = eventRuns > 0;
            if (hasSpecialMarking) {
                validateRunCount(basesCopy, eventRuns, event, false, true);
            }
            int actualRuns = (eventRuns > 0) ? eventRuns : 
                            (basesCopy[2] ? 1 : 0) + (basesCopy[1] ? 1 : 0);
            state.hits++;
            state.runs += actualRuns;
            updateBases(state.bases, 2, false, eventRuns);
            state.batterIndex++;
        } else if (event.startsWith("3B")) {
            // 三壘安打
            boolean hasSpecialMarking = eventRuns > 0;
            if (hasSpecialMarking) {
                validateRunCount(basesCopy, eventRuns, event, false, true);
            }
            // 三壘安打時，只有三壘跑者得分，其他跑者前進三壘
            int actualRuns = (eventRuns > 0) ? eventRuns : (basesCopy[2] ? 1 : 0);
            state.hits++;
            state.runs += actualRuns;
            updateBases(state.bases, 3, false, eventRuns);
            state.batterIndex++;
        } else if (event.startsWith("HR")) {
            // 全壘打
            int runnersOnBase = countRunnersOnBase(basesCopy);
            int expectedRuns = runnersOnBase + 1;
            if (eventRuns > 0 && eventRuns != expectedRuns) {
                validateRunCount(basesCopy, eventRuns, event, true, false);
            }
            state.hits++;
            state.runs += (eventRuns > 0 ? eventRuns : expectedRuns);
            updateBases(state.bases, 4, false, eventRuns);
            state.batterIndex++;
        } else if (event.equals("K")) {
            // 三振
            state.outs++;
            state.batterIndex++;
        } else if (event.matches("^F[0-9].*")) {
            // 高飛接殺
            state.outs++;
            state.batterIndex++;
        } else if (event.matches("^[0-9]+-[0-9]+.*")) {
            // 滾地球出局 (含雙殺、三殺)
            int outsToAdd = parseOutCount(event);
            state.outs += outsToAdd;
            state.batterIndex++;
        } else {
            String errorMessage = String.format("無法解析的速記代碼: '%s'", event);
            logger.error("{} - Batter: {}", errorMessage, currentBatter);
            throw new InvalidScoringException(errorMessage, event, currentBatter);
        }
    }

    /**
     * 顯示單局摘要
     */
    public static void show(InningSummary summary) {
        System.out.println("\n==========================================");
        System.out.println("               本局總結報告               ");
        System.out.println("==========================================");
        System.out.printf("最終得分 (R)：%d\n", summary.getRuns());
        System.out.printf("總安打數 (H)：%d\n", summary.getHits());
        System.out.printf("最終出局數 (O)：%d\n", summary.getOuts());
        System.out.printf("殘壘數 (LOB)：%d (%s)\n", summary.getLeftOnBase(), summary.getBaseState());
        System.out.println("==========================================");
    }

    /**
     * 播報單局 (保留舊版相容性)
     */
    public static void announceInning(String[] events, String teamName, String[] battersList, int startBatterIndex) {
        try {
            System.out.println("\n==========================================");
            System.out.printf("        %s 進攻          \n", teamName);
            System.out.println("==========================================");

            InningSummary summary = getInningSummary(events, battersList, startBatterIndex);
            show(summary);
        } catch (InvalidScoringException e) {
            System.err.printf("速記錯誤: %s (事件: %s, 打者: %s)\n", 
                            e.getMessage(), e.getEvent(), e.getBatter());
            logger.error("速記錯誤: {} (事件: {}, 打者: {})", e.getMessage(), e.getEvent(), e.getBatter());
        } catch (InningEndedException e) {
            System.err.printf("局數已結束錯誤: %s (事件: %s)\n", 
                            e.getMessage(), e.getEvent());
            logger.error("局數已結束錯誤: {} (事件: {})", e.getMessage(), e.getEvent());
        } catch (InvalidRunCountException e) {
            System.err.printf("得分數字錯誤: %s (事件: %s, 報告: %d, 最大可能: %d)\n",
                            e.getMessage(), e.getEvent(), e.getReportedRuns(), e.getMaxPossibleRuns());
            logger.error("得分數字錯誤: {} (事件: {}, 報告: {}, 最大可能: {})", 
                        e.getMessage(), e.getEvent(), e.getReportedRuns(), e.getMaxPossibleRuns());
        }
    }

    /**
     * 播報完整九局比賽
     */
    public static void announceFullGame(String[][] awayEvents, String[][] homeEvents) {
        int awayScore = 0;
        int homeScore = 0;
        int awayBatterIndex = 0;
        int homeBatterIndex = 0;

        System.out.println("\n╔════════════════════════════════════════╗");
        System.out.println("║     道奇 vs 藍鳥 - 九局比賽實況播報     ║");
        System.out.println("╚════════════════════════════════════════╝");

        for (int inning = 0; inning < 9; inning++) {
            System.out.printf("\n\n【第 %d 局】\n", inning + 1);

            // 上半局 - 客隊進攻
            if (inning < awayEvents.length && awayEvents[inning] != null) {
                System.out.println("\n--- 上半局：道奇進攻 ---");
                try {
                    InningSummary awaySummary = getInningSummary(
                        awayEvents[inning], 
                        DODGERS_BATTERS_LIST, 
                        awayBatterIndex
                    );
                    awayScore += awaySummary.getRuns();
                    awayBatterIndex = (awayBatterIndex + countBatters(awayEvents[inning])) % DODGERS_BATTERS_LIST.length;
                    System.out.printf("道奇本局得分: %d (累計: %d)\n", 
                                    awaySummary.getRuns(), awayScore);
                } catch (InvalidScoringException | InningEndedException | InvalidRunCountException e) {
                    logger.error("上半局錯誤: {}", e.getMessage());
                    System.err.println("上半局發生錯誤: " + e.getMessage());
                }
            }

            // 下半局 - 主隊進攻
            if (inning < homeEvents.length && homeEvents[inning] != null) {
                System.out.println("\n--- 下半局：藍鳥進攻 ---");
                try {
                    InningSummary homeSummary = getInningSummary(
                        homeEvents[inning], 
                        BLUE_JAYS_BATTERS_LIST, 
                        homeBatterIndex
                    );
                    homeScore += homeSummary.getRuns();
                    homeBatterIndex = (homeBatterIndex + countBatters(homeEvents[inning])) % BLUE_JAYS_BATTERS_LIST.length;
                    System.out.printf("藍鳥本局得分: %d (累計: %d)\n", 
                                    homeSummary.getRuns(), homeScore);
                } catch (InvalidScoringException | InningEndedException | InvalidRunCountException e) {
                    logger.error("下半局錯誤: {}", e.getMessage());
                    System.err.println("下半局發生錯誤: " + e.getMessage());
                }
            }

            // 顯示當前比數
            System.out.printf("\n當前比分 - 道奇 %d : %d 藍鳥\n", awayScore, homeScore);
        }

        // 最終結果
        System.out.println("\n\n╔════════════════════════════════════════╗");
        System.out.println("║              比賽結果                  ║");
        System.out.println("╚════════════════════════════════════════╝");
        System.out.printf("最終比分：道奇 %d : %d 藍鳥\n", awayScore, homeScore);
        if (awayScore > homeScore) {
            System.out.println("勝利隊伍：道奇 🎉");
        } else if (homeScore > awayScore) {
            System.out.println("勝利隊伍：藍鳥 🎉");
        } else {
            System.out.println("平手！");
        }
    }

    /**
     * 計算打席數
     */
    private static int countBatters(String[] events) {
        int count = 0;
        for (String event : events) {
            if (!event.isEmpty()) {
                count++;
            }
        }
        return count;
    }
}

