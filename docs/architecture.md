# 設計

<!-- アプリの構造が決まったら書き換えてください。
     コードを大きく変えたときは、このファイルも更新します。 -->

## 全体の構成

```
画面（Activity / Fragment）
   ↓ 呼び出す
ロジック（〇〇Manager / 〇〇Repository）
   ↓ 読み書き
データ（ファイル / SharedPreferences / Room など）
```

- 画面のクラスには表示と操作の受け付けだけを書き、処理はロジック側のクラスに分ける
- ロジック側のクラスは Android に依存しない形にして、単体テストできるようにする

## パッケージ構成

```
com.pavlov_project.template
├── ui/        画面（Activity・Fragment・Adapter）
├── data/      データの保存・読み込み
├── domain/    アプリの中心となる処理
└── util/      共通の小さな処理
```

<!-- 最初は MainActivity だけなので、クラスが増えてきたらこの構成に分けていきます -->

## 主なクラス

| クラス | 役割 |
|---|---|
| MainActivity | 起動時の画面 |

## データの保存

<!-- 例：設定は SharedPreferences、検出結果は CSV ファイルとして Downloads に保存 -->

## スレッドの扱い

- 時間のかかる処理は `ExecutorService` で別スレッドで実行する
- 結果を画面に反映するときは `runOnUiThread` または `Handler(Looper.getMainLooper())` を使う
