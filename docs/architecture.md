# 設計

## 全体の構成

```
画面（ui/MainActivity・CharacterSelectActivity）
   ↓ 呼び出す（ExecutorService で別スレッド）
データ（data/StudyRepository … SharedPreferences に JSON で保存）
   ↓
ロジック（domain/Growth・StudyRecord … Android 非依存、単体テストあり）
```

- 画面のクラスには表示と操作の受け付けだけを書き、処理はロジック側のクラスに分ける
- ロジック側のクラスは Android に依存しない形にして、単体テストできるようにする

## パッケージ構成

```
com.pavlov_project.template
├── ui/        画面（Activity）
├── data/      データの保存・読み込み
└── domain/    成長段階の計算・記録のデータ
```

## 主なクラス

| クラス | 役割 |
|---|---|
| ui.MainActivity | 成長表示・記録の追加と削除・成長ダイアログ |
| ui.CharacterSelectActivity | キャラ選択 |
| data.StudyRepository | 選んだキャラと記録の保存・読み込み |
| domain.Growth | 合計時間 → 段階・残り時間・進み具合（%）の計算 |
| domain.StudyRecord | 1回分の記録（時刻・分・科目） |
| domain.CharacterType | キャラの種類と、段階ごとの画像リソース |

## データの保存

SharedPreferences（ファイル名 `study`）

| キー | 内容 |
|---|---|
| `character` | 選んだキャラのキー（`otter` / `capybara` / `redpanda` / `dolphin`） |
| `records` | 記録の JSON 配列 `[{"t":時刻ミリ秒,"m":分,"s":"科目"}, ...]` |

## 画像

- `res/drawable-nodpi/chara_<キャラ>_<段階>.webp`（512×512、背景透過）
- 元画像と作り方は `art/characters/README.md`

## スレッドの扱い

- 保存データの読み書きは各画面の `ExecutorService`（1スレッド）で実行する
- 結果を画面に反映するときは `runOnUiThread` を使う
