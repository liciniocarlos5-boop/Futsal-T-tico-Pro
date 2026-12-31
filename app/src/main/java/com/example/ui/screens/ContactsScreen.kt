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
import androidx.compose.material.icons.filled.Bluetooth
import androidx.compose.material.icons.filled.BluetoothConnected
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.LocalHospital
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.LockOpen
import androidx.compose.material.icons.filled.QrCode2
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
import com.example.ui.components.BluetoothBridgeDialog
import com.example.ui.components.ContactQrDialog
import com.example.ui.components.QrContactTarget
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
import com.example.util.BluetoothBridgeMode
import com.example.util.BluetoothBridgeState
import com.example.util.ReportGenerator

@Composable
fun ContactsScreen(
    state: FutsalUiState,
    onToggleLock: (Int) -> Unit,
    onUpdateContact: (slot: Int, name: String?, relation: String?, phone1: String?, phone2: String?, notes: String?) -> Unit,
    onClearAll: () -> Unit,
    onOpenOfficialSheet: () -> Unit,
    bridgeState: BluetoothBridgeState = BluetoothBridgeState(),
    onRequestBtPermission: () -> Unit = {},
    onRequestEnableBt: () -> Unit = {},
    onRefreshBtDevices: () -> Unit = {},
    onStartPhoneListening: () -> Unit = {},
    onConnectTabletToDevice: (address: String, name: String) -> Unit = { _, _ -> },
    onDisconnectBt: () -> Unit = {},
    onSendBtDial: (number: String, label: String) -> Unit = { _, _ -> },
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var showClearDialog by remember { mutableStateOf(false) }
    var showBtDialog by remember { mutableStateOf(false) }
    var qrTarget by remember { mutableStateOf<QrContactTarget?>(null) }

    val smartDial: (String, String) -> Unit = { number, label ->
        if (bridgeState.isConnectedAsTablet) {
            onSendBtDial(number, label)
        } else {
            ReportGenerator.dialPhone(context, number)
        }
    }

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
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Contactos & Emergência",
                            color = TextPrimary,
                            fontFamily = SpaceGroteskFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp,
                            modifier = Modifier.weight(1f)
                        )
                        val btActive = bridgeState.isConnectedAsTablet || bridgeState.mode == BluetoothBridgeMode.CONNECTED_PHONE
                        val btListening = bridgeState.mode == BluetoothBridgeMode.LISTENING_PHONE ||
                            bridgeState.mode == BluetoothBridgeMode.CONNECTING_TABLET
                        val btColor = when {
                            btActive -> ActionGreen
                            btListening -> ActionBlue
                            else -> TextSecondary
                        }
                        Box(
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .clickable {
                                    onRefreshBtDevices()
                                    showBtDialog = true
                                }
                                .testTag("contacts_bt_btn")
                                .semantics {
                                    contentDescription = "Ligação Bluetooth Tablet e Telemóvel"
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Row(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(btColor.copy(alpha = 0.12f))
                                    .border(1.dp, btColor.copy(alpha = 0.6f), RoundedCornerShape(8.dp))
                                    .padding(horizontal = 8.dp, vertical = 5.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = if (btActive) Icons.Filled.BluetoothConnected else Icons.Filled.Bluetooth,
                                    contentDescription = null,
                                    tint = btColor,
                                    modifier = Modifier.size(15.dp)
                                )
                                Text(
                                    text = when {
                                        bridgeState.isConnectedAsTablet -> "BT Tablet"
                                        bridgeState.mode == BluetoothBridgeMode.CONNECTED_PHONE -> "BT Telef."
                                        bridgeState.mode == BluetoothBridgeMode.LISTENING_PHONE -> "À espera"
                                        bridgeState.mode == BluetoothBridgeMode.CONNECTING_TABLET -> "A ligar…"
                                        else -> "BT"
                                    },
                                    color = btColor,
                                    fontFamily = SpaceGroteskFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 11.sp,
                                    maxLines = 1
                                )
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(6.dp))

                    // Emergency quick dial buttons + QR icon
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            modifier = Modifier.weight(1f),
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            DualShareButton(
                                label = "LIGAR 112",
                                icon = Icons.Filled.Warning,
                                color = ActionRed,
                                onClick = { smartDial("112", "Emergência 112") },
                                testTag = "dial_112_btn",
                                modifier = Modifier.weight(1f)
                            )
                            SmallQrIconButton(
                                tint = ActionRed,
                                contentDescription = "QR Code 112",
                                testTag = "qr_112_btn",
                                onClick = {
                                    qrTarget = QrContactTarget(
                                        title = "Emergência 112",
                                        subtitle = "Número europeu de emergência",
                                        phoneNumber = "112"
                                    )
                                }
                            )
                        }
                        Row(
                            modifier = Modifier.weight(1f),
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            DualShareButton(
                                label = "SNS 24",
                                icon = Icons.Filled.LocalHospital,
                                color = ActionCyan,
                                onClick = { smartDial("808242424", "SNS 24") },
                                testTag = "dial_sns24_btn",
                                modifier = Modifier.weight(1f)
                            )
                            SmallQrIconButton(
                                tint = ActionCyan,
                                contentDescription = "QR Code SNS 24",
                                testTag = "qr_sns24_btn",
                                onClick = {
                                    qrTarget = QrContactTarget(
                                        title = "SNS 24",
                                        subtitle = "Linha de saúde",
                                        phoneNumber = "808242424"
                                    )
                                }
                            )
                        }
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
                isBtConnectedTablet = bridgeState.isConnectedAsTablet,
                onToggleLock = { onToggleLock(contact.slot) },
                onUpdate = { n, r, p1, p2, obs -> onUpdateContact(contact.slot, n, r, p1, p2, obs) },
                onDial = { num, label -> smartDial(num, label) },
                onShowQr = { title, subtitle, num ->
                    qrTarget = QrContactTarget(title = title, subtitle = subtitle, phoneNumber = num)
                }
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

    qrTarget?.let { target ->
        ContactQrDialog(
            target = target,
            isBtConnectedTablet = bridgeState.isConnectedAsTablet,
            onDial = { smartDial(target.phoneNumber, target.title) },
            onDismiss = { qrTarget = null }
        )
    }

    if (showBtDialog) {
        BluetoothBridgeDialog(
            bridgeState = bridgeState,
            onRequestPermission = onRequestBtPermission,
            onRequestEnableBluetooth = onRequestEnableBt,
            onRefreshDevices = onRefreshBtDevices,
            onStartPhoneListening = onStartPhoneListening,
            onConnectTabletToDevice = onConnectTabletToDevice,
            onDisconnect = onDisconnectBt,
            onDismiss = { showBtDialog = false }
        )
    }
}

@Composable
private fun ContactCard(
    contact: ContactEntry,
    isBtConnectedTablet: Boolean,
    onToggleLock: () -> Unit,
    onUpdate: (String?, String?, String?, String?, String?) -> Unit,
    onDial: (String, String) -> Unit,
    onShowQr: (title: String, subtitle: String, phone: String) -> Unit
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
                    val label1 = contact.name.ifBlank { "Contacto" }
                    SmallQrIconButton(
                        tint = TextSecondary,
                        contentDescription = "QR Code de $label1",
                        testTag = "contact_qr1_${contact.slot}",
                        onClick = {
                            onShowQr(
                                label1,
                                contact.relation.ifBlank { "Tel. Principal" },
                                contact.phone1
                            )
                        }
                    )
                    SmallCallButton(
                        label = if (isBtConnectedTablet) "BT" else "Ligar",
                        color = if (isBtConnectedTablet) ActionBlue else ActionGreen,
                        onClick = { onDial(contact.phone1, label1) }
                    )
                }
            }

            // Phone 2 (emergency) row
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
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
                    val label2 = "${contact.name.ifBlank { "Contacto" }} (Emerg.)"
                    SmallQrIconButton(
                        tint = ActionRed,
                        contentDescription = "QR Code emergência de ${contact.name}",
                        testTag = "contact_qr2_${contact.slot}",
                        onClick = {
                            onShowQr(
                                label2,
                                contact.relation.ifBlank { "Tel. Emergência" },
                                contact.phone2
                            )
                        }
                    )
                    SmallCallButton(
                        label = if (isBtConnectedTablet) "BT!" else "Emerg.",
                        color = ActionRed,
                        onClick = { onDial(contact.phone2, label2) }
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

@Composable
private fun SmallQrIconButton(
    tint: Color,
    contentDescription: String,
    testTag: String,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .minimumInteractiveComponentSize()
            .clickable { onClick() }
            .testTag(testTag)
            .semantics { this.contentDescription = contentDescription },
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .size(34.dp)
                .clip(RoundedCornerShape(6.dp))
                .background(tint.copy(alpha = 0.1f))
                .border(1.dp, tint.copy(alpha = 0.45f), RoundedCornerShape(6.dp)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Filled.QrCode2,
                contentDescription = null,
                tint = tint,
                modifier = Modifier.size(18.dp)
            )
        }
    }
}

