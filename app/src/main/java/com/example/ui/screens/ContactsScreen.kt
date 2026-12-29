package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.LocalHospital
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.LockOpen
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.ContactEntry
import com.example.data.FutsalUiState
import com.example.ui.theme.ActionBlue
import com.example.ui.theme.ActionCyan
import com.example.ui.theme.ActionGreen
import com.example.ui.theme.ActionRed
import com.example.ui.theme.BorderLight
import com.example.ui.theme.BorderSlate
import com.example.ui.theme.SpaceGroteskFontFamily
import com.example.ui.theme.SurfaceSubtle
import com.example.ui.theme.SurfaceWhite
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.util.ReportGenerator

@Composable
fun ContactsScreen(
    state: FutsalUiState,
    onToggleLock: (Int) -> Unit,
    onUpdateContact: (slot: Int, name: String?, relation: String?, phone1: String?, phone2: String?, notes: String?) -> Unit,
    onClearAll: () -> Unit,
    onOpenOfficialSheet: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var showClearDialog by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(10.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        item(key = "header") {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = SurfaceWhite),
                shape = RoundedCornerShape(12.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(modifier = Modifier.padding(10.dp)) {
                    Text(
                        text = "Contactos & Emergência (Independente)",
                        color = TextPrimary,
                        fontFamily = SpaceGroteskFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp
                    )
                    Spacer(modifier = Modifier.height(8.dp))

                    // Emergency quick dial buttons
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        DualShareButton(
                            label = "LIGAR 112",
                            icon = Icons.Filled.Warning,
                            color = ActionRed,
                            onClick = { ReportGenerator.dialPhone(context, "112") },
                            testTag = "dial_112_btn",
                            modifier = Modifier.weight(1f)
                        )
                        DualShareButton(
                            label = "SNS 24",
                            icon = Icons.Filled.LocalHospital,
                            color = ActionCyan,
                            onClick = { ReportGenerator.dialPhone(context, "808242424") },
                            testTag = "dial_sns24_btn",
                            modifier = Modifier.weight(1f)
                        )
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        DualShareButton(
                            label = "WhatsApp",
                            icon = Icons.Outlined.Share,
                            color = ActionGreen,
                            onClick = {
                                val txt = ReportGenerator.buildContactsWhatsAppText(state.contacts)
                                ReportGenerator.shareToWhatsApp(context, txt)
                            },
                            testTag = "contacts_wa_btn",
                            modifier = Modifier.weight(1f)
                        )
                        DualShareButton(
                            label = "Folha",
                            icon = Icons.Outlined.Description,
                            color = ActionBlue,
                            onClick = onOpenOfficialSheet,
                            testTag = "contacts_sheet_btn",
                            modifier = Modifier.weight(1f)
                        )
                        DualShareButton(
                            label = "Limpar",
                            icon = Icons.Outlined.DeleteOutline,
                            color = ActionRed,
                            onClick = { showClearDialog = true },
                            testTag = "contacts_clear_btn",
                            modifier = Modifier.weight(0.9f)
                        )
                    }
                }
            }
        }

        items(state.contacts, key = { it.slot }) { contact ->
            ContactCard(
                contact = contact,
                onToggleLock = { onToggleLock(contact.slot) },
                onUpdate = { n, r, p1, p2, obs -> onUpdateContact(contact.slot, n, r, p1, p2, obs) },
                onDial = { num -> ReportGenerator.dialPhone(context, num) }
            )
        }
    }

    if (showClearDialog) {
        AlertDialog(
            onDismissRequest = { showClearDialog = false },
            title = { Text("Limpar contactos?") },
            text = { Text("Todos os contactos de emergência serão apagados localmente.") },
            confirmButton = {
                TextButton(onClick = {
                    showClearDialog = false
                    onClearAll()
                }) {
                    Text("Limpar", color = ActionRed, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showClearDialog = false }) {
                    Text("Cancelar")
                }
            }
        )
    }
}

@Composable
private fun ContactCard(
    contact: ContactEntry,
    onToggleLock: () -> Unit,
    onUpdate: (String?, String?, String?, String?, String?) -> Unit,
    onDial: (String) -> Unit
) {
    val editable = !contact.locked
    val fieldBg = if (editable) SurfaceWhite else SurfaceSubtle

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = SurfaceWhite),
        shape = RoundedCornerShape(10.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, BorderLight, RoundedCornerShape(10.dp))
                .padding(8.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                InlineField(
                    value = contact.name,
                    placeholder = "Nome / Nº Atleta",
                    enabled = editable,
                    bg = fieldBg,
                    bold = true,
                    onValueChange = { onUpdate(it, null, null, null, null) },
                    modifier = Modifier.weight(1.4f)
                )
                InlineField(
                    value = contact.relation,
                    placeholder = "Relação",
                    enabled = editable,
                    bg = fieldBg,
                    onValueChange = { onUpdate(null, it, null, null, null) },
                    modifier = Modifier.weight(1f)
                )
                Box(
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .clickable { onToggleLock() }
                        .semantics { contentDescription = if (editable) "Guardar contacto" else "Editar contacto" },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (editable) Icons.Filled.LockOpen else Icons.Filled.Lock,
                        contentDescription = null,
                        tint = if (editable) MaterialTheme.colorScheme.primary else TextMuted,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            // Phone 1 row
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                InlineField(
                    value = contact.phone1,
                    placeholder = "Tel. Principal",
                    enabled = editable,
                    bg = fieldBg,
                    keyboardType = KeyboardType.Phone,
                    onValueChange = { onUpdate(null, null, it, null, null) },
                    modifier = Modifier.weight(1f)
                )
                if (contact.phone1.isNotBlank()) {
                    SmallCallButton(
                        label = "Ligar",
                        color = ActionGreen,
                        onClick = { onDial(contact.phone1) }
                    )
                }
            }

            // Phone 2 (emergency) row
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                InlineField(
                    value = contact.phone2,
                    placeholder = "Tel. Emergência",
                    enabled = editable,
                    bg = fieldBg,
                    keyboardType = KeyboardType.Phone,
                    onValueChange = { onUpdate(null, null, null, it, null) },
                    modifier = Modifier.weight(1f)
                )
                if (contact.phone2.isNotBlank()) {
                    SmallCallButton(
                        label = "Emerg.",
                        color = ActionRed,
                        onClick = { onDial(contact.phone2) }
                    )
                }
            }

            InlineField(
                value = contact.notes,
                placeholder = "Observações médicas / Alergias",
                enabled = editable,
                bg = fieldBg,
                onValueChange = { onUpdate(null, null, null, null, it) },
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@Composable
private fun InlineField(
    value: String,
    placeholder: String,
    enabled: Boolean,
    bg: Color,
    bold: Boolean = false,
    keyboardType: KeyboardType = KeyboardType.Text,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(6.dp))
            .background(bg)
            .border(1.dp, BorderSlate, RoundedCornerShape(6.dp))
            .padding(horizontal = 8.dp, vertical = 8.dp)
    ) {
        if (value.isEmpty()) {
            Text(text = placeholder, color = TextMuted, fontSize = 12.sp, maxLines = 1)
        }
        BasicTextField(
            value = value,
            onValueChange = onValueChange,
            enabled = enabled,
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
            textStyle = TextStyle(
                color = if (enabled) TextPrimary else TextSecondary,
                fontWeight = if (bold) FontWeight.Bold else FontWeight.Normal,
                fontSize = 12.sp
            ),
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Composable
private fun SmallCallButton(
    label: String,
    color: Color,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .minimumInteractiveComponentSize()
            .clip(RoundedCornerShape(6.dp))
            .background(color)
            .clickable { onClick() }
            .padding(horizontal = 10.dp, vertical = 8.dp),
        contentAlignment = Alignment.Center
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Icon(Icons.Filled.Call, contentDescription = null, tint = Color.White, modifier = Modifier.size(14.dp))
            Text(label, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 11.sp)
        }
    }
}
