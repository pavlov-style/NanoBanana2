# CLAUDE.md

このファイルは Claude Code が作業を始めるときに読む、プロジェクトの説明書です。
テンプレートから新しいアプリを作ったら「アプリの概要」を書き換えてください。

## アプリの概要

<!-- TODO: このアプリが何をするのか、主な機能、対象ユーザーを書く -->
「そだてて勉強」：勉強時間を記録すると、選んだキャラクター（ラッコ・カピバラ・レッサーパンダ・イルカ）が5段階に成長する勉強記録アプリ。

## 詳しい資料（必要なときに読む）

- 要件・機能一覧：`docs/requirements.md` — 機能を作る前に必ず読む。書かれていない機能は勝手に追加しない
- 設計：`docs/architecture.md` — クラスを追加するときに読む
- 設計判断の記録：`docs/decisions/` — 方針を変えたくなったら、まずここを確認する
- リリース手順：`docs/release.md`
- プライバシーポリシー：`docs/privacy-policy.md` — 権限やデータの扱いを変えたら更新が必要

## 技術スタック

- 言語：**Java 17 のみ**。Kotlin のファイル・依存関係は追加しない
- UI：XML レイアウト + ViewBinding、Material 3（Jetpack Compose は使わない）
- ビルド：Gradle（Kotlin DSL）＋ バージョンカタログ `gradle/libs.versions.toml`
- minSdk 26 / targetSdk 36 / compileSdk 36
- パッケージ：`com.pavlov_project.template`（テンプレートから作成後に変更）

## ディレクトリ構成

```
app/src/main/java/com/pavlov_project/template/   Java ソース
app/src/main/res/layout/                          画面レイアウト（XML）
app/src/main/res/values/                          文字列・色・テーマ
app/src/test/                                     単体テスト（JUnit 4、PC で実行）
app/src/androidTest/                              端末上のテスト（Espresso）
gradle/libs.versions.toml                         ライブラリのバージョン
docs/                                             要件・設計・リリース手順など
.claude/skills/                                   Claude Code 用スキル
.claude/agents/                                   Claude Code 用サブエージェント
```

## コマンド

```bash
./gradlew assembleDebug          # ビルド
./gradlew testDebugUnitTest      # 単体テスト
./gradlew lintDebug              # Lint
./gradlew installDebug           # 接続中の端末にインストール
```

## 作業のルール

- コードを変更したら、最後に `./gradlew assembleDebug testDebugUnitTest` を実行して成功を確認する
- ライブラリを追加するときは `build.gradle.kts` に直接バージョンを書かず、`libs.versions.toml` に追加する
- 画面に表示する文字列はコードに直接書かず `strings.xml` に置く。UI の文言は日本語
- `findViewById` ではなく ViewBinding を使う
- 時間のかかる処理（通信・ファイル・DB）は UI スレッドで行わない（`ExecutorService` などを使う）
- 新しい権限を `AndroidManifest.xml` に追加するときは、理由をユーザーに説明してから行う
- ロジックを追加したら、可能な範囲で `app/src/test` に単体テストを書く
- コメントは日本語で、「なぜそうするのか」を中心に書く
- ユーザーに見える変更をしたら、`CHANGELOG.md` の「未リリース」に追記する
- 機能を完成させたら `docs/requirements.md` の状態を更新する。構成を大きく変えたら `docs/architecture.md` も更新する
- 新しい権限を追加したら、`docs/privacy-policy.md` も更新が必要だとユーザーに伝える

## 触ってはいけないもの

- `local.properties`、署名鍵（`*.jks`, `*.keystore`）、`keystore.properties`、`google-services.json`
- `gradle/wrapper/` 内のファイル（Gradle の更新はユーザーの指示があるときだけ）
