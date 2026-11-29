---
name: nanobanana
description: Generate new images from text and edit existing images with Google's Nano Banana Pro (Gemini 3 Pro Image, gemini-3-pro-image) via the Gemini API. Use this skill whenever the user wants to create, draw, render or illustrate an image, make a picture/illustration/icon/banner/thumbnail/mockup, or modify a photo or image (change background, recolor, add/remove objects, restyle, retouch) — including Japanese requests like 「画像を生成して」「イラストを作って」「この写真を編集して」「背景を変えて」「ナノバナナ」 — even if they don't say "Nano Banana" or "Gemini" explicitly.
---

# Nano Banana Pro（画像生成・画像編集）

Gemini API の `gemini-3-pro-image`（Nano Banana Pro）に接続して、テキストから画像を生成したり、既存の画像を指示どおりに編集したりする。通信と保存はすべて同梱スクリプト `scripts/nanobanana.py`（Python 標準ライブラリのみ・依存なし）が行う。API を自前で叩くコードは書かず、このスクリプトを使うこと。リクエスト形式やレスポンス解析（思考途中の画像を除外する処理など）がすでに正しく実装されているため。

## 事前準備：API キー

スクリプトは環境変数 `GEMINI_API_KEY`（なければ `GOOGLE_API_KEY`）を読む。

- 未設定ならスクリプトは終了コード 2 で止まる。その場合はユーザーに、Google AI Studio（https://aistudio.google.com/apikey）でキーを発行して環境変数に設定するよう案内する。
- キーをチャットに貼ってもらったり、ファイルにハードコードしたり、コミットしたりしない。漏えいすると課金に直結するため。
- Claude Code のクラウド環境では、`generativelanguage.googleapis.com` がネットワーク許可リストに入っていないと接続できない（`could not reach` エラー）。その場合は環境のネットワーク設定とキー（ネットワークシークレット）の設定が必要だとユーザーに伝える。

## 使い方

スクリプトのパスはこの SKILL.md と同じディレクトリの `scripts/nanobanana.py`。

### テキストから画像を生成

```bash
python3 <skill-dir>/scripts/nanobanana.py \
  --prompt "雨の夜の居心地のいいカフェ、水彩画風、窓から漏れる暖かい光" \
  --out outputs/cafe.png
```

### 既存の画像を編集

`--input` に元画像を渡し、`--prompt` に変更内容を書く。`--input` は複数指定でき、参照画像（人物・商品・スタイル見本など）を組み合わせることもできる。

```bash
python3 <skill-dir>/scripts/nanobanana.py \
  --input photo.jpg \
  --prompt "空を夕焼けに変えて。人物と建物はそのまま残す" \
  --out outputs/photo_sunset.png
```

### オプション

| オプション | 内容 |
|---|---|
| `--aspect-ratio` / `-a` | `1:1` `2:3` `3:2` `3:4` `4:3` `4:5` `5:4` `9:16` `16:9` `21:9` |
| `--image-size` / `-s` | 解像度 `1K` `2K` `4K`（大きいほど遅く高コスト。指定がなければ省略） |
| `--model` / `-m` | 既定 `gemini-3-pro-image`。404 になる場合は `gemini-3-pro-image-preview` を試す。環境変数 `NANOBANANA_MODEL` でも変更可 |
| `--google-search` | Google 検索でグラウンディング（最新の出来事・実在データを含むインフォグラフィックなど） |
| `--dry-run` | API を呼ばずに送信内容を表示（デバッグ用） |

用途から比率を選ぶ目安：YouTube サムネイル・スライド → `16:9`、スマホ壁紙・ストーリーズ → `9:16`、Instagram 投稿 → `1:1` か `4:5`、印刷用・細部重視 → `--image-size 2K` 以上。ユーザーが指定しない限り、用途に合うものを選んでよい。

### 出力

- 成功すると `SAVED: <path>` が保存したファイルごとに出る。複数枚返ってきたら `name_1.png`, `name_2.png` のように連番になる。拡張子は返ってきた MIME タイプに合わせて自動で付く。
- モデルがテキストも返した場合は `MODEL_TEXT: ...` として表示される。内容が役立つならユーザーに伝える。
- 出力先はユーザーの指定に従う。指定がなければ作業ディレクトリ内のわかりやすい名前（例：`outputs/<内容>.png`）にする。既存ファイルを上書きしないよう名前を選ぶ。
- 生成画像には Google の SynthID 透かしが埋め込まれている。

保存後は、Read ツールで画像を開いて結果を自分の目で確認し、指示どおりか（文字の誤り、残すべき部分が変わっていないか等）を見てからユーザーに報告する。明らかな失敗があれば、プロンプトを調整して作り直すか、ユーザーに確認する。

## プロンプトの書き方

Nano Banana Pro は文章を理解する力が強いので、キーワードの羅列より**状況を説明する文章**のほうが良い結果になる。

- **生成**：被写体・構図・スタイル（写真／水彩／3D など）・光・雰囲気・色を具体的に書く。ユーザーの依頼が短い場合は、意図を損なわない範囲で補って詳しくする。
- **編集**：「何を変えるか」と同時に「何を変えないか」を明記する（例：「人物の顔と服はそのまま」）。指定がないと関係ない部分まで変わることがある。
- **画像内の文字**：入れたい文言を「」や引用符で正確に示し、フォントの雰囲気や配置も書く。Pro は日本語を含む文字描画が得意。
- 日本語のプロンプトでもそのまま使える。

## エラー時の対処

| 表示 | 対処 |
|---|---|
| `GEMINI_API_KEY is not set` | 上記「事前準備」を案内 |
| `HTTP 401/403` | キーが無効・API 無効。キーを確認してもらう |
| `HTTP 404` | `--model gemini-3-pro-image-preview` で再試行 |
| `HTTP 429` | レート制限・クォータ超過。少し待つか課金設定を確認 |
| `prompt was blocked` / `no image returned (finishReason=SAFETY 等)` | 安全フィルタ。表現を変えて再試行するか、ユーザーに伝える |
| `could not reach` | ネットワーク制限。上記「事前準備」参照 |

同じエラーで何度も再試行しない（課金やクォータを消費するため）。
