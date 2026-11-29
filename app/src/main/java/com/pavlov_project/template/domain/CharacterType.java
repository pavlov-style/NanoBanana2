package com.pavlov_project.template.domain;

import androidx.annotation.DrawableRes;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.annotation.StringRes;

import com.pavlov_project.template.R;

/**
 * 育てられるキャラクターの種類と、成長段階ごとの画像。
 */
public enum CharacterType {
    OTTER("otter", R.string.chara_otter, new int[]{
            R.drawable.chara_otter_1, R.drawable.chara_otter_2, R.drawable.chara_otter_3,
            R.drawable.chara_otter_4, R.drawable.chara_otter_5}),
    CAPYBARA("capybara", R.string.chara_capybara, new int[]{
            R.drawable.chara_capybara_1, R.drawable.chara_capybara_2, R.drawable.chara_capybara_3,
            R.drawable.chara_capybara_4, R.drawable.chara_capybara_5}),
    RED_PANDA("redpanda", R.string.chara_redpanda, new int[]{
            R.drawable.chara_redpanda_1, R.drawable.chara_redpanda_2, R.drawable.chara_redpanda_3,
            R.drawable.chara_redpanda_4, R.drawable.chara_redpanda_5}),
    DOLPHIN("dolphin", R.string.chara_dolphin, new int[]{
            R.drawable.chara_dolphin_1, R.drawable.chara_dolphin_2, R.drawable.chara_dolphin_3,
            R.drawable.chara_dolphin_4, R.drawable.chara_dolphin_5});

    /** 保存用のキー。enum 名を変えても保存データが壊れないよう、別に固定の文字列を持つ。 */
    private final String key;
    @StringRes
    private final int nameRes;
    @DrawableRes
    private final int[] stageImages;

    CharacterType(String key, @StringRes int nameRes, @DrawableRes int[] stageImages) {
        this.key = key;
        this.nameRes = nameRes;
        this.stageImages = stageImages;
    }

    @NonNull
    public String getKey() {
        return key;
    }

    @StringRes
    public int getNameRes() {
        return nameRes;
    }

    /** 成長段階（1〜5）に対応する画像。 */
    @DrawableRes
    public int imageFor(int stage) {
        int index = Math.max(1, Math.min(stage, stageImages.length)) - 1;
        return stageImages[index];
    }

    /** 保存用のキーから種類を探す。見つからなければ null。 */
    @Nullable
    public static CharacterType fromKey(@Nullable String key) {
        for (CharacterType type : values()) {
            if (type.key.equals(key)) {
                return type;
            }
        }
        return null;
    }
}
