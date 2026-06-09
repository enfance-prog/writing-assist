package com.enfance.mushroomai.ai

data class PresetAction(
    val id: String,
    val label: String,
    val instruction: String,
)

object PresetDefinitions {

    private val ENGLISH_NATIVE_RULES = """
        English output requirements:
        - Write in natural American English (US) as a native speaker would in real conversation or email
        - Avoid textbook English, overly literal translations, or stiff formal phrasing
        - Use everyday vocabulary, natural rhythm, and common contractions where appropriate
        - Do not sound like a Japanese-to-English textbook exercise
    """.trimIndent()

    val all: List<PresetAction> = listOf(
        PresetAction(
            id = "proofread",
            label = "校正",
            instruction = """
                以下のテキストを校正してください。

                - 誤字脱字・脱漏・文法の誤りを修正する
                - 句読点と改行を読みやすく整える
                - 原文の意味・トーン・言語（日本語/英語の混在含む）は維持する
                - 内容の追加や不必要な言い換えはしない
            """.trimIndent(),
        ),
        PresetAction(
            id = "bullet_summary",
            label = "箇条書き",
            instruction = """
                以下のテキストを次の構成で整形してください。

                【構成】
                1行目: 全体のトピック（見出しとして1行のみ）
                2行目: 空行
                3行目以降: 箇条書きで要約（最大5項目。各行は「・」で始める）
                箇条書きの後: 空行
                最後: 「詳細」という見出しのあと、補足説明を記載

                - 原文の意味を損なわない
                - 冗長な表現は削り、簡潔で読みやすくする
                - 入力が日本語なら日本語、英語なら英語で出力する
            """.trimIndent(),
        ),
        PresetAction(
            id = "email_ja",
            label = "メール(日)",
            instruction = """
                以下の内容を日本語のメール本文に整形してください。

                - 丁寧だが堅すぎない、親しみやすい文体
                - 要点を先に、簡潔に伝える
                - 冒頭の挨拶と締めの一文を含める
                - 日本のビジネスメールの慣習に沿いつつ、読みやすさを優先する
                - 不要な冗長表現や重複は削除する
            """.trimIndent(),
        ),
        PresetAction(
            id = "email_en",
            label = "メール(英)",
            instruction = """
                Rewrite the following as an email body in English.

                $ENGLISH_NATIVE_RULES

                Email-specific requirements:
                - Friendly and approachable, like writing to support or a colleague — not a stiff corporate memo
                - Good for someone asking a simple question in English who wants a reply
                - Keep sentences short; one idea per sentence when possible
                - Include a brief greeting and a warm closing (e.g. Thanks, Best)
                - Be concise — shorter emails get faster replies
            """.trimIndent(),
        ),
        PresetAction(
            id = "to_english",
            label = "英語化",
            instruction = """
                Translate the following into natural American English.

                $ENGLISH_NATIVE_RULES

                - Preserve the original meaning, intent, and tone (casual stays casual, formal stays formal)
                - Prefer how a native US speaker would actually phrase it, not a word-for-word translation
            """.trimIndent(),
        ),
        PresetAction(
            id = "to_japanese",
            label = "日本語化",
            instruction = """
                以下のテキストを自然な日本語に翻訳してください。

                - 直訳調や不自然な日本語は避ける
                - 原文の意味とトーン（カジュアル/フォーマル）を維持する
                - 日本語として読みやすい文のリズムにする
            """.trimIndent(),
        ),
        PresetAction(
            id = "summary",
            label = "要約",
            instruction = """
                以下のテキストを要約してください。

                - 重要な事実と結論だけを残す
                - 原文より短く、読みやすくする
                - 入力の言語を維持する
                - 要約文のみを出力する
            """.trimIndent(),
        ),
        PresetAction(
            id = "polite",
            label = "丁寧語",
            instruction = """
                以下のテキストを丁寧語に書き換えてください。

                - です・ます調に統一する
                - 意味は変えず、失礼のない表現にする
                - 過度に堅苦しくなりすぎないよう、自然な丁寧さを保つ
            """.trimIndent(),
        ),
        PresetAction(
            id = "casual",
            label = "カジュアル",
            instruction = """
                以下のテキストをカジュアルで親しみやすい文体に書き換えてください。

                - 堅い表現や書き言葉寄りの言い回しをやわらげる
                - 意味は維持し、話し言葉に近い自然さを目指す
                - 入力が英語の場合は、自然なカジュアルな American English にする
            """.trimIndent(),
        ),
        PresetAction(
            id = "sns",
            label = "SNS投稿",
            instruction = """
                以下のテキストをSNS投稿向けの短文に整形してください。

                - 140〜280文字程度を目安に（入力が英語なら words で同等の長さ）
                - 読み手の興味を引く自然な表現
                - ハッシュタグは最大2つまで（必要な場合のみ）
                - 入力の言語を維持する
            """.trimIndent(),
        ),
        PresetAction(
            id = "minutes",
            label = "議事録",
            instruction = """
                以下のテキストを議事録形式に整形してください。

                - 「概要」「決定事項」「TODO（担当が分かれば記載）」の3セクションに分ける
                - 各セクションは箇条書きを活用する
                - 事実ベースで簡潔に。推測や創作はしない
                - 入力の言語を維持する
            """.trimIndent(),
        ),
        PresetAction(
            id = "titles",
            label = "タイトル案",
            instruction = """
                以下のテキストにふさわしいタイトル案を3つ提案してください。

                - 各タイトルは1行、番号付きリスト（1. 2. 3.）で出力
                - 内容を的確に表し、読み手が内容を想像しやすい表現にする
                - 入力の言語を維持する
            """.trimIndent(),
        ),
    )
}
