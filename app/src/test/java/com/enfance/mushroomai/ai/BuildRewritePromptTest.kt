package com.enfance.mushroomai.ai

import org.junit.Assert.assertTrue
import org.junit.Test

class BuildRewritePromptTest {

    @Test
    fun buildRewritePrompt_includesAllInputLines() {
        val input = "1行目\n2行目\n3行目"
        val prompt = GemmaEngineHolder.buildRewritePrompt("校正してください", input)

        assertTrue(prompt.contains("1行目\n2行目\n3行目"))
        assertTrue(prompt.contains("<input>"))
        assertTrue(prompt.contains("</input>"))
    }
}
