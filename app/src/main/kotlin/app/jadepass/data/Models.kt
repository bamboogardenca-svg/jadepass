package app.jadepass.data

import androidx.compose.runtime.Immutable

enum class StudyTrack { CANTO, MANDO, BRIDGE }

enum class ScriptProfile(val localeTag: String, val label: String) {
    HK_TRAD("zh-Hant-HK", "HK Trad"),
    CN_SIMP("zh-Hans-CN", "CN Simp"),
    TW_TRAD("zh-Hant-TW", "TW Trad")
}

enum class RubyDisplayMode(val label: String) {
    ALWAYS("Always"),
    FSRS_FADE("FSRS Fade"),
    HIDDEN("Hidden")
}

enum class ToneDisplayMode(val label: String) {
    OFF("Off"),
    COLOR("Color"),
    CVD_SAFE("CVD-Safe")
}

enum class ThemeMode(val label: String) {
    NIGHT_MARKET("Night Market"),
    PAPER_TEA("Paper Tea")
}

enum class AcousticTone {
    HIGH,   // 55 (Mando T1, Canto T1 / checked 1)
    RISE,   // 35 / 25 / 23 (Mando T2, Canto T2 / T5)
    MID,    // 33 (Canto T3 / checked 3)
    LOW,    // 21(4) / 22 (Mando T3, Canto T4 / T6)
    FALL,   // 51 (Mando T4)
    NEUTRAL // Neutral tone (轻声)
}

@Immutable
data class DisplaySettings(
    val themeMode: ThemeMode = ThemeMode.NIGHT_MARKET,
    val rubyMode: RubyDisplayMode = RubyDisplayMode.ALWAYS,
    val toneMode: ToneDisplayMode = ToneDisplayMode.OFF,
    val script: ScriptProfile = ScriptProfile.HK_TRAD,
    val slowAudio: Boolean = false,
    val quietMode: Boolean = false
)

@Immutable
data class RubySyllable(
    val hanziHk: String,
    val hanziTw: String = hanziHk,
    val hanziSc: String = hanziHk,
    val citationReading: String,
    val surfaceReading: String = citationReading,
    val tone: AcousticTone,
    val isMasteredDemo: Boolean = false,
    val isCheckedTone: Boolean = false
) {
    fun resolveHanzi(script: ScriptProfile): String = when (script) {
        ScriptProfile.HK_TRAD -> hanziHk
        ScriptProfile.TW_TRAD -> hanziTw
        ScriptProfile.CN_SIMP -> hanziSc
    }
}

@Immutable
data class WordGroup(
    val entryUid: String? = null, // immutable key (NEVER romanization!)
    val syllables: List<RubySyllable>,
    val trailingPunctuation: String? = null
)

@Immutable
data class CharacterXRay(
    val classification: String,
    val leftComponent: String,
    val leftRole: String,
    val rightComponent: String,
    val rightRole: String,
    val soundFamily: List<String>,
    val deepNote: String
)

@Immutable
data class WordEntry(
    val entryUid: String,
    val hk: String,
    val tw: String,
    val sc: String,
    val mandarinEquivHk: String? = null,
    val mandarinEquivSc: String? = null,
    val jyutping: String,
    val pinyin: String,
    val english: String,
    val pos: String,
    val note: String,
    val bridgeShift: String? = null,
    val xray: CharacterXRay? = null
) {
    fun resolveText(script: ScriptProfile): String = when (script) {
        ScriptProfile.HK_TRAD -> hk
        ScriptProfile.TW_TRAD -> tw
        ScriptProfile.CN_SIMP -> sc
    }

    fun resolveEquiv(script: ScriptProfile): String? = when (script) {
        ScriptProfile.CN_SIMP -> mandarinEquivSc ?: mandarinEquivHk
        else -> mandarinEquivHk ?: mandarinEquivSc
    }
}

@Immutable
data class ChatReplyOption(
    val id: String,
    val textHk: String,
    val textSc: String,
    val reading: String,
    val ttsText: String,
    val english: String,
    val isCorrect: Boolean,
    val feedbackOrHint: String
) {
    fun resolveText(script: ScriptProfile): String =
        if (script == ScriptProfile.CN_SIMP) textSc else textHk
}

@Immutable
data class BridgePreview(
    val text: String,
    val reading: String,
    val shiftSummary: String,
    val langTag: String
)

@Immutable
data class ChatLessonData(
    val langTag: String,
    val turn1Groups: List<WordGroup>,
    val turn1Tts: String,
    val turn1Reading: String,
    val turn1English: String = "",
    val turn1Options: List<ChatReplyOption>,
    val turn2Groups: List<WordGroup>,
    val turn2Tts: String,
    val turn2Reading: String,
    val turn2English: String = "",
    val turn2Options: List<ChatReplyOption>,
    val bridgeTurn1: BridgePreview,
    val bridgeTurn2: BridgePreview
)

@Immutable
data class ChatHistoryItem(
    val isOutgoing: Boolean,
    val text: String = "",
    val reading: String = "",
    val ttsText: String = "",
    val langTag: String = "zh-HK",
    val note: String = ""
)

@Immutable
data class ReviewCardSide(
    val langTag: String,
    val readingLabel: String,
    val ttsText: String,
    val groups: List<WordGroup>
)

@Immutable
data class ReviewCardItem(
    val cardKey: String,
    val entryUid: String,
    val tag: String,
    val canto: ReviewCardSide,
    val mando: ReviewCardSide,
    val english: String,
    val nuanceCanto: String,
    val nuanceMando: String,
    val bridgeToMando: String,
    val bridgeToCanto: String
)

@Immutable
data class BridgeSharePayload(
    val lineLabel: String,
    val cantoText: String,
    val cantoReading: String,
    val mandoTextSc: String,
    val mandoTextHant: String,
    val mandoReading: String,
    val shifts: List<String>,
    val gloss: String
) {
    fun resolveMando(script: ScriptProfile): String =
        if (script == ScriptProfile.CN_SIMP) mandoTextSc else mandoTextHant
}

@Immutable
data class RailStation(
    val num: String,
    val episodeId: String,
    val title: String,
    val zhLabel: String,
    val meta: String,
    val isDone: Boolean = false,
    val isActive: Boolean = false,
    val isLocked: Boolean = false
)

@Immutable
data class ChatEpisode(
    val episodeId: String,
    val num: String,
    val title: String,
    val zhLabel: String,
    val sceneHeader: String,
    val senderName: String,
    val stampLabel: String,
    val canto: ChatLessonData,
    val mando: ChatLessonData
)

@Immutable
data class SoundDrillOption(
    val id: String,
    val hanzi: String,
    val reading: String,
    val toneTag: String,
    val gloss: String,
    val isCorrect: Boolean
)

@Immutable
data class SoundDrill(
    val drillId: String,
    val category: String,
    val langTag: String,
    val promptText: String,
    val promptTts: String,
    val tip: String,
    val options: List<SoundDrillOption>
)

@Immutable
data class PassportStamp(
    val stampId: String,
    val episodeId: String,
    val label: String,
    val zhGlyph: String,
    val unlocked: Boolean
)

enum class StoryLevel(val label: String) {
    ALL("All"),
    L1("L1"),
    L2("L2"),
    L3("L3")
}

@Immutable
data class StoryParagraph(
    val paragraphId: String,
    val speaker: String? = null,
    val cantoGroups: List<WordGroup>,
    val cantoTts: String,
    val mandoGroups: List<WordGroup>,
    val mandoTts: String,
    val english: String,
    val bridgeNote: String
)

@Immutable
data class PocketStory(
    val storyId: String,
    val level: StoryLevel,
    val genre: String,
    val titleEn: String,
    val titleZh: String,
    val setting: String,
    val readTimeMin: Int,
    val hook: String,
    val paragraphs: List<StoryParagraph>
)

@Immutable
data class XRayLabItem(
    val charId: String,
    val glyphHk: String,
    val glyphSc: String = glyphHk,
    val jyutping: String,
    val pinyin: String,
    val meaning: String,
    val classification: String,
    val isRealEtymology: Boolean, // true = Real Etymology badge, false = Memory Hook badge
    val leftComponent: String,
    val leftRole: String,
    val rightComponent: String,
    val rightRole: String,
    val soundFamily: List<String>,
    val strokeCountLabel: String,
    val strokeStandardNote: String,
    val strokeOrderCue: String,
    val deepNote: String
) {
    fun resolveGlyph(script: ScriptProfile): String =
        if (script == ScriptProfile.CN_SIMP) glyphSc else glyphHk
}

