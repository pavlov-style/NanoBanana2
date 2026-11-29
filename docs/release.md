# リリース手順

## バージョンの付け方

`app/build.gradle.kts` の 2 か所を変更します。

| 項目 | 付け方 | 例 |
|---|---|---|
| `versionName` | `メジャー.マイナー.パッチ`（ユーザーに見える番号） | `1.2.0` |
| `versionCode` | リリースのたびに 1 ずつ増やす整数（Google Play が使う） | `5` |

- パッチ：不具合の修正だけ（1.2.0 → 1.2.1）
- マイナー：機能の追加（1.2.1 → 1.3.0）
- メジャー：大きな作り直し（1.3.0 → 2.0.0）

## 署名鍵の準備（最初の 1 回だけ）

1. Android Studio の **Build → Generate Signed App Bundle / APK** で鍵（`.jks`）を作る
2. 鍵ファイルはプロジェクトの**外**に保存し、必ずバックアップする（なくすとアプリを更新できなくなる）
3. `keystore.properties.example` をコピーして `keystore.properties` を作り、鍵の場所とパスワードを書く
   （`keystore.properties` は `.gitignore` で除外済み。コミットしない）

## リリースの流れ

1. `CHANGELOG.md` に今回の変更内容を書く
2. `versionCode` と `versionName` を上げる
3. チェックを実行する：`./gradlew assembleDebug testDebugUnitTest lintDebug`
4. App Bundle を作る：`./gradlew bundleRelease`
   → `app/build/outputs/bundle/release/app-release.aab`
5. Google Play Console にアップロードし、「更新内容」に CHANGELOG の内容を書く
6. Git にタグを付ける
   ```bash
   git tag v1.2.0
   git push origin v1.2.0
   ```

## CI で署名する場合

鍵の情報は GitHub の **Settings → Secrets and variables → Actions** に登録し、環境変数で渡します。
`app/build.gradle.kts` は `keystore.properties` がないとき、次の環境変数を読みます。

| 環境変数 | 内容 |
|---|---|
| `RELEASE_STORE_FILE` | 鍵ファイルのパス |
| `RELEASE_STORE_PASSWORD` | 鍵ストアのパスワード |
| `RELEASE_KEY_ALIAS` | 鍵の別名 |
| `RELEASE_KEY_PASSWORD` | 鍵のパスワード |
