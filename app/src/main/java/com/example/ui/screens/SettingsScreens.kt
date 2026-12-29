package com.example.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.FutsalUiState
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
    onResetColors: () -> Unit,
    modifier: Modifier = Modifier
) {
    var editorTarget by remember { mutableStateOf<ColorEditorTarget?>(null) }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item(key = "colors_preview") {
            ColorThemePreviewCard(state = state)
        }

        item(key = "colors_picker") {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = SurfaceWhite),
                shape = RoundedCornerShape(12.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text(
                        text = "Personalizar Cores da App",
                        fontFamily = SpaceGroteskFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 17.sp,
                        color = TextPrimary
                    )
                    Text(
                        text = "Escolhe uma cor rápida ou toca em Editar (lápis) para definir qualquer cor RGB / Hex.",
                        fontSize = 12.sp,
                        color = TextMuted
                    )

                    Spacer(modifier = Modifier.height(14.dp))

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
                            Spacer(modifier = Modifier.height(8.dp))
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(SurfaceSubtle)
                                    .border(1.dp, BorderLight, RoundedCornerShape(8.dp))
                                    .clickable {
                                        onSetSyncZebraWithBackground(!state.syncZebraWithBackground)
                                    }
                                    .padding(horizontal = 10.dp, vertical = 4.dp)
                                    .testTag("sync_zebra_bg_row"),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
                                    Text(
                                        text = "Acompanhar cor do fundo da app",
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 12.sp,
                                        color = TextPrimary
                                    )
                                    Text(
                                        text = "Ao mudar o fundo da app, o efeito zebra assume a mesma cor.",
                                        fontSize = 11.sp,
                                        color = TextMuted,
                                        lineHeight = 14.sp
                                    )
                                }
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

                    Spacer(modifier = Modifier.height(18.dp))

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
                            text = "Repor Cores Originais",
                            fontFamily = SpaceGroteskFontFamily,
                            fontWeight = FontWeight.Bold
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

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = state.backgroundColor),
        shape = RoundedCornerShape(12.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, BorderSlate)
    ) {
        Column {
            // Mini top bar preview
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(state.primaryColor)
                    .padding(horizontal = 12.dp, vertical = 7.dp)
            ) {
                Text(
                    text = "PRÉ-VISUALIZAÇÃO",
                    color = topBarInk,
                    fontFamily = SpaceGroteskFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 11.sp
                )
            }

            Column(
                modifier = Modifier.padding(10.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // Mini LED bar
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(8.dp))
                        .background(Brush.verticalGradient(listOf(LedBgTop, LedBgBottom)))
                        .border(1.dp, LedBorder, RoundedCornerShape(8.dp))
                        .padding(horizontal = 12.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "02",
                        color = state.ledColor,
                        fontFamily = JetBrainsMonoFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp
                    )
                    Text(
                        text = "12:34",
                        color = state.ledColor,
                        fontFamily = JetBrainsMonoFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp
                    )
                    Text(
                        text = "01",
                        color = state.ledColor,
                        fontFamily = JetBrainsMonoFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp
                    )
                }

                // Mini court strip with the 3 jersey previews
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(8.dp))
                        .background(state.courtColor)
                        .border(2.dp, courtBorder, RoundedCornerShape(8.dp))
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    MiniJerseyPreview(number = "1", label = "GR", fill = gkFill, ink = gkInk)
                    MiniJerseyPreview(number = "10", label = "Campo", fill = fieldFill, ink = fieldInk)
                    MiniJerseyPreview(number = "4", label = "Suplente", fill = benchFill, ink = benchInk)
                }

                // Mini zebra bench preview (two tones of the same base color)
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(8.dp))
                        .border(1.dp, BorderSlate, RoundedCornerShape(8.dp))
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(zebraLight)
                            .padding(horizontal = 10.dp, vertical = 4.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("#4 NUNO", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = zebraLightInk)
                        Text("04:12", fontSize = 10.sp, fontFamily = JetBrainsMonoFontFamily, color = zebraLightInk.copy(alpha = 0.85f))
                    }
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(zebraDark)
                            .padding(horizontal = 10.dp, vertical = 4.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("#14 GONÇALO", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = zebraDarkInk)
                        Text("03:45", fontSize = 10.sp, fontFamily = JetBrainsMonoFontFamily, color = zebraDarkInk.copy(alpha = 0.85f))
                    }
                }
            }
        }
    }
}

@Composable
private fun MiniJerseyPreview(
    number: String,
    label: String,
    fill: Color,
    ink: Color
) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        JerseyBadge(
            number = number,
            jerseyColor = fill,
            textColor = ink,
            width = 40.dp,
            height = 38.dp,
            fontSize = 13.sp
        )
        Spacer(modifier = Modifier.height(2.dp))
        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(6.dp))
                .background(Color(0xD90F172A))
                .padding(horizontal = 6.dp, vertical = 1.dp)
        ) {
            Text(
                text = label,
                color = Color.White,
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
private fun ColorSectionDivider() {
    HorizontalDivider(
        modifier = Modifier.padding(vertical = 12.dp),
        thickness = 1.dp,
        color = BorderLight
    )
}

@OptIn(ExperimentalLayoutApi::class)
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
            fontSize = 13.sp,
            color = TextSecondary,
            modifier = Modifier.weight(1f)
        )
        Text(
            text = argbToHexString(selectedArgb),
            fontFamily = JetBrainsMonoFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 10.sp,
            color = TextMuted
        )
    }
    Spacer(modifier = Modifier.height(8.dp))
    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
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
                .size(42.dp)
                .clip(CircleShape)
                .background(bg)
                .border(
                    width = if (activeColor != null) 3.dp else 1.5.dp,
                    color = if (activeColor != null) TextPrimary else BorderSlate,
                    shape = CircleShape
                ),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Filled.Edit,
                contentDescription = "Editar cor personalizada",
                tint = iconTint,
                modifier = Modifier.size(18.dp)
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
                .size(42.dp)
                .clip(CircleShape)
                .background(color)
                .border(
                    width = if (selected) 3.dp else 1.5.dp,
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
                    modifier = Modifier.size(19.dp)
                )
            }
        }
    }
}

@Composable
fun TutorialScreen(modifier: Modifier = Modifier) {
    val sections = listOf(
        "1. Placar LED & Cronómetro" to
            "Toca nos nomes das equipas para editar. Usa + e − nos golos — o botão − sincroniza automaticamente e anula também o último golo desse período no registo de Marcadores e na contagem do jogador. Toca nas bolinhas de faltas (as 4 primeiras acendem a verde e a 5.ª a vermelho para avisar livre de 10m). No centro, toca em 1ª/2ª PARTE para mudar de parte, INICIAR, PAUSA e ↺ para zerar o relógio da parte atual.",
        "2. Meia Quadra & Substituições por Arrastamento" to
            "A camisola amarela é o Guarda-Redes titular e as 4 verdes são os jogadores de campo. Toca na bolinha ⚽ na manga para somar golo ao atleta. Para substituir, arrasta qualquer camisola da quadra até um suplente na lista (ou mantém premido num suplente e arrasta até à posição na quadra). Podes também trocar dois jogadores na quadra. O GR suplente tem camisola vermelha clara e muda automaticamente ao entrar na baliza.",
        "3. Cartões Disciplinares (🟨 / 🟥) e +⚽" to
            "Nas linhas dos suplentes, toca em +⚽ para somar golo ao atleta ou em 🟨 / 🟥 para acender o cartão e destacar a linha do atleta.",
        "4. Presenças & Convocados (☰ MENU)" to
            "Usa o cadeado geral (Editar Todos / Bloquear) ou os cadeados individuais para editar números, marcar quem é GR e editar nomes. Marca ✔ (Presente), J (Justificada) ou ✖ (Falta), seleciona até 14 convocados e toca em Passar Convocados p/ Jogo (o 1.º GR vai para a camisola amarela e o 2.º GR para a vermelha clara no banco).",
        "5. Contactos & Emergência" to
            "Separador independente com chamada direta num toque (112, SNS 24, Ligar e Emergência) e Folha Oficial A4.",
        "6. Relatório Final (1.ª & 2.ª Parte) & WhatsApp" to
            "A Folha Oficial e a partilha por WhatsApp juntam automaticamente os parciais da 1.ª Parte, da 2.ª Parte, os Totais Finais e os Marcadores num único relatório."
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
        "1. Armazenamento 100% Local e Offline" to
            "A aplicação Futsal Tático Pro foi concebida para funcionar integralmente no dispositivo do utilizador. Todos os dados inseridos (nomes de atletas, convocatórias, estatísticas de jogo, presenças e contactos de emergência) são guardados exclusivamente na base de dados local do telemóvel.",
        "2. Zero Recolha ou Partilha Externa" to
            "O programador não recolhe, não transmite, não vende nem tem acesso a qualquer dado pessoal ou desportivo registado na aplicação.",
        "3. Proteção de Dados de Menores & Contactos" to
            "Os contactos telefónicos e notas médicas introduzidos no separador Contactos & Emergência destinam-se apenas ao uso privado e rápido da equipa técnica em contexto de treino ou competição, permanecendo sob controlo exclusivo do utilizador.",
        "4. Eliminação de Dados" to
            "O utilizador pode apagar todos os registos a qualquer momento utilizando os botões de limpeza integrados na aplicação ou limpando os dados da app nas definições do Android."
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
