package baseball;

/**
 * 棒球速記系統 V2 - 主程式範例
 */
public class Main {
    public static void main(String[] args) {
        demonstrateV2Features();
    }

    private static void demonstrateV2Features() {
        System.out.println("╔═══════════════════════════════════════════════╗");
        System.out.println("║   棒球速記播報系統 V2 - 功能展示            ║");
        System.out.println("╚═══════════════════════════════════════════════╝");

        // === 功能 1: 雙殺展示 ===
        System.out.println("\n\n【功能 1: 雙殺 (6-4-3)】");
        String[] doublePlayDemo = {
            "1B",       // 一壘有人
            "6-4-3",    // 雙殺
            "K"         // 三振
        };
        announceInning("雙殺展示", doublePlayDemo);

        // === 功能 2: 特殊得分標記 ===
        System.out.println("\n\n【功能 2: 特殊得分標記 (1B 2R)】");
        String[] specialRunsDemo = {
            "2B",       // 二壘安打
            "3B",       // 三壘安打 (二、三壘有人)
            "1B 2R",    // 一壘安打帶回 2 分
            "K", "K", "K"
        };
        announceInning("特殊得分", specialRunsDemo);

        // === 功能 3: 異常偵測 - 不合理得分 ===
        System.out.println("\n\n【功能 3: 異常偵測 - 不合理得分】");
        String[] invalidRunsDemo = {
            "1B",       // 只有一人上壘
            "1B 3R"     // 卻標記得 3 分 (不合理!)
        };
        announceInning("異常偵測", invalidRunsDemo);

        // === 功能 4: 3 Out 後的錯誤偵測 ===
        System.out.println("\n\n【功能 4: 3 Out 後的錯誤偵測】");
        String[] afterThreeOutsDemo = {
            "K", "K", "K",  // 三個出局
            "HR 4R"         // 局數已結束，此事件不應發生
        };
        announceInning("3 Out 錯誤", afterThreeOutsDemo);

        // === 功能 5: 完整九局比賽 ===
        System.out.println("\n\n【功能 5: 完整九局比賽展示】");
        demonstrateFullGame();
    }

    private static void announceInning(String description, String[] events) {
        String[] battersList = {
            "Shohei Ohtani", "Mookie Betts", "Freddie Freeman",
            "Will Smith", "Max Muncy", "Teo. Hernández",
            "Tommy Edman", "Andy Pages", "Miguel Rojas"
        };
        PlayByPlayAnnouncer.announceInning(events, description, battersList, 0);
    }

    private static void demonstrateFullGame() {
        // 道奇 (客隊) 九局進攻
        String[][] dodgersInnings = {
            {"1B", "2B 1R", "K", "F8", "6-3"},           // 1局上: 1分
            {"BB", "HR 2R", "K", "K", "K"},              // 2局上: 2分
            {"K", "K", "K"},                             // 3局上: 0分
            {"1B", "1B", "1B", "6-4-3", "K"},            // 4局上: 0分 (雙殺)
            {"3B", "1B 1R", "K", "K", "K"},              // 5局上: 1分
            {"BB", "BB", "BB", "BB 1R", "K", "K", "K"},  // 6局上: 1分
            {"K", "K", "K"},                             // 7局上: 0分
            {"2B", "2B 1R", "K", "K", "K"},              // 8局上: 1分
            {"1B", "K", "K", "K"}                        // 9局上: 0分
        };

        // 藍鳥 (主隊) 九局進攻
        String[][] blueJaysInnings = {
            {"F7", "6-3", "K"},                          // 1局下: 0分
            {"1B", "1B", "1B 1R", "6-4-3"},              // 2局下: 1分
            {"BB", "K", "K", "K"},                       // 3局下: 0分
            {"2B", "K", "3B 1R", "K", "K"},              // 4局下: 1分
            {"K", "K", "K"},                             // 5局下: 0分
            {"1B", "2B", "K", "K", "K"},                 // 6局下: 0分
            {"HR 1R", "K", "K", "K"},                    // 7局下: 1分
            {"K", "K", "K"},                             // 8局下: 0分
            {"1B", "1B", "2B 2R", "K", "K"}              // 9局下: 2分
        };

        PlayByPlayAnnouncer.announceFullGame(dodgersInnings, blueJaysInnings);
    }
}

