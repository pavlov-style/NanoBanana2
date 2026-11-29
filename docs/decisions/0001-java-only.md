# 0001 開発言語は Java、UI は XML レイアウト

- 状態：採用
- 日付：2026-11-29

## 背景

pavlov-project.com で作る Android アプリの開発言語と、画面の作り方を統一する必要があった。

## 決定

- 開発言語は Java 17 とし、Kotlin は使わない
- 画面は XML レイアウト + ViewBinding で作り、Jetpack Compose は使わない

## 理由

- 開発者が Java に慣れており、すべてのアプリで同じ書き方にそろえられる
- XML レイアウトは Android Studio のプレビューで確認しやすい

## 影響

- Kotlin 専用のライブラリ（Compose など）は使えない。ライブラリを選ぶときは Java から使えるか確認する
- Claude Code には CLAUDE.md で同じルールを伝えている
