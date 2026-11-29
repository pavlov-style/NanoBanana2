package com.pavlov_project.template.data;

import android.content.Context;
import android.content.SharedPreferences;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.annotation.WorkerThread;

import com.pavlov_project.template.domain.CharacterType;
import com.pavlov_project.template.domain.StudyRecord;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * 選んだキャラクターと勉強の記録を端末内（SharedPreferences）に保存する。
 *
 * 記録は1日数件程度の小さなデータなので、DB を入れずに JSON 文字列でまとめて保存している。
 * ファイルの読み書きを伴うため、UI スレッド以外から呼ぶこと。
 */
public class StudyRepository {

    private static final String PREFS_NAME = "study";
    private static final String KEY_CHARACTER = "character";
    private static final String KEY_RECORDS = "records";

    private static final String JSON_TIME = "t";
    private static final String JSON_MINUTES = "m";
    private static final String JSON_SUBJECT = "s";

    private final SharedPreferences prefs;

    public StudyRepository(@NonNull Context context) {
        this.prefs = context.getApplicationContext()
                .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
    }

    /** 選んだキャラクター。まだ選んでいなければ null。 */
    @WorkerThread
    @Nullable
    public CharacterType getCharacter() {
        return CharacterType.fromKey(prefs.getString(KEY_CHARACTER, null));
    }

    @WorkerThread
    public void setCharacter(@NonNull CharacterType type) {
        prefs.edit().putString(KEY_CHARACTER, type.getKey()).commit();
    }

    /** すべての記録を新しい順に返す。 */
    @WorkerThread
    @NonNull
    public List<StudyRecord> getRecords() {
        List<StudyRecord> list = new ArrayList<>();
        String json = prefs.getString(KEY_RECORDS, "[]");
        try {
            JSONArray array = new JSONArray(json);
            for (int i = 0; i < array.length(); i++) {
                JSONObject o = array.getJSONObject(i);
                int minutes = o.getInt(JSON_MINUTES);
                // 壊れたデータが1件あっても他の記録は表示できるよう、範囲外は読み飛ばす
                if (StudyRecord.isValidMinutes(minutes)) {
                    list.add(new StudyRecord(o.getLong(JSON_TIME), minutes, o.optString(JSON_SUBJECT, "")));
                }
            }
        } catch (JSONException e) {
            // 保存データが壊れている場合は記録なしとして扱う（アプリが起動できなくなるのを避ける）
            return new ArrayList<>();
        }
        Collections.sort(list, (a, b) -> Long.compare(b.getTimestampMillis(), a.getTimestampMillis()));
        return list;
    }

    @WorkerThread
    public void addRecord(@NonNull StudyRecord record) {
        List<StudyRecord> list = getRecords();
        list.add(record);
        saveRecords(list);
    }

    /** 時刻が一致する記録を削除する（同じミリ秒に2件記録されることはまずないため時刻を ID 代わりにしている）。 */
    @WorkerThread
    public void deleteRecord(long timestampMillis) {
        List<StudyRecord> list = getRecords();
        for (int i = 0; i < list.size(); i++) {
            if (list.get(i).getTimestampMillis() == timestampMillis) {
                list.remove(i);
                break;
            }
        }
        saveRecords(list);
    }

    private void saveRecords(List<StudyRecord> list) {
        JSONArray array = new JSONArray();
        try {
            for (StudyRecord r : list) {
                JSONObject o = new JSONObject();
                o.put(JSON_TIME, r.getTimestampMillis());
                o.put(JSON_MINUTES, r.getMinutes());
                o.put(JSON_SUBJECT, r.getSubject());
                array.put(o);
            }
        } catch (JSONException e) {
            throw new IllegalStateException(e);
        }
        // 直後に読み直すので apply ではなく commit で確実に書き込む（呼び出しは別スレッド）
        prefs.edit().putString(KEY_RECORDS, array.toString()).commit();
    }
}
