# .claude フォルダ

Claude Code の設定・スキル・エージェントを置くフォルダです。Git で共有されます。

```
.claude/
├── settings.json          チーム共有の設定（コマンドの許可・禁止）
├── settings.local.json    自分専用の設定（Git には入らない）
├── skills/                スキル（作業の手順書）
│   ├── add-screen/        新しい画面を追加
│   └── run-checks/        ビルド・テスト・Lint の確認
└── agents/                サブエージェント（専門の担当者）
    └── code-reviewer.md   コードレビュー
```

## スキルを追加する

`skills/<スキル名>/SKILL.md` を作ります。

```markdown
---
name: スキル名（英小文字とハイフン）
description: 何をするスキルか、どんなときに使うか
---

# 手順
1. ...
```

- Claude が `description` を見て、必要なときに自動で使います
- `/スキル名` と入力して直接呼び出すこともできます
- 手順で使うスクリプトやひな形ファイルを同じフォルダに置けます

## エージェントを追加する

`agents/<エージェント名>.md` を作ります。

```markdown
---
name: エージェント名
description: 何を担当するか、どんなときに使うか
tools: Read, Grep, Glob     # 使えるツールを制限（省略するとすべて使える）
---

ここにエージェントへの指示（役割・進め方・報告の形式）を書く。
```

- 別の会話として動くので、メインの会話が長くなりません
- Claude Code で `/agents` と入力すると、一覧の確認や対話形式での作成ができます

## 追加するとよさそうなもの（例）

- スキル：`release-build`（バージョン番号を上げて署名付きビルド）、`add-library`（ライブラリ追加の手順）
- エージェント：`test-writer`（単体テストを書く）、`ui-checker`（レイアウトや文言の確認）
