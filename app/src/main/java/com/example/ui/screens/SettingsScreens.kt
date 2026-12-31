package com.example.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.FutsalUiState
import com.example.data.NumberFontStyle
import com.example.data.TextFontStyle
import com.example.data.toArgbCompat
import com.example.ui.components.JerseyBadge
import com.example.ui.components.jerseyColorsForSlot
import com.example.ui.theme.ActionBlue
import com.example.ui.theme.ActionSlate
import com.example.ui.theme.BorderLight
import com.example.ui.theme.BorderSlate
import com.example.ui.theme.CourtBorderWood
import com.example.ui.theme.CourtWoodLight
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.LedBgBottom
import com.example.ui.theme.LedBgTop
import com.example.ui.theme.LedBorder
import com.example.ui.theme.PresetBackgroundColors
import com.example.ui.theme.PresetBenchJerseyColors
import com.example.ui.theme.PresetCourtColors
import com.example.ui.theme.PresetFieldJerseyColors
import com.example.ui.theme.PresetGkJerseyColors
import com.example.ui.theme.PresetLedColors
import com.example.ui.theme.PresetPrimaryColors
import com.example.ui.theme.PresetZebraColors
import com.example.ui.theme.SpaceGroteskFontFamily
import com.example.ui.theme.SurfaceSubtle
import com.example.ui.theme.SurfaceWhite
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.toFontFamily
import com.example.ui.theme.zebraRowTones

private data class ColorEditorTarget(
    val title: String,
    val initialArgb: Int,
    val onApply: (Int) -> Unit
)

@Composable
fun ColorsSettingsScreen(
    state: FutsalUiState,
    onSetPrimary: (Int) -> Unit,
    onSetBackground: (Int) -> Unit,
    onSetCourt: (Int) -> Unit,
    onSetFieldJersey: (Int) -> Unit,
    onSetGkJersey: (Int) -> Unit,
    onSetBenchJersey: (Int) -> Unit,
    onSetLed: (Int) -> Unit,
    onSetBenchZebra: (Int) -> Unit,
    onSetSyncZebraWithBackground: (Boolean) -> Unit,
    onSetScoreboardTextFont: (TextFontStyle) -> Unit,
    onSetScoreboardNumberFont: (NumberFontStyle) -> Unit,
    onSetPlayerTextFont: (TextFontStyle) -> Unit,
    onSetPlayerNumberFont: (NumberFontStyle) -> Unit,
    onResetColors: () -> Unit,
    modifier: Modifier = Modifier
) {
    var editorTarget by remember { mutableStateOf<ColorEditorTarget?>(null) }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(8.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        item(key = "colors_preview") {
            ColorThemePreviewCard(state = state)
        }

        item(key = "fonts_picker") {
            FontSettingsCard(
                state = state,
                onSetScoreboardTextFont = onSetScoreboardTextFont,
                onSetScoreboardNumberFont = onSetScoreboardNumberFont,
                onSetPlayerTextFont = onSetPlayerTextFont,
                onSetPlayerNumberFont = onSetPlayerNumberFont
            )
        }

        item(key = "colors_picker") {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = SurfaceWhite),
                shape = RoundedCornerShape(10.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Cores da App",
                            fontFamily = SpaceGroteskFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp,
                            color = TextPrimary
                        )
                        Text(
                            text = "Desliza p/ ver mais • ✎ RGB/Hex",
                            fontSize = 10.sp,
                            color = TextMuted
                        )
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    ColorSection(
                        title = "1. Cor Principal (Barra & Botões)",
                        colors = PresetPrimaryColors,
                        selectedArgb = state.primaryColorHex,
                        onSelect = onSetPrimary,
                        onEditCustom = {
                            editorTarget = ColorEditorTarget(
                                title = "Editar Cor Principal",
                                initialArgb = state.primaryColorHex,
                                onApply = onSetPrimary
                            )
                        },
                        tagPrefix = "primary"
                    )

                    ColorSectionDivider()

                    ColorSection(
                        title = "2. Fundo da App",
                        colors = PresetBackgroundColors,
                        selectedArgb = state.backgroundColorHex,
                        onSelect = onSetBackground,
                        onEditCustom = {
                            editorTarget = ColorEditorTarget(
                                title = "Editar Fundo da App",
                                initialArgb = state.backgroundColorHex,
                                onApply = onSetBackground
                            )
                        },
                        tagPrefix = "background"
                    )

                    ColorSectionDivider()

                    ColorSection(
                        title = "3. Efeito Zebra (Suplentes)",
                        colors = PresetZebraColors,
                        selectedArgb = state.benchZebraColorHex,
                        onSelect = onSetBenchZebra,
                        onEditCustom = {
                            editorTarget = ColorEditorTarget(
                                title = "Editar Cor Zebra (Suplentes)",
                                initialArgb = state.benchZebraColorHex,
                                onApply = onSetBenchZebra
                            )
                        },
                        tagPrefix = "zebra",
                        extraContent = {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(SurfaceSubtle)
                                    .border(1.dp, BorderLight, RoundedCornerShape(8.dp))
                                    .clickable {
                                        onSetSyncZebraWithBackground(!state.syncZebraWithBackground)
                                    }
                                    .padding(horizontal = 8.dp, vertical = 2.dp)
                                    .testTag("sync_zebra_bg_row"),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Zebra acompanha fundo da app",
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 11.sp,
                                    color = TextPrimary,
                                    modifier = Modifier.weight(1f).padding(end = 6.dp)
                                )
                                Switch(
                                    checked = state.syncZebraWithBackground,
                                    onCheckedChange = onSetSyncZebraWithBackground,
                                    modifier = Modifier.testTag("sync_zebra_bg_switch")
                                )
                            }
                        }
                    )

                    ColorSectionDivider()

                    ColorSection(
                        title = "4. Meia Quadra (Piso)",
                        colors = PresetCourtColors,
                        selectedArgb = state.courtColorHex,
                        onSelect = onSetCourt,
                        onEditCustom = {
                            editorTarget = ColorEditorTarget(
                                title = "Editar Meia Quadra",
                                initialArgb = state.courtColorHex,
                                onApply = onSetCourt
                            )
                        },
                        tagPrefix = "court"
                    )

                    ColorSectionDivider()

                    ColorSection(
                        title = "5. Camisolas de Campo (Titulares)",
                        colors = PresetFieldJerseyColors,
                        selectedArgb = state.fieldJerseyColorHex,
                        onSelect = onSetFieldJersey,
                        onEditCustom = {
                            editorTarget = ColorEditorTarget(
                                title = "Editar Camisolas de Campo",
                                initialArgb = state.fieldJerseyColorHex,
                                onApply = onSetFieldJersey
                            )
                        },
                        tagPrefix = "field_jersey"
                    )

                    ColorSectionDivider()

                    ColorSection(
                        title = "6. Camisola do Guarda-Redes (GR)",
                        colors = PresetGkJerseyColors,
                        selectedArgb = state.gkJerseyColorHex,
                        onSelect = onSetGkJersey,
                        onEditCustom = {
                            editorTarget = ColorEditorTarget(
                                title = "Editar Camisola do GR",
                                initialArgb = state.gkJerseyColorHex,
                                onApply = onSetGkJersey
                            )
                        },
                        tagPrefix = "gk_jersey"
                    )

                    ColorSectionDivider()

                    ColorSection(
                        title = "7. Camisolas de Suplentes (Banco)",
                        colors = PresetBenchJerseyColors,
                        selectedArgb = state.benchJerseyColorHex,
                        onSelect = onSetBenchJersey,
                        onEditCustom = {
                            editorTarget = ColorEditorTarget(
                                title = "Editar Camisolas de Suplentes",
                                initialArgb = state.benchJerseyColorHex,
                                onApply = onSetBenchJersey
                            )
                        },
                        tagPrefix = "bench_jersey"
                    )

                    ColorSectionDivider()

                    ColorSection(
                        title = "8. Dígitos do Placar LED",
                        colors = PresetLedColors,
                        selectedArgb = state.ledColorHex,
                        onSelect = onSetLed,
                        onEditCustom = {
                            editorTarget = ColorEditorTarget(
                                title = "Editar Dígitos LED",
                                initialArgb = state.ledColorHex,
                                onApply = onSetLed
                            )
                        },
                        tagPrefix = "led"
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    Button(
                        onClick = onResetColors,
                        colors = ButtonDefaults.buttonColors(containerColor = ActionSlate),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("reset_colors_btn")
                    ) {
                        Text(
                            text = "Repor Cores e Letras Originais",
                            fontFamily = SpaceGroteskFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.5.sp
                        )
                    }
                }
            }
        }
    }

    editorTarget?.let { target ->
        ColorEditorDialog(
            title = target.title,
            initialArgb = target.initialArgb,
            onConfirm = { newArgb ->
                target.onApply(newArgb)
                editorTarget = null
            },
            onDismiss = { editorTarget = null }
        )
    }
}

@Composable
private fun ColorEditorDialog(
    title: String,
    initialArgb: Int,
    onConfirm: (Int) -> Unit,
    onDismiss: () -> Unit
) {
    val initialHsv = remember(initialArgb) {
        FloatArray(3).also { android.graphics.Color.colorToHSV(initialArgb, it) }
    }
    var hue by remember(initialArgb) { mutableFloatStateOf(initialHsv[0]) }
    var sat by remember(initialArgb) { mutableFloatStateOf(initialHsv[1]) }
    var value by remember(initialArgb) { mutableFloatStateOf(initialHsv[2]) }
    var hexInput by remember(initialArgb) { mutableStateOf(argbToHexString(initialArgb)) }
    var hexError by remember { mutableStateOf(false) }

    val previewArgb = android.graphics.Color.HSVToColor(floatArrayOf(hue, sat, value))
    val previewColor = Color(previewArgb)
    val previewInk = if (previewColor.luminance() > 0.45f) TextPrimary else Color.White
    val isZebraEditor = title.contains("Zebra", ignoreCase = true)

    fun syncHexFromHsv(h: Float, s: Float, v: Float) {
        val argb = android.graphics.Color.HSVToColor(floatArrayOf(h, s, v))
        hexInput = argbToHexString(argb)
        hexError = false
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = title,
                fontFamily = SpaceGroteskFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp
            )
        },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Live color preview (splits into 2 zebra tones when editing zebra)
                if (isZebraEditor) {
                    val (lightTone, darkTone) = zebraRowTones(previewColor)
                    val lightInk = if (lightTone.luminance() > 0.45f) TextPrimary else Color.White
                    val darkInk = if (darkTone.luminance() > 0.45f) TextPrimary else Color.White
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .border(1.5.dp, BorderSlate, RoundedCornerShape(10.dp))
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(28.dp)
                                .background(lightTone),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "Tom claro  •  ${argbToHexString(lightTone.toArgbCompat())}",
                                color = lightInk,
                                fontFamily = JetBrainsMonoFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 11.sp
                            )
                        }
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(28.dp)
                                .background(darkTone),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "Tom escuro  •  ${argbToHexString(darkTone.toArgbCompat())}",
                                color = darkInk,
                                fontFamily = JetBrainsMonoFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 11.sp
                            )
                        }
                    }
                } else {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(44.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(previewColor)
                            .border(1.5.dp, BorderSlate, RoundedCornerShape(10.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = argbToHexString(previewArgb),
                            color = previewInk,
                            fontFamily = JetBrainsMonoFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp
                        )
                    }
                }

                // Interactive 2D Saturation / Brightness tone picker window ("janelinha de tom")
                Text(
                    text = "Escolhe o tom desejado:",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextSecondary
                )
                TonePickerPanel(
                    hue = hue,
                    sat = sat,
                    value = value,
                    onPick = { newSat, newVal ->
                        sat = newSat
                        value = newVal
                        syncHexFromHsv(hue, newSat, newVal)
                    }
                )

                // Rainbow Hue bar
                HueSliderBar(
                    hue = hue,
                    onPickHue = { newHue ->
                        hue = newHue
                        syncHexFromHsv(newHue, sat, value)
                    }
                )

                OutlinedTextField(
                    value = hexInput,
                    onValueChange = { raw ->
                        val cleaned = raw.uppercase().take(7)
                        hexInput = cleaned
                        val parsed = parseHexColor(cleaned)
                        if (parsed != null) {
                            val hsv = FloatArray(3)
                            android.graphics.Color.colorToHSV(parsed, hsv)
                            hue = hsv[0]
                            sat = hsv[1]
                            value = hsv[2]
                            hexError = false
                        } else {
                            hexError = cleaned.isNotEmpty()
                        }
                    },
                    label = { Text("Código Hex (#RRGGBB)") },
                    singleLine = true,
                    isError = hexError,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("color_editor_hex_input")
                )

                val rInt = (previewArgb shr 16) and 0xFF
                val gInt = (previewArgb shr 8) and 0xFF
                val bInt = previewArgb and 0xFF
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    RgbChip(label = "R", value = rInt, color = Color(0xFFDC2626))
                    RgbChip(label = "G", value = gInt, color = Color(0xFF16A34A))
                    RgbChip(label = "B", value = bInt, color = Color(0xFF2563EB))
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onConfirm(previewArgb) },
                colors = ButtonDefaults.buttonColors(containerColor = ActionBlue),
                modifier = Modifier.testTag("color_editor_apply_btn")
            ) {
                Text("Aplicar", fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancelar")
            }
        }
    )
}

@Composable
private fun TonePickerPanel(
    hue: Float,
    sat: Float,
    value: Float,
    onPick: (Float, Float) -> Unit
) {
    val currentOnPick by rememberUpdatedState(onPick)
    val hueColor = Color(android.graphics.Color.HSVToColor(floatArrayOf(hue, 1f, 1f)))

    Canvas(
        modifier = Modifier
            .fillMaxWidth()
            .height(168.dp)
            .clip(RoundedCornerShape(10.dp))
            .border(1.5.dp, BorderSlate, RoundedCornerShape(10.dp))
            .pointerInput(Unit) {
                detectTapGestures { pos ->
                    val s = (pos.x / size.width.toFloat()).coerceIn(0f, 1f)
                    val v = (1f - pos.y / size.height.toFloat()).coerceIn(0f, 1f)
                    currentOnPick(s, v)
                }
            }
            .pointerInput(Unit) {
                detectDragGestures { change, _ ->
                    change.consume()
                    val s = (change.position.x / size.width.toFloat()).coerceIn(0f, 1f)
                    val v = (1f - change.position.y / size.height.toFloat()).coerceIn(0f, 1f)
                    currentOnPick(s, v)
                }
            }
            .testTag("color_tone_picker_panel")
    ) {
        // Horizontal Saturation gradient: white -> pure hue
        drawRect(
            brush = Brush.horizontalGradient(listOf(Color.White, hueColor))
        )
        // Vertical Value gradient: transparent -> black
        drawRect(
            brush = Brush.verticalGradient(listOf(Color.Transparent, Color.Black))
        )
        // Selection crosshair circle
        val cx = (sat * size.width).coerceIn(0f, size.width)
        val cy = ((1f - value) * size.height).coerceIn(0f, size.height)
        drawCircle(
            color = Color.Black.copy(alpha = 0.65f),
            radius = 11.dp.toPx(),
            center = Offset(cx, cy),
            style = Stroke(width = 3.dp.toPx())
        )
        drawCircle(
            color = Color.White,
            radius = 9.dp.toPx(),
            center = Offset(cx, cy),
            style = Stroke(width = 2.5.dp.toPx())
        )
    }
}

@Composable
private fun HueSliderBar(
    hue: Float,
    onPickHue: (Float) -> Unit
) {
    val currentOnPickHue by rememberUpdatedState(onPickHue)
    val hueColors = remember {
        listOf(
            Color(0xFFFF0000),
            Color(0xFFFFFF00),
            Color(0xFF00FF00),
            Color(0xFF00FFFF),
            Color(0xFF0000FF),
            Color(0xFFFF00FF),
            Color(0xFFFF0000)
        )
    }

    Canvas(
        modifier = Modifier
            .fillMaxWidth()
            .height(28.dp)
            .clip(RoundedCornerShape(14.dp))
            .border(1.5.dp, BorderSlate, RoundedCornerShape(14.dp))
            .pointerInput(Unit) {
                detectTapGestures { pos ->
                    val h = ((pos.x / size.width.toFloat()).coerceIn(0f, 1f)) * 360f
                    currentOnPickHue(h)
                }
            }
            .pointerInput(Unit) {
                detectDragGestures { change, _ ->
                    change.consume()
                    val h = ((change.position.x / size.width.toFloat()).coerceIn(0f, 1f)) * 360f
                    currentOnPickHue(h)
                }
            }
            .testTag("color_hue_slider_bar")
    ) {
        drawRect(brush = Brush.horizontalGradient(hueColors))
        val tx = ((hue / 360f).coerceIn(0f, 1f) * size.width)
        val ty = size.height / 2f
        drawCircle(
            color = Color.Black.copy(alpha = 0.6f),
            radius = 11.dp.toPx(),
            center = Offset(tx, ty),
            style = Stroke(width = 3.dp.toPx())
        )
        drawCircle(
            color = Color.White,
            radius = 9.dp.toPx(),
            center = Offset(tx, ty),
            style = Stroke(width = 2.5.dp.toPx())
        )
    }
}

@Composable
private fun RgbChip(label: String, value: Int, color: Color) {
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(6.dp))
            .background(SurfaceSubtle)
            .border(1.dp, BorderLight, RoundedCornerShape(6.dp))
            .padding(horizontal = 10.dp, vertical = 4.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(text = label, color = color, fontWeight = FontWeight.Bold, fontSize = 11.sp)
        Text(
            text = value.toString(),
            color = TextPrimary,
            fontFamily = JetBrainsMonoFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 11.sp
        )
    }
}

private fun argbToHexString(argb: Int): String = "#%06X".format(argb and 0xFFFFFF)

private fun parseHexColor(raw: String): Int? {
    val clean = raw.trim().removePrefix("#")
    if (clean.length != 6) return null
    return clean.toLongOrNull(16)?.let { (0xFF000000L or it).toInt() }
}

@Composable
private fun ColorThemePreviewCard(state: FutsalUiState) {
    val courtBorder = if (state.courtColor == CourtWoodLight) {
        CourtBorderWood
    } else {
        lerp(state.courtColor, Color.Black, 0.36f)
    }
    val (gkFill, gkInk) = jerseyColorsForSlot(
        slotIndex = 0,
        isGr = true,
        fieldColor = state.fieldJerseyColor,
        gkColor = state.gkJerseyColor,
        benchColor = state.benchJerseyColor
    )
    val (fieldFill, fieldInk) = jerseyColorsForSlot(
        slotIndex = 1,
        isGr = false,
        fieldColor = state.fieldJerseyColor,
        gkColor = state.gkJerseyColor,
        benchColor = state.benchJerseyColor
    )
    val (benchFill, benchInk) = jerseyColorsForSlot(
        slotIndex = 5,
        isGr = false,
        fieldColor = state.fieldJerseyColor,
        gkColor = state.gkJerseyColor,
        benchColor = state.benchJerseyColor
    )
    val topBarInk = if (state.primaryColor.luminance() > 0.55f) TextPrimary else Color.White
    val (zebraLight, zebraDark) = zebraRowTones(state.benchZebraColor)
    val zebraLightInk = if (zebraLight.luminance() > 0.45f) TextPrimary else Color.White
    val zebraDarkInk = if (zebraDark.luminance() > 0.45f) TextPrimary else Color.White

    val sbTextFont = state.scoreboardTextFont.toFontFamily()
    val sbNumFont = state.scoreboardNumberFont.toFontFamily()
    val plTextFont = state.playerTextFont.toFontFamily()
    val plNumFont = state.playerNumberFont.toFontFamily()

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = state.backgroundColor),
        shape = RoundedCornerShape(10.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, BorderSlate)
    ) {
        Column {
            // Compact mini top bar preview
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(state.primaryColor)
                    .padding(horizontal = 10.dp, vertical = 4.dp)
            ) {
                Text(
                    text = "PRÉ-VISUALIZAÇÃO",
                    color = topBarInk,
                    fontFamily = SpaceGroteskFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 9.5.sp
                )
            }

            Column(
                modifier = Modifier.padding(8.dp),
                verticalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                // Compact mini LED bar
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(6.dp))
                        .background(Brush.verticalGradient(listOf(LedBgTop, LedBgBottom)))
                        .border(1.dp, LedBorder, RoundedCornerShape(6.dp))
                        .padding(horizontal = 10.dp, vertical = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = state.homeName,
                        color = Color.White,
                        fontFamily = sbTextFont,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 9.5.sp,
                        maxLines = 1
                    )
                    Text(
                        text = "02",
                        color = state.ledColor,
                        fontFamily = sbNumFont,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp
                    )
                    Text(
                        text = "12:34",
                        color = state.ledColor,
                        fontFamily = sbNumFont,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp
                    )
                    Text(
                        text = "01",
                        color = state.ledColor,
                        fontFamily = sbNumFont,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp
                    )
                    Text(
                        text = state.awayName,
                        color = Color.White,
                        fontFamily = sbTextFont,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 9.5.sp,
                        maxLines = 1
                    )
                }

                // Side-by-side compact court jersey strip + mini zebra bench rows
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(6.dp))
                            .background(state.courtColor)
                            .border(1.5.dp, courtBorder, RoundedCornerShape(6.dp))
                            .padding(horizontal = 6.dp, vertical = 4.dp),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        MiniJerseyPreview(number = "1", label = "GR", fill = gkFill, ink = gkInk, numFont = plNumFont)
                        MiniJerseyPreview(number = "10", label = "Cmp", fill = fieldFill, ink = fieldInk, numFont = plNumFont)
                        MiniJerseyPreview(number = "4", label = "Bnc", fill = benchFill, ink = benchInk, numFont = plNumFont)
                    }

                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(6.dp))
                            .border(1.dp, BorderSlate, RoundedCornerShape(6.dp))
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(zebraLight)
                                .padding(horizontal = 6.dp, vertical = 3.dp),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("#4 NUNO", fontSize = 9.5.sp, fontFamily = plTextFont, fontWeight = FontWeight.Bold, color = zebraLightInk, maxLines = 1)
                            Text("04:12", fontSize = 9.5.sp, fontFamily = plNumFont, fontWeight = FontWeight.Bold, color = zebraLightInk.copy(alpha = 0.85f))
                        }
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(zebraDark)
                                .padding(horizontal = 6.dp, vertical = 3.dp),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("#14 GONÇ.", fontSize = 9.5.sp, fontFamily = plTextFont, fontWeight = FontWeight.Bold, color = zebraDarkInk, maxLines = 1)
                            Text("03:45", fontSize = 9.5.sp, fontFamily = plNumFont, fontWeight = FontWeight.Bold, color = zebraDarkInk.copy(alpha = 0.85f))
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun FontSettingsCard(
    state: FutsalUiState,
    onSetScoreboardTextFont: (TextFontStyle) -> Unit,
    onSetScoreboardNumberFont: (NumberFontStyle) -> Unit,
    onSetPlayerTextFont: (TextFontStyle) -> Unit,
    onSetPlayerNumberFont: (NumberFontStyle) -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = SurfaceWhite),
        shape = RoundedCornerShape(10.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Tipos de Letra & Números",
                    fontFamily = SpaceGroteskFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    color = TextPrimary
                )
                Text(
                    text = "Desliza →",
                    fontSize = 10.sp,
                    color = TextMuted
                )
            }

            Spacer(modifier = Modifier.height(4.dp))

            Text("Placar — Letras", fontWeight = FontWeight.Bold, fontSize = 11.sp, color = TextSecondary)
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                TextFontStyle.entries.forEach { fontOpt ->
                    FontOptionChip(
                        label = fontOpt.label,
                        sample = "AB",
                        fontFamily = fontOpt.toFontFamily(),
                        selected = state.scoreboardTextFont == fontOpt,
                        testTag = "font_sb_text_${fontOpt.name.lowercase()}",
                        onClick = { onSetScoreboardTextFont(fontOpt) }
                    )
                }
            }

            ColorSectionDivider()

            Text("Placar — Números", fontWeight = FontWeight.Bold, fontSize = 11.sp, color = TextSecondary)
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                NumberFontStyle.entries.forEach { fontOpt ->
                    FontOptionChip(
                        label = fontOpt.label,
                        sample = "12",
                        fontFamily = fontOpt.toFontFamily(),
                        selected = state.scoreboardNumberFont == fontOpt,
                        testTag = "font_sb_num_${fontOpt.name.lowercase()}",
                        onClick = { onSetScoreboardNumberFont(fontOpt) }
                    )
                }
            }

            ColorSectionDivider()

            Text("Atletas — Letras", fontWeight = FontWeight.Bold, fontSize = 11.sp, color = TextSecondary)
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                TextFontStyle.entries.forEach { fontOpt ->
                    FontOptionChip(
                        label = fontOpt.label,
                        sample = "AB",
                        fontFamily = fontOpt.toFontFamily(),
                        selected = state.playerTextFont == fontOpt,
                        testTag = "font_pl_text_${fontOpt.name.lowercase()}",
                        onClick = { onSetPlayerTextFont(fontOpt) }
                    )
                }
            }

            ColorSectionDivider()

            Text("Atletas — Números", fontWeight = FontWeight.Bold, fontSize = 11.sp, color = TextSecondary)
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                NumberFontStyle.entries.forEach { fontOpt ->
                    FontOptionChip(
                        label = fontOpt.label,
                        sample = "10",
                        fontFamily = fontOpt.toFontFamily(),
                        selected = state.playerNumberFont == fontOpt,
                        testTag = "font_pl_num_${fontOpt.name.lowercase()}",
                        onClick = { onSetPlayerNumberFont(fontOpt) }
                    )
                }
            }
        }
    }
}

@Composable
private fun FontOptionChip(
    label: String,
    sample: String,
    fontFamily: FontFamily,
    selected: Boolean,
    testTag: String,
    onClick: () -> Unit
) {
    val primary = MaterialTheme.colorScheme.primary
    val bg = if (selected) primary else SurfaceSubtle
    val border = if (selected) primary else BorderSlate
    val textColor = if (selected) {
        if (primary.luminance() > 0.55f) TextPrimary else Color.White
    } else {
        TextPrimary
    }
    Box(
        modifier = Modifier
            .minimumInteractiveComponentSize()
            .clickable { onClick() }
            .testTag(testTag),
        contentAlignment = Alignment.Center
    ) {
        Row(
            modifier = Modifier
                .clip(RoundedCornerShape(7.dp))
                .background(bg)
                .border(1.dp, border, RoundedCornerShape(7.dp))
                .padding(horizontal = 7.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = sample,
                color = textColor,
                fontFamily = fontFamily,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 12.5.sp
            )
            Text(
                text = label,
                color = textColor.copy(alpha = if (selected) 0.95f else 0.78f),
                fontSize = 10.sp,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun MiniJerseyPreview(
    number: String,
    label: String,
    fill: Color,
    ink: Color,
    numFont: FontFamily = SpaceGroteskFontFamily
) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        JerseyBadge(
            number = number,
            jerseyColor = fill,
            textColor = ink,
            width = 28.dp,
            height = 26.dp,
            fontSize = 10.sp,
            numberFontFamily = numFont
        )
        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(4.dp))
                .background(Color(0xD90F172A))
                .padding(horizontal = 4.dp, vertical = 0.5.dp)
        ) {
            Text(
                text = label,
                color = Color.White,
                fontSize = 8.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
private fun ColorSectionDivider() {
    HorizontalDivider(
        modifier = Modifier.padding(vertical = 3.dp),
        thickness = 0.8.dp,
        color = BorderLight
    )
}

@Composable
private fun ColorSection(
    title: String,
    colors: List<Color>,
    selectedArgb: Int,
    onSelect: (Int) -> Unit,
    onEditCustom: () -> Unit,
    tagPrefix: String,
    extraContent: (@Composable () -> Unit)? = null
) {
    val isCustomActive = colors.none { it.toArgbCompat() == selectedArgb }

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = title,
            fontWeight = FontWeight.Bold,
            fontSize = 11.5.sp,
            color = TextSecondary,
            modifier = Modifier.weight(1f)
        )
        Text(
            text = argbToHexString(selectedArgb),
            fontFamily = JetBrainsMonoFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 9.5.sp,
            color = TextMuted
        )
    }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(0.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        colors.forEachIndexed { idx, color ->
            val argb = color.toArgbCompat()
            ColorSwatchCircle(
                color = color,
                selected = selectedArgb == argb,
                onClick = { onSelect(argb) },
                testTag = "swatch_${tagPrefix}_$idx"
            )
        }
        EditCustomColorCircle(
            activeColor = if (isCustomActive) Color(selectedArgb) else null,
            onClick = onEditCustom,
            testTag = "edit_${tagPrefix}_color_btn"
        )
    }
    extraContent?.invoke()
}

@Composable
private fun EditCustomColorCircle(
    activeColor: Color?,
    onClick: () -> Unit,
    testTag: String
) {
    val bg = activeColor ?: SurfaceSubtle
    val iconTint = if (activeColor != null) {
        if (activeColor.luminance() > 0.5f) TextPrimary else Color.White
    } else {
        TextSecondary
    }
    Box(
        modifier = Modifier
            .minimumInteractiveComponentSize()
            .clickable { onClick() }
            .testTag(testTag),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .size(28.dp)
                .clip(CircleShape)
                .background(bg)
                .border(
                    width = if (activeColor != null) 2.5.dp else 1.2.dp,
                    color = if (activeColor != null) TextPrimary else BorderSlate,
                    shape = CircleShape
                ),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Filled.Edit,
                contentDescription = "Editar cor personalizada",
                tint = iconTint,
                modifier = Modifier.size(14.dp)
            )
        }
    }
}

@Composable
private fun ColorSwatchCircle(
    color: Color,
    selected: Boolean,
    onClick: () -> Unit,
    testTag: String
) {
    val checkTint = if (color.luminance() > 0.5f) TextPrimary else Color.White
    Box(
        modifier = Modifier
            .minimumInteractiveComponentSize()
            .clickable { onClick() }
            .testTag(testTag),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .size(28.dp)
                .clip(CircleShape)
                .background(color)
                .border(
                    width = if (selected) 2.5.dp else 1.2.dp,
                    color = if (selected) TextPrimary else BorderSlate,
                    shape = CircleShape
                ),
            contentAlignment = Alignment.Center
        ) {
            if (selected) {
                Icon(
                    imageVector = Icons.Filled.Check,
                    contentDescription = "Cor selecionada",
                    tint = checkTint,
                    modifier = Modifier.size(14.dp)
                )
            }
        }
    }
}

@Composable
fun TutorialScreen(modifier: Modifier = Modifier) {
    val sections = listOf(
        "1. Barra Superior (Emblema, Jornada, Quadra/Lista & Backup)" to
            "Toca no emblema central para escolher a foto do teu clube. À esquerda, ao lado de MENU, tens o botão (i) para definir o número da Jornada e a Data do jogo (integrados automaticamente no Mapa Oficial, PDF e WhatsApp). À direita, ao lado do ícone de Backup, no ecrã de jogo tens o botão Lista/Quadra para ocultar a meia quadra e mostrar os 5 atletas em campo também em lista (toca outra vez para voltar à meia quadra).",
        "2. Placar Digital & Cronómetro" to
            "Toca nos nomes das equipas para editar e usa o menu Visitado/Visitante para indicar se jogas em casa ou fora. Usa + e − nos golos — o botão − sincroniza automaticamente e anula o último golo desse período no registo de Marcadores e na contagem do atleta. Toca nas bolinhas de faltas (as 4 primeiras acendem e a 5.ª fica vermelha com aviso 10M!). No centro, alterna entre 1ª e 2ª PARTE, usa INICIAR (verde) / PAUSA (vermelho) e ↺ para zerar o relógio da parte atual.",
        "3. Meia Quadra, Sistemas Táticos & Modo Lista (EM CAMPO 5)" to
            "Na meia quadra, a camisola amarela é o Guarda-Redes titular e as 4 verdes são os jogadores de campo. No canto superior esquerdo da quadra tens um pequeno botão discreto com o símbolo tático para mudar a disposição da equipa (1-2-1 Losango, 2-2 Quadrado, 3-1, 4-0, 1-1-2 Sistema Y e 5x4 GR-Linha) e ainda 2 espaços personalizáveis (Pers. 1 e Pers. 2) onde podes tocar em Ajustar e arrastar livremente os 5 atletas na quadra. Toca na bolinha ⚽ na manga para somar golo ou arrasta qualquer camisola para trocar com um suplente (ou com outro titular). Quando ativas o Modo Lista no topo, a meia quadra fica oculta e os 5 atletas em campo aparecem em lista num cartão verde (EM CAMPO 5) com todas as funções mantidas: camisola e número, posição adaptada ao sistema tático, contador de golos, +⚽, cartões 🟨 / 🟥, tempo em direto, toque para selecionar e arrastar para substituir.",
        "4. Cartões Disciplinares (🟨 / 🟥) e +⚽" to
            "Tanto nos 5 em campo (Modo Lista) como nas linhas de Suplentes, toca em +⚽ para somar golo ao atleta ou em 🟨 / 🟥 para acender o cartão e destacar a linha.",
        "5. Design do Placar (☰ MENU)" to
            "Escolhe entre 6 modelos visuais de placar (LED Clássico, Estádio VS, Arena Pro Split, Transmissão TV, Clean/Claro e Pavilhão Neon). Todos mantêm o cronómetro, faltas, Visitado/Visitante, jornada/data e golos sincronizados.",
        "6. Cores & Tipos de Letra (☰ MENU)" to
            "Personaliza as cores da app (barra, fundo, efeito zebra, meia quadra, camisolas de campo/GR/banco e dígitos LED) e escolhe separadamente o tipo de letra e de número para o placar e para os atletas — com pré-visualização em direto.",
        "7. Esquemas Táticos (☰ MENU)" to
            "Organiza os teus esquemas em 4 secções: Cantos, Lançamentos, Livres e S. Pressão. Podes importar imagens (otimizadas automaticamente para o menor formato entre WebP/JPEG) e documentos PDF com visualizador em ecrã inteiro.",
        "8. Presenças, Convocados & Tempo Seguido (☰ MENU)" to
            "Usa o cadeado geral ou os individuais para editar números, marcar quem é GR e editar nomes. Marca ✔ (Presente), J (Justificada) ou ✖ (Falta), seleciona até 14 convocados e em cada convocado usa o ícone de relógio (Tempo seguido) para definir o limite em campo (ou aplicar a todos). Assim que o atleta atingir esse tempo seguido, pisca com sinal luminoso na meia quadra e no Modo Lista até sair! Toca em Passar Convocados p/ Jogo (o 1.º GR vai para a camisola amarela e o 2.º GR para o banco).",
        "9. Contactos & Emergência" to
            "Separador independente com chamada direta num toque (112, SNS 24, Ligar e Emergência) e Folha Oficial A4. Em tablets sem cartão SIM, usa o ícone de QR Code em cada número (qualquer telemóvel aponta a câmara e liga logo) ou o botão BT no topo para ligar tablet e telemóvel por Bluetooth (com a app aberta nos dois aparelhos).",
        "10. Relatório Final (1.ª & 2.ª Parte), WhatsApp & Backup Total" to
            "A Folha Oficial e o WhatsApp juntam automaticamente os parciais da 1.ª Parte, 2.ª Parte, Totais Finais e Marcadores. Usa o ícone de disquete no topo (Backup Total) para guardar ou restaurar uma cópia JSON completa de todos os teus dados, cores, letras e preferências."
    )

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = SurfaceWhite),
                shape = RoundedCornerShape(12.dp)
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "Guia Completo de Botões e Funções",
                        fontFamily = SpaceGroteskFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 17.sp,
                        color = MaterialTheme.colorScheme.primary
                    )
                    sections.forEach { (title, body) ->
                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(title, fontWeight = FontWeight.Bold, fontSize = 13.sp, color = TextPrimary)
                            Text(body, fontSize = 13.sp, color = TextSecondary, lineHeight = 19.sp)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun PrivacyPolicyScreen(modifier: Modifier = Modifier) {
    val paragraphs = listOf(
        "Última atualização" to
            "31 de dezembro de 2026 — Aplicação Futsal Tático Pro",
        "1. Armazenamento 100% Local e Offline" to
            "A aplicação Futsal Tático Pro foi concebida para funcionar integralmente no dispositivo do utilizador. Todos os dados inseridos (nomes de atletas, convocatórias, estatísticas de jogo, limites de tempo seguido, presenças, esquemas táticos, preferências visuais e contactos de emergência) são guardados exclusivamente na base de dados local do telemóvel ou tablet.",
        "2. Zero Recolha, Publicidade ou Venda de Dados" to
            "O programador não recolhe, não transmite para servidores próprios, não vende, não partilha com terceiros nem utiliza publicidade ou rastreadores. Nenhum dado pessoal ou desportivo sai do dispositivo para o programador.",
        "3. Permissões e Funcionalidades do Dispositivo" to
            "• Bluetooth (Dispositivos próximos): utilizado exclusivamente na funcionalidade opcional Tablet ↔ Telemóvel para listar aparelhos já emparelhados nas definições do Android e enviar um número selecionado para o marcador telefónico do telemóvel. Não recolhe localização nem dados externos.\n• Ficheiros e Imagens (seletor do Android): acedidos apenas quando o utilizador escolhe um emblema, importa imagens/PDFs para Esquemas Táticos ou exporta/importa um Backup Total JSON.\n• Códigos QR e Marcador Telefónico: os códigos QR de chamada são gerados localmente no aparelho. Tocar em ligar apenas abre o marcador nativo do Android (a app não realiza chamadas ocultas nem acede ao registo de chamadas).\n• Partilha e Impressão: exportações para WhatsApp, partilha do sistema e impressão PDF são sempre iniciadas manualmente pelo utilizador.",
        "4. Cópias de Segurança (Backups)" to
            "As cópias JSON criadas em Backup Total ficam sob controlo exclusivo do utilizador. Além disso, o sistema Android pode efetuar cópia de segurança automática dos dados da app para a própria conta Google do utilizador, conforme as definições de privacidade do dispositivo.",
        "5. Dados de Menores, Contactos e Notas Médicas (RGPD)" to
            "Os contactos telefónicos e notas médicas introduzidos em Contactos & Emergência destinam-se apenas ao uso privado da equipa técnica em contexto de treino ou competição. Cabe ao utilizador, treinador ou clube garantir que possui autorização/consentimento adequado para registar esses dados e proteger cópias exportadas ou partilhadas.",
        "6. Retenção e Eliminação de Dados" to
            "Os dados permanecem apenas no dispositivo enquanto o utilizador o pretender. É possível apagar todos os registos a qualquer momento através dos botões de limpeza da própria aplicação, limpando os dados da app nas definições do Android ou desinstalando a aplicação.",
        "7. Alterações a Esta Política" to
            "Esta Política de Privacidade pode ser atualizada sempre que sejam adicionadas novas funcionalidades relevantes. A versão mais recente estará sempre disponível neste ecrã.",
        "8. Contacto do Responsável" to
            "Para dúvidas ou pedidos relacionados com esta Política de Privacidade, contacta o programador através de: liciniocarlos5@gmail.com"
    )

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = SurfaceWhite),
                shape = RoundedCornerShape(12.dp)
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "Política de Privacidade",
                        fontFamily = SpaceGroteskFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 17.sp,
                        color = MaterialTheme.colorScheme.primary
                    )
                    paragraphs.forEach { (title, body) ->
                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(title, fontWeight = FontWeight.Bold, fontSize = 13.sp, color = TextPrimary)
                            Text(body, fontSize = 13.sp, color = TextSecondary, lineHeight = 19.sp)
                        }
                    }
                }
            }
        }
    }
}
