package com.pavlov_project.template.domain;

/**
 * 1回分の勉強の記録。
 */
public final class StudyRecord {

    /** 1回に記録できる最大の時間（分）。打ち間違いで一気に育ってしまうのを防ぐため1日分までにする。 */
    public static final int MAX_MINUTES = 24 * 60;

    private final long timestampMillis;
    private final int minutes;
    private final String subject;

    public StudyRecord(long timestampMillis, int minutes, String subject) {
        if (!isValidMinutes(minutes)) {
            throw new IllegalArgumentException("minutes out of range: " + minutes);
        }
        this.timestampMillis = timestampMillis;
        this.minutes = minutes;
        this.subject = subject == null ? "" : subject.trim();
    }

    /** 記録できる時間かどうか（1分以上・1日以内）。 */
    public static boolean isValidMinutes(int minutes) {
        return minutes >= 1 && minutes <= MAX_MINUTES;
    }

    public long getTimestampMillis() {
        return timestampMillis;
    }

    public int getMinutes() {
        return minutes;
    }

    /** 科目やメモ。未入力なら空文字。 */
    public String getSubject() {
        return subject;
    }

    /** 記録の合計時間（分）。 */
    public static long totalMinutes(Iterable<StudyRecord> records) {
        long total = 0;
        for (StudyRecord r : records) {
            total += r.getMinutes();
        }
        return total;
    }
}
