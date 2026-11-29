package com.pavlov_project.template.domain;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

public class GrowthTest {

    @Test
    public void stageFor_境界値で段階が上がる() {
        assertEquals(1, Growth.stageFor(0));
        assertEquals(1, Growth.stageFor(59));
        assertEquals(2, Growth.stageFor(60));
        assertEquals(2, Growth.stageFor(299));
        assertEquals(3, Growth.stageFor(300));
        assertEquals(3, Growth.stageFor(899));
        assertEquals(4, Growth.stageFor(900));
        assertEquals(4, Growth.stageFor(1799));
        assertEquals(5, Growth.stageFor(1800));
        assertEquals(5, Growth.stageFor(100_000));
    }

    @Test
    public void stageFor_負の値は段階1() {
        assertEquals(1, Growth.stageFor(-10));
    }

    @Test
    public void minutesToNextStage_次の段階までの残り時間() {
        assertEquals(60, Growth.minutesToNextStage(0));
        assertEquals(1, Growth.minutesToNextStage(59));
        assertEquals(240, Growth.minutesToNextStage(60));
        assertEquals(0, Growth.minutesToNextStage(1800));
    }

    @Test
    public void progressPercentInStage_段階内の進み具合() {
        assertEquals(0, Growth.progressPercentInStage(0));
        assertEquals(50, Growth.progressPercentInStage(30));
        assertEquals(0, Growth.progressPercentInStage(60));
        assertEquals(50, Growth.progressPercentInStage(180)); // 60〜300 の中間
        assertEquals(100, Growth.progressPercentInStage(1800));
    }

    @Test
    public void isMaxStage() {
        assertFalse(Growth.isMaxStage(1799));
        assertTrue(Growth.isMaxStage(1800));
    }

    @Test(expected = IllegalArgumentException.class)
    public void thresholdMinutes_範囲外の段階は例外() {
        Growth.thresholdMinutes(6);
    }
}
