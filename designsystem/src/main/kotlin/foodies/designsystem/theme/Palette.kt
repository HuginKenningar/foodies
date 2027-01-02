package foodies.designsystem.theme

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color

@Immutable
data class Palette(
    val isDark: Boolean,
    val background: Color,
    val halo: Color,
    val secondaryHalo: Color,
    val accentHalo: Color,
    val card: Color,
    val cardBorder: Color,
    val sheen: Color,
    val shine: Color,
    val sheet: Color,
    val text: Color,
    val textSecondary: Color,
    val primary: Color,
    val onPrimary: Color,
    val secondary: Color,
    val accent: Color,
    val success: Color,
    val warning: Color,
    val error: Color,
)

val DarkPalette = Palette(
    isDark = true,
    background = Color(0xFF070D14),
    halo = Color(0x4759A2FC),
    secondaryHalo = Color(0x246EA9C7),
    accentHalo = Color(0x1FECC06E),
    card = Color(0x9E222D3A),
    cardBorder = Color(0x1AF0F5FB),
    sheen = Color(0x14FFFFFF),
    shine = Color(0x33FFFFFF),
    sheet = Color(0xFF17202B),
    text = Color(0xFFF0F5FB),
    textSecondary = Color(0xFF9AAABC),
    primary = Color(0xFF59A2FC),
    onPrimary = Color(0xFF04070B),
    secondary = Color(0xFF6EA9C7),
    accent = Color(0xFFECC06E),
    success = Color(0xFF40FD88),
    warning = Color(0xFFFFD95D),
    error = Color(0xFFFF7C81),
)

val LightPalette = Palette(
    isDark = false,
    background = Color(0xFFF0F5FB),
    halo = Color(0x2959A2FC),
    secondaryHalo = Color(0x266EA9C7),
    accentHalo = Color(0x33ECC06E),
    card = Color(0x9EFFFFFF),
    cardBorder = Color(0x1A121B25),
    sheen = Color(0x8CFFFFFF),
    shine = Color(0x1FFFFFFF),
    sheet = Color(0xFFFFFFFF),
    text = Color(0xFF121B25),
    textSecondary = Color(0xFF404E5E),
    primary = Color(0xFF0F64BF),
    onPrimary = Color(0xFFFFFFFF),
    secondary = Color(0xFF2F6E8C),
    accent = Color(0xFF845F00),
    success = Color(0xFF006E33),
    warning = Color(0xFF725B00),
    error = Color(0xFFB7002F),
)
