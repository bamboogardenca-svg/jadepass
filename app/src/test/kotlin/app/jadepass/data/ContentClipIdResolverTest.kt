package app.jadepass.data

import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

/**
 * B2.2 resolver guard: every active content clip must resolve through its explicit manifest
 * `clipId` to a real bundled `.ogg` asset (no null / text-only fallback), and all 312 manifest
 * clip IDs must be accounted for by explicit active-content references, the documented
 * `rev_mgoi_cmn` alias, and the 4 legacy Line-1 onboarding text-resolved clips.
 */
class ContentClipIdResolverTest {

    private data class ManifestClip(
        val id: String,
        val file: String,
        val lang: String,
        val text: String,
        val speakerId: String?
    )

    private data class ClipRef(
        val source: String,
        val clipId: String,
        val langTag: String,
        val text: String
    )

    private val audioDir: File by lazy { locateAudioDir() }
    private val manifestById: Map<String, ManifestClip> by lazy { loadManifest() }
    private val manifestClipCount: Int by lazy { loadManifestClipCount() }
    private val availableFiles: Set<String> by lazy {
        audioDir.listFiles { f -> f.isFile && f.extension == "ogg" }
            ?.map { it.name }
            ?.toSet()
            .orEmpty()
    }
    private val catalog: AudioClipCatalog by lazy {
        AudioClipCatalog(
            entries = manifestById.values.map { clip ->
                AudioClipEntry(
                    clipId = clip.id,
                    langTag = clip.lang,
                    text = clip.text,
                    fileName = clip.file,
                    speakerId = clip.speakerId
                )
            },
            availableFiles = availableFiles
        )
    }

    private val legacyOnboardingIds = setOf(
        "ep01_tea_cmn",
        "ep01_tea_yue",
        "ep01_waiter_cmn",
        "ep01_waiter_yue"
    )
    private val aliasClipIds = setOf("rev_mgoi_cmn")

    @Test
    fun manifestAndBundledAssetsKeepCanonicalCounts() {
        assertEquals(312, manifestClipCount)
        assertEquals(312, manifestById.size)
        // Canonical release totals: 312 clip IDs map to 286 unique bundled .ogg files.
        assertEquals(286, availableFiles.size)

        manifestById.values.forEach { clip ->
            assertTrue("blank clip id", clip.id.isNotBlank())
            assertTrue("${clip.id} file is not .ogg: ${clip.file}", clip.file.endsWith(".ogg"))
            assertTrue("${clip.id} file missing from manifest file set: ${clip.file}", availableFiles.contains(clip.file))
            assertTrue("${clip.id} file missing on disk: ${clip.file}", File(audioDir, clip.file).isFile)
        }
        // Every bundled .ogg file must be referenced by at least one manifest clip ID.
        val referencedFiles = manifestById.values.map { it.file }.toSet()
        assertEquals(availableFiles, referencedFiles)
    }

    @Test
    fun everyActiveContentClipResolvesByExplicitClipIdWithoutTextFallback() {
        val refs = activeContentRefs()
        val referencedIds = refs.map { it.clipId }.toSet()

        // All active content clip IDs: 96 episode turns + 64 story clips + 78 review sides
        // + 61 share clips (incl. 6 third arms) + 8 l0 Sound Lab prompt clips = 307.
        assertEquals(307, referencedIds.size)
        assertEquals(setOf("rev_mgoi_cmn"), aliasClipIds - referencedIds)
        assertEquals(manifestById.keys, referencedIds + legacyOnboardingIds + aliasClipIds)

        refs.forEach { ref ->
            val clip = manifestById[ref.clipId]
            assertNotNull("${ref.source}: clipId '${ref.clipId}' missing from audio_manifest.json", clip)
            clip!!
            assertEquals(
                "${ref.source}: clipId '${ref.clipId}' must resolve via explicit clipId",
                "audio/${clip.file}",
                catalog.resolveAssetPath(ref.langTag, ref.text, clipId = ref.clipId)
            )
            // Probe: arbitrary non-matching text must still resolve through the explicit clipId.
            assertEquals(
                "${ref.source}: clipId '${ref.clipId}' fell back to text lookup",
                "audio/${clip.file}",
                catalog.resolveAssetPath(ref.langTag, "__text_only_fallback_probe__", clipId = ref.clipId)
            )
            assertNull(
                "${ref.source}: probe text alone must not resolve (would mask missing clipId)",
                catalog.resolveAssetPath(ref.langTag, "__text_only_fallback_probe__", clipId = null)
            )
            assertTrue("${ref.source}: asset missing on disk ${clip.file}", File(audioDir, clip.file).isFile)
            assertTrue("${ref.source}: asset missing from assets dir ${clip.file}", availableFiles.contains(clip.file))
        }
    }

    @Test
    fun revMgoiCmnIsDocumentedAliasOfScGzThanksCmn() {
        val alias = manifestById["rev_mgoi_cmn"]
        val canonical = manifestById["sc_gz_thanks_cmn"]
        assertNotNull("rev_mgoi_cmn alias missing from manifest", alias)
        assertNotNull("sc_gz_thanks_cmn canonical clip missing from manifest", canonical)
        alias!!
        canonical!!

        assertEquals("cmn_rev_mgoi_cmn.ogg", alias.file)
        assertEquals(canonical.file, alias.file)
        assertEquals(canonical.lang, alias.lang)
        assertEquals(canonical.text, alias.text)
        assertTrue(File(audioDir, alias.file).isFile)

        assertEquals(
            "audio/${alias.file}",
            catalog.resolveAssetPath("zh-CN", "谢谢", clipId = "rev_mgoi_cmn")
        )
        assertEquals(
            "audio/${canonical.file}",
            catalog.resolveAssetPath("zh-CN", "谢谢", clipId = "sc_gz_thanks_cmn")
        )

        val referencedIds = activeContentRefs().map { it.clipId }.toSet()
        assertTrue("sc_gz_thanks_cmn must be referenced by active share content", referencedIds.contains("sc_gz_thanks_cmn"))
        assertFalse("rev_mgoi_cmn must not be faked as an active content reference", referencedIds.contains("rev_mgoi_cmn"))

        // The Line-1 rev_mgoi card's Mandarin side uses the bundled 麻烦你 clip, not the alias.
        val revMgoi = SeedContent.reviewCards.first { it.cardKey == "rev_mgoi" }
        assertEquals("rev_mgoi_mafanni_cmn", revMgoi.mando.clipId)
        val mafanni = manifestById.getValue("rev_mgoi_mafanni_cmn")
        assertTrue(File(audioDir, mafanni.file).isFile)
        assertEquals(
            "audio/${mafanni.file}",
            catalog.resolveAssetPath("zh-CN", mafanni.text, clipId = "rev_mgoi_mafanni_cmn")
        )
    }

    @Test
    fun legacyEp01OnboardingClipsResolveByTextAndAreNotContentClipIds() {
        val referencedIds = activeContentRefs().map { it.clipId }.toSet()
        legacyOnboardingIds.forEach { id ->
            val clip = manifestById[id]
            assertNotNull("legacy onboarding clip '$id' missing from manifest", clip)
            clip!!
            assertFalse("legacy onboarding clip '$id' should not be a ChatEpisode/story/card clipId", referencedIds.contains(id))
            assertTrue("legacy onboarding file missing: ${clip.file}", File(audioDir, clip.file).isFile)
            // OnboardingScreen / JadePassViewModel play these four by literal text (bucket+text).
            assertEquals(
                "audio/${clip.file}",
                catalog.resolveAssetPath(clip.lang, clip.text)
            )
        }
    }

    @Test
    fun soundLabOptionsUseExplicitPromptClipsAndNoLegacySlOptFallback() {
        val expectedByDrill = mapOf(
            "c_check_baat" to "l0_baat3",
            "c_check_sik" to "l0_sik6",
            "c_pinjam" to "l0_dip2",
            "c_nl" to "l0_nei5",
            "m_sandhi_33" to "l0_nihao",
            "m_sandhi_bu" to "l0_bushi",
            "m_sandhi_yi" to "l0_yibei",
            "m_half3" to "l0_beijing"
        )
        val drills = SeedContent.soundDrillsCanto + SeedContent.soundDrillsMando
        assertEquals(8, drills.size)
        assertEquals(16, drills.sumOf { it.options.size })
        drills.forEach { drill ->
            val expectedClip = expectedByDrill.getValue(drill.drillId)
            drill.options.forEach { opt ->
                assertEquals(expectedClip, opt.clipId)
                assertTrue("${opt.id} must not use a sl_* fallback", !opt.clipId.startsWith("sl_"))
                val clip = manifestById.getValue(opt.clipId)
                assertEquals(
                    "audio/${clip.file}",
                    catalog.resolveAssetPath(drill.langTag, opt.ttsText ?: opt.hanzi, clipId = opt.clipId)
                )
                assertTrue(File(audioDir, clip.file).isFile)
            }
        }

        val soundLabSrc = locateSourceFile("app/jadepass/ui/screens/SoundLabScreen.kt").readText(Charsets.UTF_8)
        assertFalse("SoundLabScreen must not contain the old sl_opt_* fallback", soundLabSrc.contains("sl_opt_"))
        assertTrue("SoundLabScreen must pass opt.clipId to playback", soundLabSrc.contains("opt.clipId"))
    }

    private fun activeContentRefs(): List<ClipRef> {
        val refs = mutableListOf<ClipRef>()

        // 24 active ChatEpisodes (all 5 lines); ep_01 is onboarding (no ChatEpisode).
        val episodes = ContentRegistry.activeEpisodes
        assertEquals(24, episodes.size)
        episodes.forEach { ep ->
            listOf(ep.canto, ep.mando).forEach { data ->
                val lang = data.langTag
                val turn1 = data.turn1ClipId
                val turn2 = data.turn2ClipId
                assertNotNull("${ep.episodeId}.$lang turn1ClipId missing", turn1)
                assertNotNull("${ep.episodeId}.$lang turn2ClipId missing", turn2)
                refs += ClipRef("${ep.episodeId}.$lang.turn1", turn1!!, lang, data.turn1Tts)
                refs += ClipRef("${ep.episodeId}.$lang.turn2", turn2!!, lang, data.turn2Tts)

                val bridge1 = data.bridgeTurn1ClipId
                val bridge2 = data.bridgeTurn2ClipId
                assertNotNull("${ep.episodeId}.$lang bridgeTurn1ClipId missing", bridge1)
                assertNotNull("${ep.episodeId}.$lang bridgeTurn2ClipId missing", bridge2)
                refs += ClipRef("${ep.episodeId}.$lang.bridge1", bridge1!!, data.bridgeTurn1.langTag, data.bridgeTurn1.text)
                refs += ClipRef("${ep.episodeId}.$lang.bridge2", bridge2!!, data.bridgeTurn2.langTag, data.bridgeTurn2.text)
            }
        }

        // 11 active Pocket Cinema stories (3 Line-1 + 8 Lines 2-5).
        val stories = ContentRegistry.activeStories
        assertEquals(11, stories.size)
        stories.forEach { story ->
            story.paragraphs.forEach { p ->
                val canto = p.cantoClipId
                val mando = p.mandoClipId
                assertNotNull("${story.storyId}.${p.paragraphId} cantoClipId missing", canto)
                assertNotNull("${story.storyId}.${p.paragraphId} mandoClipId missing", mando)
                refs += ClipRef("${story.storyId}.${p.paragraphId}.canto", canto!!, "zh-HK", p.cantoTts)
                refs += ClipRef("${story.storyId}.${p.paragraphId}.mando", mando!!, p.mandoLangTag, p.mandoTts)
            }
        }

        // 39 active review cards = 78 sides.
        val reviewCards = ContentRegistry.activeReviewCards
        assertEquals(39, reviewCards.size)
        reviewCards.forEach { card ->
            listOf(card.canto, card.mando).forEach { side ->
                val clipId = side.clipId
                assertNotNull("review ${card.cardKey}.${side.langTag} clipId missing", clipId)
                refs += ClipRef("review.${card.cardKey}.${side.langTag}", clipId!!, side.langTag, side.ttsText)
            }
        }

        // 28 active share cards (Line 4 tri-bridge cards add a 3rd clip arm).
        val shareCards = ContentRegistry.activeShareCards
        assertEquals(28, shareCards.size)
        shareCards.forEachIndexed { idx, card ->
            val canto = card.cantoClipId
            val mando = card.mandoClipId
            assertNotNull("share[$idx] cantoClipId missing", canto)
            assertNotNull("share[$idx] mandoClipId missing", mando)
            refs += ClipRef("share[$idx].canto", canto!!, "zh-HK", card.cantoText)
            refs += ClipRef("share[$idx].mando", mando!!, card.mandoLangTag, card.mandoTextSc)
            if (card.isTriBridge) {
                val third = card.thirdClipId
                assertNotNull("share[$idx] tri-bridge thirdClipId missing", third)
                refs += ClipRef("share[$idx].third", third!!, card.thirdLangTag ?: "zh-TW", card.thirdText ?: "")
            } else {
                assertNull("share[$idx] unexpected thirdClipId", card.thirdClipId)
            }
        }

        // 8 drills x 2 options = 16 options, all sharing the `l0_*` prompt clip per drill.
        val drills = SeedContent.soundDrillsCanto + SeedContent.soundDrillsMando
        drills.forEach { drill ->
            assertEquals(2, drill.options.size)
            drill.options.forEach { opt ->
                assertTrue("${drill.drillId}.${opt.id} clipId blank", opt.clipId.isNotBlank())
                refs += ClipRef("soundlab.${drill.drillId}.${opt.id}", opt.clipId, drill.langTag, opt.ttsText ?: opt.hanzi)
            }
        }
        return refs
    }

    private fun loadManifest(): Map<String, ManifestClip> {
        val root = JSONObject(File(audioDir, "audio_manifest.json").readText(Charsets.UTF_8))
        val clips = root.getJSONArray("clips")
        val result = LinkedHashMap<String, ManifestClip>()
        for (i in 0 until clips.length()) {
            val obj = clips.getJSONObject(i)
            val id = obj.optString("id")
            val lang = obj.optString("lang")
            val text = obj.optString("text")
            val file = obj.optString("file")
            val speakerRaw = obj.opt("speaker_id")
            val speakerId = if (speakerRaw == null || speakerRaw == JSONObject.NULL) null else speakerRaw.toString().ifBlank { null }
            require(id.isNotBlank() && lang.isNotBlank() && text.isNotBlank() && file.isNotBlank()) {
                "Malformed manifest clip at index $i: id='$id' lang='$lang' file='$file'"
            }
            require(!result.containsKey(id)) { "Duplicate manifest clip id '$id'" }
            result[id] = ManifestClip(id = id, file = file, lang = lang, text = text, speakerId = speakerId)
        }
        return result
    }

    private fun loadManifestClipCount(): Int {
        val root = JSONObject(File(audioDir, "audio_manifest.json").readText(Charsets.UTF_8))
        return root.getJSONArray("clips").length()
    }

    private fun locateAudioDir(): File {
        var dir: File? = File(System.getProperty("user.dir") ?: ".").absoluteFile
        val candidates = mutableListOf<File>()
        while (dir != null) {
            candidates += File(dir, "app/src/main/assets/audio")
            candidates += File(dir, "src/main/assets/audio")
            dir = dir.parentFile
        }
        return candidates.firstOrNull { File(it, "audio_manifest.json").isFile }
            ?: error("Could not locate assets/audio/audio_manifest.json from ${System.getProperty("user.dir")}")
    }

    private fun locateSourceFile(relativeToMainKotlin: String): File {
        var dir: File? = File(System.getProperty("user.dir") ?: ".").absoluteFile
        val candidates = mutableListOf<File>()
        while (dir != null) {
            candidates += File(dir, "app/src/main/kotlin/$relativeToMainKotlin")
            candidates += File(dir, "src/main/kotlin/$relativeToMainKotlin")
            dir = dir.parentFile
        }
        return candidates.firstOrNull { it.isFile }
            ?: error("Could not locate $relativeToMainKotlin from ${System.getProperty("user.dir")}")
    }
}
