---
name: run-checks
description: ビルド・単体テスト・Lint をまとめて実行し、問題があれば原因を調べて報告する。「チェックして」「テストして」「コミット前の確認」と頼まれたときに使う。
---

# ビルド・テスト・Lint をまとめて確認する

## 手順

1. 次を実行する
   ```bash
   ./gradlew assembleDebug testDebugUnitTest lintDebug
   ```
2. **失敗した場合**
   - ビルドエラー：エラーメッセージのファイルと行を開き、原因を特定する
   - テスト失敗：`app/build/reports/tests/testDebugUnitTest/index.html` の内容を確認する
   - Lint エラー：`app/build/reports/lint-results-debug.txt` を確認する
   - 原因と修正案をユーザーに示す。修正してよいと言われたら直して、もう一度実行する
3. **成功した場合**：Lint の警告（warning）があれば件数と主なものを伝える

## 報告の形式

- 結果：成功 / 失敗
- 失敗した項目と原因
- 対応した内容、または提案する修正
