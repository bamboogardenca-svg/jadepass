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
}
