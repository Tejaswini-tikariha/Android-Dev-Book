package book.ui

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import book.generated.resources.Res
import book.generated.resources.jetbrains_mono_bold
import book.generated.resources.jetbrains_mono_regular
import book.generated.resources.noto_sans_bold
import book.generated.resources.noto_sans_regular
import book.generated.resources.noto_serif_bold
import book.generated.resources.noto_serif_italic
import book.generated.resources.noto_serif_regular
import org.jetbrains.compose.resources.Font

data class BookFonts(
    val serif: FontFamily,
    val sans: FontFamily,
    val mono: FontFamily,
)

data class BookColors(
    val paper: Color,
    val paperRaised: Color,
    val ink: Color,
    val inkMuted: Color,
    val rule: Color,
    val accent: Color,
    val accentSoft: Color,
    val codeBg: Color,
    val codeInk: Color,
    val sidebar: Color,
    val selected: Color,
)

val LocalBookFonts = staticCompositionLocalOf<BookFonts> {
    error("Book fonts are not provided")
}
val LocalBookColors = staticCompositionLocalOf<BookColors> {
    error("Book colors are not provided")
}

private val LightColors = BookColors(
    paper = Color(0xFFF6F1E7),
    paperRaised = Color(0xFFFFFBF4),
    ink = Color(0xFF2A241C),
    inkMuted = Color(0xFF6B6156),
    rule = Color(0xFFD9CBB6),
    accent = Color(0xFF8C3A2F),
    accentSoft = Color(0xFFF0DDD4),
    codeBg = Color(0xFF2C2824),
    codeInk = Color(0xFFF3EDE3),
    sidebar = Color(0xFFEFE6D6),
    selected = Color(0xFFE7D3C4),
)

private val DarkColors = BookColors(
    paper = Color(0xFF1C1915),
    paperRaised = Color(0xFF26221C),
    ink = Color(0xFFEDE6D9),
    inkMuted = Color(0xFFB3A89A),
    rule = Color(0xFF3C362E),
    accent = Color(0xFFE0A36A),
    accentSoft = Color(0xFF3A2E24),
    codeBg = Color(0xFF12100E),
    codeInk = Color(0xFFE8E0D4),
    sidebar = Color(0xFF161411),
    selected = Color(0xFF3A3026),
)

@Composable
fun BookTheme(dark: Boolean, content: @Composable () -> Unit) {
    val serifRegular = Font(Res.font.noto_serif_regular, FontWeight.Normal)
    val serifBold = Font(Res.font.noto_serif_bold, FontWeight.Bold)
    val serifItalic = Font(Res.font.noto_serif_italic, FontWeight.Normal, FontStyle.Italic)
    val sansRegular = Font(Res.font.noto_sans_regular, FontWeight.Normal)
    val sansBold = Font(Res.font.noto_sans_bold, FontWeight.Bold)
    val monoRegular = Font(Res.font.jetbrains_mono_regular, FontWeight.Normal)
    val monoBold = Font(Res.font.jetbrains_mono_bold, FontWeight.Bold)

    val fonts = remember(serifRegular, serifBold, serifItalic, sansRegular, sansBold, monoRegular, monoBold) {
        BookFonts(
            serif = FontFamily(serifRegular, serifBold, serifItalic),
            sans = FontFamily(sansRegular, sansBold),
            mono = FontFamily(monoRegular, monoBold),
        )
    }
    val colors = if (dark) DarkColors else LightColors
    val scheme = if (dark) {
        darkColorScheme(
            primary = colors.accent,
            background = colors.paper,
            surface = colors.paperRaised,
            onBackground = colors.ink,
            onSurface = colors.ink,
        )
    } else {
        lightColorScheme(
            primary = colors.accent,
            background = colors.paper,
            surface = colors.paperRaised,
            onBackground = colors.ink,
            onSurface = colors.ink,
        )
    }
    val typography = Typography(
        bodyLarge = TextStyle(
            fontFamily = fonts.serif,
            fontSize = 18.sp,
            lineHeight = 30.sp,
            color = colors.ink,
        ),
        titleLarge = TextStyle(
            fontFamily = fonts.serif,
            fontWeight = FontWeight.Bold,
            fontSize = 32.sp,
            lineHeight = 40.sp,
            color = colors.ink,
        ),
        labelLarge = TextStyle(
            fontFamily = fonts.sans,
            fontWeight = FontWeight.Bold,
            fontSize = 13.sp,
            letterSpacing = 0.6.sp,
            color = colors.ink,
        ),
    )

    CompositionLocalProvider(
        LocalBookFonts provides fonts,
        LocalBookColors provides colors,
    ) {
        MaterialTheme(colorScheme = scheme, typography = typography, content = content)
    }
}

@Composable
fun rememberPreferredDark(stored: Boolean?): Boolean = stored ?: isSystemInDarkTheme()
