---
name: add-screen
description: 新しい画面（Activity）を追加する。「〇〇画面を作って」「画面を追加して」と頼まれたときに使う。
---

# 新しい画面を追加する

ユーザーから画面名と目的を聞き取り、次の手順で追加する。画面名が不明なら最初に確認する。

## 手順

1. **クラス名を決める**：`<名前>Activity`（例：`SettingsActivity`）、レイアウトは `activity_<名前>.xml`（スネークケース）
2. **レイアウトを作る**：`app/src/main/res/layout/activity_<名前>.xml`
   - ルートは `ConstraintLayout`
   - ルート要素に `android:id` を付け、ViewBinding で参照できるようにする
3. **Activity を作る**：`app/src/main/java/<パッケージ>/` に配置。`MainActivity.java` と同じ形にする
   - `AppCompatActivity` を継承
   - `EdgeToEdge.enable(this)` と WindowInsets の余白処理を入れる
   - ViewBinding（`Activity<名前>Binding`）を使う
4. **Manifest に登録する**：`AndroidManifest.xml` の `<application>` 内に `<activity android:name=".<名前>Activity" android:exported="false" />`
5. **文字列を追加する**：画面タイトルなどを `strings.xml` に追加（日本語）
6. **遷移を追加する**（必要なら）：呼び出し元から `startActivity(new Intent(this, <名前>Activity.class))`
7. **確認する**：`./gradlew assembleDebug` が成功することを確認

## 完了時の報告

追加・変更したファイルの一覧と、画面への遷移方法を短く伝える。
