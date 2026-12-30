package app.jadepass.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import app.jadepass.data.AcousticTone
import app.jadepass.data.ThemeMode
import app.jadepass.data.ToneDisplayMode

@Immutable
data class JadePassColors(
    val isDark: Boolean,
    val bg: Color,
    val surface: Color,
    val surface2: Color,
    val border: Color,
    val text: Color,
    val muted: Color,
    val disabled: Color,
    val jade: Color,
    val jadeSoft: Color,
    val amber: Color,
    val amberSoft: Color,
    val coral: Color,
    val coralSoft: Color,
    val inkOnAccent: Color,
    val toneHigh: Color,
    val toneRise: Color,
    val toneMid: Color,
    val toneLow: Color,
    val toneFall: Color,
    val toneNeut: Color
) {
    fun colorForTone(tone: AcousticTone): Color = when (tone) {
        AcousticTone.HIGH -> toneHigh
        AcousticTone.RISE -> toneRise
        AcousticTone.MID -> toneMid
        AcousticTone.LOW -> toneLow
        AcousticTone.FALL -> toneFall
        AcousticTone.NEUTRAL -> toneNeut
    }
}

val NightMarketColors = JadePassColors(
    isDark = true,
    bg = Color(0xFF14161B),
    surface = Color(0xFF1C1F26),
    surface2 = Color(0xFF252933),
    border = Color(0xFF303542),
    text = Color(0xFFECE8E1),
    muted = Color(0xFF9BA2B0),
    disabled = Color(0xFF8C93A2),
    jade = Color(0xFF3CB592),
    jadeSoft = Color(0x243CB592),
    amber = Color(0xFFE5AC58),
    amberSoft = Color(0x24E5AC58),
    coral = Color(0xFFE88473),
    coralSoft = Color(0x24E88473),
    inkOnAccent = Color(0xFF0E1714),
    toneHigh = Color(0xFF6EC8EB),
    toneRise = Color(0xFF58CFA0),
    toneMid = Color(0xFFE5C876),
    toneLow = Color(0xFFF0A166),
    toneFall = Color(0xFFF0867D),
    toneNeut = Color(0xFFA3AAB7)
)

val PaperTeaColors = JadePassColors(
    isDark = false,
    bg = Color(0xFFF6F3EC),
    surface = Color(0xFFFFFFFF),
    surface2 = Color(0xFFEDE8DC),
    border = Color(0xFFDDD5C6),
    text = Color(0xFF1B1E23),
    muted = Color(0xFF585F6B),
    disabled = Color(0xFF626975),
    jade = Color(0xFF1B6B55),
    jadeSoft = Color(0x1A1B6B55),
    amber = Color(0xFF875512), // WCAG AA verified on paper surface
    amberSoft = Color(0x1A875512),
    coral = Color(0xFFAD3B2B),
    coralSoft = Color(0x1AAD3B2B),
    inkOnAccent = Color(0xFFFFFFFF),
    toneHigh = Color(0xFF0B5C92),
    toneRise = Color(0xFF0F6648),
    toneMid = Color(0xFF73540B),
    toneLow = Color(0xFF99430B),
    toneFall = Color(0xFF9C2620),
    toneNeut = Color(0xFF4F5663)
)

val LocalJadePassColors = staticCompositionLocalOf { NightMarketColors }

@Composable
fun JadePassTheme(
    themeMode: ThemeMode,
    toneMode: ToneDisplayMode = ToneDisplayMode.OFF,
    content: @Composable () -> Unit
) {
    val base = if (themeMode == ThemeMode.NIGHT_MARKET) NightMarketColors else PaperTeaColors
    val resolved = if (toneMode == ToneDisplayMode.CVD_SAFE) {
        if (base.isDark) {
            base.copy(
                toneHigh = Color(0xFF56C2F6),
                toneRise = Color(0xFF20C997),
                toneMid = Color(0xFFF6E65C),
                toneLow = Color(0xFFFF9626),
                toneFall = Color(0xFFE05EA4),
                toneNeut = Color(0xFFA9B0BC)
            )
        } else {
            base.copy(
                toneHigh = Color(0xFF005A9C),
                toneRise = Color(0xFF006E51),
                toneMid = Color(0xFF7A6300),
                toneLow = Color(0xFFB34700),
                toneFall = Color(0xFFA31D63),
                toneNeut = Color(0xFF4B5563)
            )
        }
    } else base

    val materialColors = if (resolved.isDark) {
        darkColorScheme(
            primary = resolved.jade,
            onPrimary = resolved.inkOnAccent,
            secondary = resolved.amber,
            background = resolved.bg,
            onBackground = resolved.text,
            surface = resolved.surface,
            onSurface = resolved.text,
            surfaceVariant = resolved.surface2,
            onSurfaceVariant = resolved.muted,
            outline = resolved.border
        )
    } else {
        lightColorScheme(
            primary = resolved.jade,
            onPrimary = resolved.inkOnAccent,
            secondary = resolved.amber,
            background = resolved.bg,
            onBackground = resolved.text,
            surface = resolved.surface,
            onSurface = resolved.text,
            surfaceVariant = resolved.surface2,
            onSurfaceVariant = resolved.muted,
            outline = resolved.border
        )
    }

    CompositionLocalProvider(LocalJadePassColors provides resolved) {
        MaterialTheme(colorScheme = materialColors, content = content)
    }
}
