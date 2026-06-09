# enfance Writing Assist

[English README](./README.md)

**enfance Writing Assist** は、スマートフォン上だけで文章をリライトできる Android アプリです。クラウドに文章を送らず、端末内の AI で処理します。

プリセット（校正・メール・要約など）を選ぶか、自由に指示を書いて実行できます。初回に AI モデルをダウンロードすれば、以降はオフラインでも利用できます。

リポジトリ: [github.com/enfance-prog/writing-assist](https://github.com/enfance-prog/writing-assist)

## できること

- 日本語・英語の誤字脱字修正や文章の整え
- 箇条書き要約・議事録形式への整形
- 日本語メール、自然な英語メールの下書き
- 翻訳、SNS向け短文、カスタム文体への変更
- 他アプリで選択したテキストを送って、結果を貼り戻し

リライト処理は **すべて端末内** で行われます。文章がサーバーに送信されることはありません。

## 動作環境

| 項目 | 目安 |
|------|------|
| Android | 12 以降 |
| メモリ | 6 GB 以上（大きいモデルは 8 GB 以上推奨） |
| ストレージ | AI モデル用に 3〜6 GB 程度の空き（初回のみ） |
| ネットワーク | 初回のモデルダウンロード時のみ（Wi-Fi 推奨） |

## アプリのインストール

### 方法 A — 配布 APK を入れる（いちばん簡単）

[GitHub Releases](https://github.com/enfance-prog/writing-assist/releases) に APK が公開されている場合、端末にダウンロードして開いてください。未知のソースからのインストールを許可する必要がある場合があります。

### 方法 B — ソースからビルド（開発者向け）

1. [Android Studio](https://developer.android.com/studio) をインストール
2. このリポジトリをクローン
3. Android Studio でプロジェクトを開く
4. USB デバッグを有効にした端末を接続
5. **Run ▶ app** を実行

```bash
git clone https://github.com/enfance-prog/writing-assist.git
cd writing-assist
# Android Studio で開く、または:
./gradlew assembleDebug
```

デバッグ APK は `app/build/outputs/apk/debug/app-debug.apk` に生成されます。

## AI モデルのセットアップ（初回）

初回起動時に AI モデルのダウンロード画面が表示されます。

| モデル | サイズ | 向いている端末 |
|--------|--------|----------------|
| **Gemma 4 E2B**（推奨） | 約 2.6 GB | 多くの端末、速度重視 |
| **Gemma 4 E4B**（オプション） | 約 3.7 GB | 高精度、メモリに余裕がある端末 |

1. 推奨の **E2B** で「ダウンロードして設定」をタップ
2. 完了まで待つ（Wi-Fi 推奨）
3. メイン画面が表示されれば準備完了

あとから **モデル設定** で E4B に切り替えられます。

### パソコンからモデルを入れる（任意）

すでに `.litertlm` ファイルがある場合、[ADB](https://developer.android.com/tools/adb) で端末にコピーできます。

```bash
adb install -r app/build/outputs/apk/debug/app-debug.apk

adb push gemma-4-E2B-it.litertlm /data/local/tmp/
adb shell run-as com.enfance.mushroomai mkdir -p files/models
adb shell run-as com.enfance.mushroomai cp /data/local/tmp/gemma-4-E2B-it.litertlm files/models/
```

E4B も使う場合は `gemma-4-E4B-it.litertlm` も同様に配置してください。

モデルファイルは容量が大きいため、**この Git リポジトリには含めていません**。

## 使い方

### アプリから直接使う

1. **enfance Writing Assist** を開く
2. 入力欄にテキストを入力または貼り付け
3. プリセット（例: **校正**、**メール(英)**）をタップ、またはカスタム指示を入力
4. **AIでリライト** をタップ
5. 結果をコピー・共有・編集

### 他のアプリから使う（おすすめ）

1. メモ帳やブラウザなどで、直したい文を **長押しして選択**（確定した文字列を選んでください）
2. **共有** または **テキスト処理** メニューを開く
3. **enfance Writing Assist** を選択
4. プリセットでリライト
5. **選択テキストを置換** で元のアプリに結果を戻す（対応している場合）

## プリセット一覧（例）

| プリセット | 用途 |
|-----------|------|
| 校正 | 誤字脱字・読みやすさの改善 |
| 箇条書き | 見出し＋最大5項目の箇条書き＋詳細 |
| メール(日) / メール(英) | 丁寧で返信しやすいメール文 |
| 英語化 / 日本語化 | 自然な翻訳 |
| 要約・カジュアル・SNS投稿・議事録・タイトル案 | よくある用途 |

細かい要望は **カスタムプロンプト** に書いてください（例:「関西弁にして」）。

## モデル設定

画面上部の **モデル設定** から変更できます。

- **CPU**（初期設定）— 多くの端末で安定して動作
- **GPU** — 対応端末のみ高速化
- E2B / E4B の切り替え（両方インストール済みの場合）

## プライバシーについて

- 文章は端末内のモデルで処理されます
- アカウント登録は不要です
- ネットワークは主に初回のモデルダウンロード時に使用します

## ライセンス

[MIT License](./LICENSE) の下で公開しています。

## 謝辞

- Google [Gemma](https://ai.google.dev/gemma)
- オンデバイス推論 [LiteRT-LM](https://ai.google.dev/edge/litert-lm)
- モデル配布: [Hugging Face litert-community](https://huggingface.co/litert-community)
