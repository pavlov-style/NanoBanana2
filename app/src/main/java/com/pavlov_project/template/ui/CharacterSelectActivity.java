package com.pavlov_project.template.ui;

import android.os.Bundle;
import android.widget.GridLayout;

import androidx.activity.EdgeToEdge;
import androidx.activity.OnBackPressedCallback;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.pavlov_project.template.data.StudyRepository;
import com.pavlov_project.template.databinding.ActivityCharacterSelectBinding;
import com.pavlov_project.template.databinding.ItemCharacterBinding;
import com.pavlov_project.template.domain.CharacterType;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * 育てるキャラクターを選ぶ画面。初回起動時と「キャラを変える」から開く。
 */
public class CharacterSelectActivity extends AppCompatActivity {

    /** 選択肢として見せる段階。赤ちゃんだと特徴が分かりにくいので、本を読んでいる段階3を使う。 */
    private static final int PREVIEW_STAGE = 3;

    private ActivityCharacterSelectBinding binding;
    private StudyRepository repository;
    private final ExecutorService executor = Executors.newSingleThreadExecutor();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);

        binding = ActivityCharacterSelectBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        ViewCompat.setOnApplyWindowInsetsListener(binding.getRoot(), (v, insets) -> {
            Insets bars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(bars.left, bars.top, bars.right, bars.bottom);
            return insets;
        });

        repository = new StudyRepository(this);
        executor.execute(() -> {
            CharacterType current = repository.getCharacter();
            runOnUiThread(() -> {
                if (!isFinishing() && !isDestroyed()) {
                    buildOptions(current);
                }
            });
        });
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        executor.shutdown();
    }

    private void buildOptions(@Nullable CharacterType current) {
        if (current == null) {
            // 初回（まだ選んでいない）に戻るボタンで閉じると、メイン画面がまたこの画面を開いて
            // 抜け出せなくなるため、アプリごと閉じる
            getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
                @Override
                public void handleOnBackPressed() {
                    finishAffinity();
                }
            });
        }
        binding.gridCharacters.removeAllViews();
        for (CharacterType type : CharacterType.values()) {
            ItemCharacterBinding item =
                    ItemCharacterBinding.inflate(getLayoutInflater(), binding.gridCharacters, false);
            item.imageOption.setImageResource(type.imageFor(PREVIEW_STAGE));
            item.textOptionName.setText(type.getNameRes());
            item.getRoot().setChecked(type == current);
            item.getRoot().setOnClickListener(v -> select(type));

            // 2列で横幅を均等に分ける（幅 0dp ＋ 列の重み 1）
            // 親を指定して inflate しているので GridLayout 用の LayoutParams（XML の余白込み）になっている
            GridLayout.LayoutParams params = (GridLayout.LayoutParams) item.getRoot().getLayoutParams();
            params.width = 0;
            params.columnSpec = GridLayout.spec(GridLayout.UNDEFINED, 1f);
            binding.gridCharacters.addView(item.getRoot(), params);
        }
    }

    private void select(CharacterType type) {
        executor.execute(() -> {
            repository.setCharacter(type);
            // 保存が終わってから閉じることで、戻った先のメイン画面が新しいキャラを読み込める
            runOnUiThread(this::finish);
        });
    }
}
