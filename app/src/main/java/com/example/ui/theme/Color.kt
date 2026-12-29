package com.example.ui.theme

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.luminance

// Default customizable theme colors
val DefaultPrimaryBlue = Color(0xFF1D4ED8)
val DefaultBackgroundSlate = Color(0xFFF1F5F9)
val SurfaceWhite = Color(0xFFFFFFFF)
val SurfaceSubtle = Color(0xFFF8FAFC)
val SurfaceMuted = Color(0xFFE2E8F0)
val TextPrimary = Color(0xFF0F172A)
val TextSecondary = Color(0xFF334155)
val TextMuted = Color(0xFF64748B)
val BorderSlate = Color(0xFFCBD5E1)
val BorderLight = Color(0xFFE2E8F0)

// LED Scoreboard palette
val LedBgTop = Color(0xFF090D16)
val LedBgBottom = Color(0xFF111827)
val LedBorder = Color(0xFF1F2937)
val LedGreen = Color(0xFF4ADE80)
val LedButtonBg = Color(0xFF1E293B)
val LedButtonBorder = Color(0xFF334155)
val LedButtonBorderLight = Color(0xFF475569)
val LedLabelText = Color(0xFFCBD5E1)
val LedSubText = Color(0xFF94A3B8)
val LedDotOff = Color(0xFF1E293B)
val LedDotGreen = Color(0xFF22C55E)
val LedDotRed = Color(0xFFEF4444)

// Court parquet palette
val CourtWoodLight = Color(0xFFD99B52)
val CourtWoodDark = Color(0xFFCF8E44)
val CourtBorderWood = Color(0xFF92400E)
val CourtLineWhite = Color(0xD9FFFFFF)

// Jersey palette
val JerseyGkGold = Color(0xFFFACC15)
val JerseyFieldGreen = Color(0xFF16A34A)
val JerseyBenchRed = Color(0xFFDC2626)
val JerseyBenchGkCoral = Color(0xFFF87171)
val JerseyInkDark = Color(0xFF111827)
val JerseyInkLight = Color(0xFFFFFFFF)

// Card highlights & action colors
val CardYellowBg = Color(0xFFFEF9C3)
val CardYellowAccent = Color(0xFFEAB308)
val CardRedBg = Color(0xFFFEE2E2)
val CardRedAccent = Color(0xFFEF4444)
val DropHoverBlueBg = Color(0xFFDBEAFE)
val ActionSlate = Color(0xFF475569)
val ActionGreen = Color(0xFF16A34A)
val ActionBlue = Color(0xFF1D4ED8)
val ActionRed = Color(0xFFDC2626)
val ActionCyan = Color(0xFF0284C7)
val CrestBorderGold = Color(0xFFFBBF24)
val BenchDividerGold = Color(0xFFFACC15)
val GrActiveBorder = Color(0xFFCA8A04)

val BenchZebraStripe = Color(0xFFE6EDF5)

val PresetPrimaryColors = listOf(
    Color(0xFF1D4ED8), // Azul Clube
    Color(0xFF15803D), // Verde Relva
    Color(0xFFB91C1C), // Vermelho Raça
    Color(0xFF0F172A), // Preto Tático
    Color(0xFFC2410C), // Laranja Futsal
    Color(0xFF6D28D9), // Roxo Real
    Color(0xFF0E7490), // Ciano Atlântico
    Color(0xFFBE123C), // Carmesim
)

val PresetBackgroundColors = listOf(
    Color(0xFFF1F5F9), // Cinza Gelo
    Color(0xFFF8FAFC), // Branco Suave
    Color(0xFFECFDF5), // Menta Clara
    Color(0xFFEFF6FF), // Azul Pálido
    Color(0xFFFEF3C7), // Âmbar Areia
    Color(0xFFFEF2F2), // Rosa Claro
)

val PresetCourtColors = listOf(
    Color(0xFFD99B52), // Madeira Clássica
    Color(0xFF2563EB), // Azul Indoor
    Color(0xFF15803D), // Verde Pavilhão
    Color(0xFFB91C1C), // Vermelho Oficial
    Color(0xFF475569), // Cinza Cimento
    Color(0xFF0E7490), // Turquesa Arena
    Color(0xFF6D28D9), // Roxo Futsal
    Color(0xFFCA8A04), // Carvalho Escuro
)

val PresetFieldJerseyColors = listOf(
    Color(0xFF16A34A), // Verde
    Color(0xFF2563EB), // Azul
    Color(0xFFDC2626), // Vermelho
    Color(0xFFEA580C), // Laranja
    Color(0xFF7C3AED), // Roxo
    Color(0xFF0F172A), // Preto
    Color(0xFFFACC15), // Amarelo
    Color(0xFFFFFFFF), // Branco
)

val PresetGkJerseyColors = listOf(
    Color(0xFFFACC15), // Amarelo Ouro
    Color(0xFFFB923C), // Laranja Néon
    Color(0xFF38BDF8), // Azul Ciano
    Color(0xFFEC4899), // Rosa Choque
    Color(0xFF84CC16), // Verde Lima
    Color(0xFF94A3B8), // Cinza Prata
    Color(0xFF1E293B), // Preto
    Color(0xFFA78BFA), // Violeta
)

val PresetBenchJerseyColors = listOf(
    Color(0xFFDC2626), // Vermelho
    Color(0xFF1D4ED8), // Azul Escuro
    Color(0xFF059669), // Verde
    Color(0xFFEA580C), // Laranja
    Color(0xFF475569), // Cinza Ardósia
    Color(0xFF7C3AED), // Roxo
    Color(0xFF0F172A), // Preto
    Color(0xFFBE185D), // Magenta
)

val PresetLedColors = listOf(
    Color(0xFF4ADE80), // Verde LED
    Color(0xFFFBBF24), // Âmbar Arena
    Color(0xFF38BDF8), // Azul Gelo
    Color(0xFFF87171), // Vermelho LED
    Color(0xFFFFFFFF), // Branco Puro
    Color(0xFF2DD4BF), // Ciano Néon
)

val PresetZebraColors = listOf(
    Color(0xFFE6EDF5), // Azul Gelo Suave (Original)
    Color(0xFFF1F5F9), // Cinza Gelo
    Color(0xFFE2E8F0), // Ardósia Clara
    Color(0xFFDCFCE7), // Menta Suave
    Color(0xFFDBEAFE), // Azul Claro
    Color(0xFFFEF3C7), // Âmbar Areia
    Color(0xFFFEE2E2), // Rosa Suave
    Color(0xFFEDE9FE), // Lavanda
)

/**
 * Generates (lightTone, darkTone) from a single base color so zebra bench rows
 * always share the same hue in two clearly distinguishable shades.
 */
fun zebraRowTones(baseColor: Color): Pair<Color, Color> {
    return if (baseColor.luminance() > 0.5f) {
        val light = lerp(baseColor, Color.White, 0.55f)
        val dark = lerp(baseColor, Color.Black, 0.08f)
        light to dark
    } else {
        val light = lerp(baseColor, Color.White, 0.22f)
        val dark = baseColor
        light to dark
    }
}

