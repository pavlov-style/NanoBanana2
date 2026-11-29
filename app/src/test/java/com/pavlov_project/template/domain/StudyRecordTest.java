package com.pavlov_project.template.domain;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

import java.util.Arrays;
import java.util.Collections;

public class StudyRecordTest {

    @Test
    public void isValidMinutes_1分から1日分まで() {
        assertFalse(StudyRecord.isValidMinutes(0));
        assertTrue(StudyRecord.isValidMinutes(1));
        assertTrue(StudyRecord.isValidMinutes(1440));
        assertFalse(StudyRecord.isValidMinutes(1441));
    }

    @Test(expected = IllegalArgumentException.class)
    public void 範囲外の時間では作れない() {
        new StudyRecord(0, 0, "数学");
    }

    @Test
    public void subject_nullは空文字になり前後の空白は除かれる() {
        assertEquals("", new StudyRecord(0, 10, null).getSubject());
        assertEquals("英語", new StudyRecord(0, 10, "  英語 ").getSubject());
    }

    @Test
    public void totalMinutes_合計() {
        assertEquals(0, StudyRecord.totalMinutes(Collections.emptyList()));
        assertEquals(75, StudyRecord.totalMinutes(Arrays.asList(
                new StudyRecord(1, 30, "数学"),
                new StudyRecord(2, 45, ""))));
    }
}
