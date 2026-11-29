package com.pavlov_project.template.domain;

/**
 * 合計勉強時間からキャラクターの成長段階を計算する。
 *
 * Android に依存しない純粋なロジックにして、PC 上の単体テストで確かめられるようにしている。
 */
public final class Growth {

    /** 成長段階の数（1〜5段階）。 */
    public static final int STAGE_COUNT = 5;

    /**
     * 各段階に到達するのに必要な合計勉強時間（分）。添字 0 が段階1。
     * 最初は早く育って達成感を得やすく、後半ほど時間がかかるように間隔を広げている。
     * 1時間・5時間・15時間・30時間。
     */
    private static final int[] STAGE_THRESHOLDS_MINUTES = {0, 60, 300, 900, 1800};

    private Growth() {
    }

    /** 合計勉強時間（分）に対する成長段階（1〜5）を返す。 */
    public static int stageFor(long totalMinutes) {
        int stage = 1;
        for (int i = 1; i < STAGE_THRESHOLDS_MINUTES.length; i++) {
            if (totalMinutes >= STAGE_THRESHOLDS_MINUTES[i]) {
                stage = i + 1;
            }
        }
        return stage;
    }

    /** 最終段階まで育ちきったかどうか。 */
    public static boolean isMaxStage(long totalMinutes) {
        return stageFor(totalMinutes) >= STAGE_COUNT;
    }

    /** 指定した段階に到達するのに必要な合計時間（分）。 */
    public static int thresholdMinutes(int stage) {
        if (stage < 1 || stage > STAGE_COUNT) {
            throw new IllegalArgumentException("stage must be 1.." + STAGE_COUNT + ": " + stage);
        }
        return STAGE_THRESHOLDS_MINUTES[stage - 1];
    }

    /** 次の段階まであと何分か。最終段階なら 0。 */
    public static long minutesToNextStage(long totalMinutes) {
        int stage = stageFor(totalMinutes);
        if (stage >= STAGE_COUNT) {
            return 0;
        }
        return thresholdMinutes(stage + 1) - Math.max(0, totalMinutes);
    }

    /**
     * 今の段階の中でどこまで進んだか（0〜100）。プログレスバーに使う。
     * 最終段階では常に 100。
     */
    public static int progressPercentInStage(long totalMinutes) {
        int stage = stageFor(totalMinutes);
        if (stage >= STAGE_COUNT) {
            return 100;
        }
        long start = thresholdMinutes(stage);
        long end = thresholdMinutes(stage + 1);
        long done = Math.max(0, totalMinutes) - start;
        return (int) (done * 100 / (end - start));
    }
}
