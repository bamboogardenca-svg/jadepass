package app.jadepass.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class AudioClipCatalogTest {
    private val sampleEntries = listOf(
        AudioClipEntry(langTag = "zh-HK", text = "凍檸茶，唔該", fileName = "yue_ep01_tea.ogg"),
        AudioClipEntry(langTag = "zh-CN", text = "一杯冰柠檬茶，谢谢", fileName = "cmn_ep01_tea.ogg"),
        AudioClipEntry(langTag = "zh-HK", text = "你", fileName = "yue_l0_nei5.ogg"),
        AudioClipEntry(langTag = "zh-HK", text = "bad", fileName = "../escape.ogg"),
        AudioClipEntry(langTag = "zh-HK", text = "wrongext", fileName = "clip.mp3")
    )

    @Test
    fun resolvesExactClipWhenPresent() {
        val catalog = AudioClipCatalog(sampleEntries, setOf("yue_ep01_tea.ogg", "cmn_ep01_tea.ogg"))
        assertEquals("audio/yue_ep01_tea.ogg", catalog.resolveAssetPath("zh-HK", "凍檸茶，唔該"))
        assertEquals("audio/yue_ep01_tea.ogg", catalog.resolveAssetPath("yue-HK", "  凍檸茶，唔該  "))
        assertEquals("audio/cmn_ep01_tea.ogg", catalog.resolveAssetPath("zh-CN", "一杯冰柠檬茶，谢谢"))
        assertEquals("audio/cmn_ep01_tea.ogg", catalog.resolveAssetPath("cmn-Hans", "一杯冰柠檬茶，谢谢"))
    }

    @Test
    fun neverCrossReadsCantoneseAndMandarin() {
        val catalog = AudioClipCatalog(sampleEntries, setOf("yue_ep01_tea.ogg", "cmn_ep01_tea.ogg"))
        assertNull(catalog.resolveAssetPath("zh-CN", "凍檸茶，唔該"))
        assertNull(catalog.resolveAssetPath("zh-HK", "一杯冰柠檬茶，谢谢"))
        assertNull(catalog.resolveAssetPath("en-US", "凍檸茶，唔該"))
    }

    @Test
    fun returnsNullWhenFileMissingOrUnsafe() {
        val catalog = AudioClipCatalog(sampleEntries, setOf("yue_ep01_tea.ogg", "clip.mp3"))
        assertNull(catalog.resolveAssetPath("zh-HK", "你"))
        assertNull(catalog.resolveAssetPath("zh-HK", "bad"))
        assertNull(catalog.resolveAssetPath("zh-HK", "wrongext"))
    }

    @Test
    fun separatesTaiwanMandarinBucketAndRespectsThreeTierPrecedence() {
        val entries = listOf(
            AudioClipEntry(clipId = "legacy_hello", langTag = "zh-CN", text = "你好", fileName = "cn_legacy.ogg"),
            AudioClipEntry(clipId = "bj_hello", langTag = "zh-CN", text = "你好", fileName = "bj_host.ogg", speakerId = "B1_auntie_zhang"),
            AudioClipEntry(clipId = "tw_hello", langTag = "zh-TW", text = "你好", fileName = "tw_host.ogg", speakerId = "T1_xiao_lin"),
            AudioClipEntry(clipId = "tw_override", langTag = "zh-TW", text = "土豆", fileName = "tw_tudou.ogg", speakerId = "T1_xiao_lin"),
            AudioClipEntry(clipId = "cn_tudou", langTag = "zh-CN", text = "土豆", fileName = "cn_tudou.ogg", speakerId = "B1_auntie_zhang")
        )
        val files = setOf("cn_legacy.ogg", "bj_host.ogg", "tw_host.ogg", "tw_tudou.ogg", "cn_tudou.ogg")
        val catalog = AudioClipCatalog(entries, files)

        // Bucket classification checks
        assertEquals("yue", AudioLocale.strictBucket("zh-HK"))
        assertEquals("cmn-tw", AudioLocale.strictBucket("zh-TW"))
        assertEquals("cmn-tw", AudioLocale.strictBucket("zh-Hant-TW"))
        assertEquals("cmn", AudioLocale.strictBucket("zh-CN"))

        // Tier 1: exact clipId beats speakerId & legacy text
        assertEquals("audio/tw_tudou.ogg", catalog.resolveAssetPath("zh-CN", "土豆", clipId = "tw_override"))
        // Tier 2: (bucket, speakerId, text) prevents regional host collision
        assertEquals("audio/bj_host.ogg", catalog.resolveAssetPath("zh-CN", "你好", speakerId = "B1_auntie_zhang"))
        assertEquals("audio/tw_host.ogg", catalog.resolveAssetPath("zh-TW", "你好", speakerId = "T1_xiao_lin"))
        // Tier 3: legacy (bucket, text) fallback
        assertEquals("audio/cn_legacy.ogg", catalog.resolveAssetPath("zh-CN", "你好"))
    }
}
