# Android Java テンプレート（pavlov-project.com）

Java で Android アプリを作るためのテンプレートリポジトリです。

## 構成

| 項目 | 内容 |
|---|---|
| 言語 | Java 17 |
| ビルド | Gradle 8.14.3（Kotlin DSL + バージョンカタログ） |
| Android Gradle Plugin | 8.13.0 |
| minSdk / targetSdk | 26（Android 8.0）/ 36 |
| UI | View + ViewBinding、Material 3 |
| パッケージ名 | `com.pavlov_project.template` |
| CI | GitHub Actions（ビルド・単体テスト・Lint） |
| AI 開発 | Claude Code（`CLAUDE.md`、`.claude/` にスキル・エージェント） |

## Claude Code での開発

- `CLAUDE.md`：プロジェクトのルール。Claude Code が毎回最初に読みます
- `.claude/settings.json`：`./gradlew` などを確認なしで実行できるよう許可し、署名鍵などは読めないようにしています
- `.claude/skills/`：`/add-screen`（画面の追加）、`/run-checks`（ビルド・テスト・Lint）
- `.claude/agents/`：`code-reviewer`（コードレビュー）

スキルやエージェントの追加方法は [.claude/README.md](.claude/README.md) を参照してください。

> ドメイン `pavlov-project.com` のハイフンは Java のパッケージ名に使えないため、
> Java の慣例に従い `com.pavlov_project` としています。

## テンプレートから新しいアプリを作ったら最初にやること

1. **プロジェクト名**：`settings.gradle.kts` の `rootProject.name`
2. **アプリ名**：`app/src/main/res/values/strings.xml` の `app_name`
3. **パッケージ名**（例：`com.pavlov_project.mynewapp`）
   - Android Studio で `app/src/main/java/com/pavlov_project/template` フォルダを右クリック →
     **Refactor → Rename** で `template` を新しい名前に変更
     （`test`・`androidTest` 側も同様）
   - `app/build.gradle.kts` の `namespace` と `applicationId` を変更
4. **アイコン**：`app/src/main/res` を右クリック → **New → Image Asset** で差し替え
5. この README と `CLAUDE.md` の「アプリの概要」を、アプリの説明に書き換え
6. `docs/requirements.md` に要件を書く（Claude Code はこれを見て機能を作ります）
7. 公開前に `docs/privacy-policy.md` を書き換えて Web で公開する

## ドキュメント

| ファイル | 内容 |
|---|---|
| [docs/requirements.md](docs/requirements.md) | 要件・機能一覧 |
| [docs/architecture.md](docs/architecture.md) | 設計 |
| [docs/decisions/](docs/decisions/) | 設計判断の記録 |
| [docs/release.md](docs/release.md) | リリース手順・署名鍵 |
| [docs/privacy-policy.md](docs/privacy-policy.md) | プライバシーポリシーのひな形 |
| [CHANGELOG.md](CHANGELOG.md) | 変更履歴 |

ライブラリの更新は Dependabot が毎週月曜にプルリクエストで知らせます。

`TODO:` で検索すると、変更が必要な箇所が見つかります。

## よく使うコマンド

```bash
./gradlew assembleDebug          # デバッグ APK をビルド
./gradlew installDebug           # 接続中の端末にインストール
./gradlew testDebugUnitTest      # 単体テスト
./gradlew connectedDebugAndroidTest  # 端末上のテスト
./gradlew lintDebug              # Lint チェック
```

デバッグ版はアプリ ID の末尾に `.debug` が付くため、リリース版と同じ端末に並べてインストールできます。

## 秘密情報について

署名鍵（`*.jks`）、`keystore.properties`、`google-services.json` は `.gitignore` で除外しています。
リポジトリにはコミットせず、CI で必要なときは GitHub の Secrets を使ってください。
