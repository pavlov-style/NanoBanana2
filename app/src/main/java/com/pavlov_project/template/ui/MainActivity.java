package com.pavlov_project.template.ui;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.snackbar.Snackbar;
import com.pavlov_project.template.BuildConfig;
import com.pavlov_project.template.R;
import com.pavlov_project.template.data.StudyRepository;
import com.pavlov_project.template.databinding.ActivityMainBinding;
import com.pavlov_project.template.databinding.DialogAddRecordBinding;
import com.pavlov_project.template.databinding.DialogGrowBinding;
import com.pavlov_project.template.databinding.ItemRecordBinding;
import com.pavlov_project.template.domain.CharacterType;
import com.pavlov_project.template.domain.Growth;
import com.pavlov_project.template.domain.StudyRecord;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * メイン画面。選んだキャラクターの成長段階と勉強の記録を表示し、記録を追加する。
 */
public class MainActivity extends AppCompatActivity {

    /** 画面に並べる最近の記録の件数。全件並べると長くなりすぎるため絞る。 */
    private static final int RECENT_RECORD_COUNT = 10;

    /** 段階ごとの画像の拡大率。段階が上がるほど大きく見せて「育った」感を出す。 */
    private static final float[] STAGE_SCALES = {0.6f, 0.7f, 0.8f, 0.9f, 1.0f};

    private ActivityMainBinding binding;
    private StudyRepository repository;
    // 保存データの読み書きを UI スレッドで行わないための専用スレッド。
    // 1本にすることで、追加と読み込みの順番が入れ替わらないようにしている。
    private final ExecutorService executor = Executors.newSingleThreadExecutor();

    @Nullable
    private CharacterType character;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);

        binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        // ステータスバー・ナビゲーションバーに内容が隠れないよう余白を付ける
        ViewCompat.setOnApplyWindowInsetsListener(binding.getRoot(), (v, insets) -> {
            Insets bars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(bars.left, bars.top, bars.right, bars.bottom);
            return insets;
        });

        repository = new StudyRepository(this);

        binding.textVersion.setText(getString(R.string.version_format, BuildConfig.VERSION_NAME));
        binding.buttonAddRecord.setOnClickListener(v -> showAddRecordDialog());
        binding.buttonChangeCharacter.setOnClickListener(v ->
                startActivity(new Intent(this, CharacterSelectActivity.class)));
    }

    @Override
    protected void onResume() {
        super.onResume();
        // キャラ選択画面から戻ったときにも最新の状態を表示するため、毎回読み込み直す
        loadAndShow(-1);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        executor.shutdown();
    }

    /**
     * 保存データを読み込んで画面に反映する。
     *
     * @param previousStage 記録追加の前の段階。段階が上がっていたらお祝いを出す。比べない場合は -1
     */
    private void loadAndShow(int previousStage) {
        executor.execute(() -> {
            CharacterType loadedCharacter = repository.getCharacter();
            List<StudyRecord> records = repository.getRecords();
            runOnUiThread(() -> {
                if (isFinishing() || isDestroyed()) {
                    return;
                }
                if (loadedCharacter == null) {
                    // 初回起動時はまず育てるキャラを選んでもらう
                    startActivity(new Intent(this, CharacterSelectActivity.class));
                    return;
                }
                character = loadedCharacter;
                long total = StudyRecord.totalMinutes(records);
                showCharacter(loadedCharacter, total);
                showRecords(records);
                int stage = Growth.stageFor(total);
                if (previousStage > 0 && stage > previousStage) {
                    showGrowDialog(loadedCharacter, stage);
                }
            });
        });
    }

    private void showCharacter(@NonNull CharacterType type, long totalMinutes) {
        int stage = Growth.stageFor(totalMinutes);
        String name = getString(type.getNameRes());
        String stageName = stageName(stage);

        binding.imageCharacter.setImageResource(type.imageFor(stage));
        float scale = STAGE_SCALES[stage - 1];
        binding.imageCharacter.setScaleX(scale);
        binding.imageCharacter.setScaleY(scale);
        binding.imageCharacter.setContentDescription(
                getString(R.string.chara_image_description, name, stageName));

        binding.textCharacterName.setText(name);
        binding.textStage.setText(getString(R.string.stage_format, stage, Growth.STAGE_COUNT, stageName));
        binding.progressStage.setProgressCompat(Growth.progressPercentInStage(totalMinutes), true);
        if (Growth.isMaxStage(totalMinutes)) {
            binding.textNextStage.setText(R.string.max_stage_reached);
        } else {
            binding.textNextStage.setText(getString(R.string.next_stage_format,
                    formatDuration(Growth.minutesToNextStage(totalMinutes))));
        }
        binding.textTotal.setText(getString(R.string.total_format, formatDuration(totalMinutes)));
    }

    private void showRecords(@NonNull List<StudyRecord> records) {
        binding.containerRecords.removeAllViews();
        boolean empty = records.isEmpty();
        binding.textNoRecords.setVisibility(empty ? View.VISIBLE : View.GONE);
        binding.textDeleteHint.setVisibility(empty ? View.GONE : View.VISIBLE);

        SimpleDateFormat dateFormat =
                new SimpleDateFormat(getString(R.string.record_date_pattern), Locale.JAPAN);
        LayoutInflater inflater = getLayoutInflater();
        int count = Math.min(records.size(), RECENT_RECORD_COUNT);
        for (int i = 0; i < count; i++) {
            StudyRecord record = records.get(i);
            ItemRecordBinding item = ItemRecordBinding.inflate(inflater, binding.containerRecords, false);
            String date = dateFormat.format(new Date(record.getTimestampMillis()));
            String subject = TextUtils.isEmpty(record.getSubject())
                    ? getString(R.string.record_no_subject) : record.getSubject();
            item.textRecordMain.setText(getString(R.string.record_line_format, date, subject));
            item.textRecordMinutes.setText(formatDuration(record.getMinutes()));
            item.getRoot().setOnLongClickListener(v -> {
                confirmDelete(record, date);
                return true;
            });
            binding.containerRecords.addView(item.getRoot());
        }
    }

    private void showAddRecordDialog() {
        DialogAddRecordBinding dialogBinding = DialogAddRecordBinding.inflate(getLayoutInflater());
        AlertDialog dialog = new MaterialAlertDialogBuilder(this)
                .setTitle(R.string.dialog_add_title)
                .setView(dialogBinding.getRoot())
                .setPositiveButton(R.string.save, null)
                .setNegativeButton(R.string.cancel, null)
                .create();
        // 入力が不正なときにダイアログを閉じずにエラーを見せるため、表示後にボタンの処理を差し替える
        dialog.setOnShowListener(d -> dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(v -> {
            int minutes = parseMinutes(String.valueOf(dialogBinding.editMinutes.getText()));
            if (!StudyRecord.isValidMinutes(minutes)) {
                dialogBinding.layoutMinutes.setError(getString(R.string.error_minutes));
                return;
            }
            String subject = String.valueOf(dialogBinding.editSubject.getText());
            addRecord(new StudyRecord(System.currentTimeMillis(), minutes, subject));
            dialog.dismiss();
        }));
        dialog.show();
        dialogBinding.editMinutes.requestFocus();
    }

    private void addRecord(@NonNull StudyRecord record) {
        executor.execute(() -> {
            int before = Growth.stageFor(StudyRecord.totalMinutes(repository.getRecords()));
            repository.addRecord(record);
            runOnUiThread(() -> {
                Snackbar.make(binding.getRoot(),
                        getString(R.string.record_saved, formatDuration(record.getMinutes())),
                        Snackbar.LENGTH_SHORT).show();
                loadAndShow(before);
            });
        });
    }

    private void confirmDelete(@NonNull StudyRecord record, @NonNull String dateText) {
        new MaterialAlertDialogBuilder(this)
                .setTitle(R.string.dialog_delete_title)
                .setMessage(getString(R.string.dialog_delete_message, dateText))
                .setPositiveButton(R.string.delete, (d, w) -> executor.execute(() -> {
                    repository.deleteRecord(record.getTimestampMillis());
                    runOnUiThread(() -> loadAndShow(-1));
                }))
                .setNegativeButton(R.string.cancel, null)
                .show();
    }

    private void showGrowDialog(@NonNull CharacterType type, int stage) {
        DialogGrowBinding growBinding = DialogGrowBinding.inflate(getLayoutInflater());
        growBinding.imageGrown.setImageResource(type.imageFor(stage));
        growBinding.textGrowMessage.setText(getString(R.string.grow_message,
                getString(type.getNameRes()), stageName(stage)));
        new MaterialAlertDialogBuilder(this)
                .setTitle(R.string.grow_title)
                .setView(growBinding.getRoot())
                .setPositiveButton(R.string.ok, null)
                .show();
    }

    @NonNull
    private String stageName(int stage) {
        String[] names = getResources().getStringArray(R.array.stage_names);
        return names[stage - 1];
    }

    @NonNull
    private String formatDuration(long minutes) {
        long hours = minutes / 60;
        long rest = minutes % 60;
        if (hours == 0) {
            return getString(R.string.duration_minutes, (int) rest);
        }
        return getString(R.string.duration_hours_minutes, (int) hours, (int) rest);
    }

    /** 数字でない・空の入力は 0（＝不正）として扱う。 */
    private static int parseMinutes(@Nullable String text) {
        if (text == null) {
            return 0;
        }
        try {
            return Integer.parseInt(text.trim());
        } catch (NumberFormatException e) {
            return 0;
        }
    }
}
