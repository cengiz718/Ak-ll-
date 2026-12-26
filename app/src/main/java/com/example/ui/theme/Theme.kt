package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

/**
 * 6 zengin görsel tema — kullanıcı canlı olarak değiştirebilir, Room'da saklanır.
 */
enum class AppThemeOption(
    val key: String,
    val displayName: String,
    val swatchPrimary: Color,
    val swatchSecondary: Color,
    val swatchBg: Color,
    val isLight: Boolean = false,
) {
    CYBER_NIGHT("CYBER_NIGHT", "Siber Gece", Color(0xFF22D3EE), Color(0xFFFBBF24), Color(0xFF0B1020)),
    EMERALD_SPACE("EMERALD_SPACE", "Zümrüt Uzay", Color(0xFF10B981), Color(0xFFFCD34D), Color(0xFF071A17)),
    SUNSET_FLARE("SUNSET_FLARE", "Gün Batımı", Color(0xFFFB7185), Color(0xFFFBBF24), Color(0xFF1E1019)),
    GALAXY_VIOLET("GALAXY_VIOLET", "Mor Galaksi", Color(0xFFA78BFA), Color(0xFF38BDF8), Color(0xFF110C26)),
    OCEAN_ABYSS("OCEAN_ABYSS", "Okyanus Altı", Color(0xFF2DD4BF), Color(0xFF60A5FA), Color(0xFF071524)),
    LIGHT_LAB("LIGHT_LAB", "Aydınlık Lab", Color(0xFF0284C7), Color(0xFFD97706), Color(0xFFF4F7FB), isLight = true);

    companion object {
        fun fromKey(key: String?): AppThemeOption =
            entries.firstOrNull { it.key == key } ?: CYBER_NIGHT
    }
}

private fun schemeFor(option: AppThemeOption): ColorScheme = when (option) {
    AppThemeOption.CYBER_NIGHT -> darkColorScheme(
        primary = CyanPrimary,
        onPrimary = OnCyanDark,
        primaryContainer = CyanContainer,
        onPrimaryContainer = CyanPrimary,
        secondary = AmberSecondary,
        onSecondary = OnAmberDark,
        secondaryContainer = AmberContainer,
        onSecondaryContainer = AmberSecondary,
        tertiary = VioletAccent,
        onTertiary = MidnightBg,
        tertiaryContainer = VioletContainer,
        onTertiaryContainer = VioletAccent,
        background = MidnightBg,
        onBackground = TextPrimaryDark,
        surface = SurfaceDark1,
        onSurface = TextPrimaryDark,
        surfaceVariant = SurfaceDark2,
        onSurfaceVariant = TextSecondaryDark,
        surfaceContainerLowest = MidnightBg,
        surfaceContainerLow = SurfaceDark1,
        surfaceContainer = SurfaceDark2,
        surfaceContainerHigh = SurfaceDark3,
        outline = BorderDark,
        outlineVariant = SurfaceDark3,
        error = CrimsonAlert,
        onError = TextPrimaryDark,
        errorContainer = CrimsonContainer,
        onErrorContainer = CrimsonAlert,
    )
    AppThemeOption.EMERALD_SPACE -> darkColorScheme(
        primary = Color(0xFF34D399),
        onPrimary = Color(0xFF042218),
        primaryContainer = Color(0xFF0C3B2D),
        onPrimaryContainer = Color(0xFF34D399),
        secondary = Color(0xFFFCD34D),
        onSecondary = Color(0xFF2B1D00),
        secondaryContainer = Color(0xFF3D2E08),
        onSecondaryContainer = Color(0xFFFCD34D),
        tertiary = Color(0xFF38BDF8),
        onTertiary = Color(0xFF041C2A),
        background = Color(0xFF071A17),
        onBackground = Color(0xFFECFDF5),
        surface = Color(0xFF0D2622),
        onSurface = Color(0xFFECFDF5),
        surfaceVariant = Color(0xFF13332E),
        onSurfaceVariant = Color(0xFF99C2B6),
        surfaceContainerLowest = Color(0xFF071A17),
        surfaceContainerLow = Color(0xFF0D2622),
        surfaceContainer = Color(0xFF13332E),
        surfaceContainerHigh = Color(0xFF1A423C),
        outline = Color(0xFF265C53),
        error = CrimsonAlert,
        onError = TextPrimaryDark,
    )
    AppThemeOption.SUNSET_FLARE -> darkColorScheme(
        primary = Color(0xFFFB7185),
        onPrimary = Color(0xFF2E0810),
        primaryContainer = Color(0xFF4A1824),
        onPrimaryContainer = Color(0xFFFB7185),
        secondary = Color(0xFFFBBF24),
        onSecondary = Color(0xFF2B1B00),
        secondaryContainer = Color(0xFF422C08),
        onSecondaryContainer = Color(0xFFFBBF24),
        tertiary = Color(0xFFF97316),
        onTertiary = Color(0xFF2E1200),
        background = Color(0xFF1E1019),
        onBackground = Color(0xFFFFF1F2),
        surface = Color(0xFF291622),
        onSurface = Color(0xFFFFF1F2),
        surfaceVariant = Color(0xFF361E2E),
        onSurfaceVariant = Color(0xFFD6B2C3),
        surfaceContainerLowest = Color(0xFF1E1019),
        surfaceContainerLow = Color(0xFF291622),
        surfaceContainer = Color(0xFF361E2E),
        surfaceContainerHigh = Color(0xFF45273B),
        outline = Color(0xFF633954),
        error = Color(0xFFFF6B6B),
        onError = Color(0xFF2A0404),
    )
    AppThemeOption.GALAXY_VIOLET -> darkColorScheme(
        primary = Color(0xFFA78BFA),
        onPrimary = Color(0xFF1E0E4B),
        primaryContainer = Color(0xFF2F205C),
        onPrimaryContainer = Color(0xFFC4B5FD),
        secondary = Color(0xFF38BDF8),
        onSecondary = Color(0xFF042233),
        secondaryContainer = Color(0xFF0D354D),
        onSecondaryContainer = Color(0xFF7DD3FC),
        tertiary = Color(0xFFF472B6),
        onTertiary = Color(0xFF330820),
        background = Color(0xFF110C26),
        onBackground = Color(0xFFF5F3FF),
        surface = Color(0xFF1B1438),
        onSurface = Color(0xFFF5F3FF),
        surfaceVariant = Color(0xFF251B4C),
        onSurfaceVariant = Color(0xFFB7ACD9),
        surfaceContainerLowest = Color(0xFF110C26),
        surfaceContainerLow = Color(0xFF1B1438),
        surfaceContainer = Color(0xFF251B4C),
        surfaceContainerHigh = Color(0xFF312461),
        outline = Color(0xFF49388C),
        error = CrimsonAlert,
        onError = TextPrimaryDark,
    )
    AppThemeOption.OCEAN_ABYSS -> darkColorScheme(
        primary = Color(0xFF2DD4BF),
        onPrimary = Color(0xFF042622),
        primaryContainer = Color(0xFF0D3D38),
        onPrimaryContainer = Color(0xFF5EEAD4),
        secondary = Color(0xFF60A5FA),
        onSecondary = Color(0xFF071E3B),
        secondaryContainer = Color(0xFF132E54),
        onSecondaryContainer = Color(0xFF93C5FD),
        tertiary = Color(0xFFA3E635),
        onTertiary = Color(0xFF1A2B02),
        background = Color(0xFF071524),
        onBackground = Color(0xFFF0FDFA),
        surface = Color(0xFF0E2236),
        onSurface = Color(0xFFF0FDFA),
        surfaceVariant = Color(0xFF152F4A),
        onSurfaceVariant = Color(0xFF99BBD9),
        surfaceContainerLowest = Color(0xFF071524),
        surfaceContainerLow = Color(0xFF0E2236),
        surfaceContainer = Color(0xFF152F4A),
        surfaceContainerHigh = Color(0xFF1D3E61),
        outline = Color(0xFF295680),
        error = CrimsonAlert,
        onError = TextPrimaryDark,
    )
    AppThemeOption.LIGHT_LAB -> lightColorScheme(
        primary = CyanPrimaryLight,
        onPrimary = LightSurface,
        primaryContainer = Color(0xFFDBEAFE),
        onPrimaryContainer = Color(0xFF0369A1),
        secondary = AmberSecondaryLight,
        onSecondary = LightSurface,
        secondaryContainer = Color(0xFFFEF3C7),
        onSecondaryContainer = Color(0xFF92400E),
        tertiary = Color(0xFF7C3AED),
        onTertiary = LightSurface,
        background = LightBg,
        onBackground = TextPrimaryLight,
        surface = LightSurface,
        onSurface = TextPrimaryLight,
        surfaceVariant = LightSurfaceVariant,
        onSurfaceVariant = TextSecondaryLight,
        surfaceContainerLowest = LightBg,
        surfaceContainerLow = LightSurface,
        surfaceContainer = Color(0xFFFFFFFF),
        surfaceContainerHigh = Color(0xFFEAF1FA),
        outline = Color(0xFFCBD5E1),
        error = CrimsonAlert,
        onError = LightSurface,
    )
}

val AppShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp),
)

@Composable
fun AkilliZekaTheme(
    themeOption: AppThemeOption = AppThemeOption.CYBER_NIGHT,
    colorBlindFriendly: Boolean = false,
    content: @Composable () -> Unit,
) {
    val baseScheme = schemeFor(themeOption)
    val finalScheme = if (colorBlindFriendly) {
        if (themeOption.isLight) {
            baseScheme.copy(
                primary = Color(0xFF0072B2),
                onPrimary = Color.White,
                primaryContainer = Color(0xFFCDE7F5),
                onPrimaryContainer = Color(0xFF003B5C),
                secondary = Color(0xFFD55E00),
                onSecondary = Color.White,
                secondaryContainer = Color(0xFFFFE1CC),
                onSecondaryContainer = Color(0xFF662D00),
                tertiary = Color(0xFFCC79A7),
                error = Color(0xFF9E2A2B),
            )
        } else {
            baseScheme.copy(
                primary = Color(0xFF56B4E9),
                onPrimary = Color(0xFF00263A),
                primaryContainer = Color(0xFF0C3B54),
                onPrimaryContainer = Color(0xFFB3E1FA),
                secondary = Color(0xFFE69F00),
                onSecondary = Color(0xFF2B1C00),
                secondaryContainer = Color(0xFF473100),
                onSecondaryContainer = Color(0xFFFFDF8A),
                tertiary = Color(0xFFCC79A7),
                error = Color(0xFFD55E00),
            )
        }
    } else {
        baseScheme
    }
    MaterialTheme(
        colorScheme = finalScheme,
        typography = AppTypography,
        shapes = AppShapes,
        content = content,
    )
}
