package com.example.ui.components

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.provider.Settings
import android.widget.Toast
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bluetooth
import androidx.compose.material.icons.filled.BluetoothConnected
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.PhoneAndroid
import androidx.compose.material.icons.filled.QrCode2
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.ActionBlue
import com.example.ui.theme.ActionGreen
import com.example.ui.theme.ActionRed
import com.example.ui.theme.BorderLight
import com.example.ui.theme.BorderSlate
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.SpaceGroteskFontFamily
import com.example.ui.theme.SurfaceMuted
import com.example.ui.theme.SurfaceSubtle
import com.example.ui.theme.SurfaceWhite
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.util.BluetoothBridgeMode
import com.example.util.BluetoothBridgeState
import com.example.util.QrCodeGenerator

data class QrContactTarget(
    val title: String,
    val subtitle: String,
    val phoneNumber: String
)

@Composable
fun ContactQrDialog(
    target: QrContactTarget,
    isBtConnectedTablet: Boolean,
    onDial: () -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val cleanNumber = remember(target.phoneNumber) {
        QrCodeGenerator.sanitizePhoneNumber(target.phoneNumber)
    }
    val qrBitmap = remember(cleanNumber) {
        QrCodeGenerator.generateTelQrBitmap(cleanNumber, sizePx = 560)?.asImageBitmap()
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Filled.QrCode2,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary
                )
                Column {
                    Text(
                        text = target.title.ifBlank { "QR Code de Chamada" },
                        fontFamily = SpaceGroteskFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp,
                        maxLines = 1
                    )
                    if (target.subtitle.isNotBlank()) {
                        Text(
                            text = target.subtitle,
                            fontSize = 12.sp,
                            color = TextSecondary
                        )
                    }
                }
            }
        },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(220.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color.White)
                        .border(1.dp, BorderSlate, RoundedCornerShape(12.dp))
                        .padding(10.dp),
                    contentAlignment = Alignment.Center
                ) {
                    if (qrBitmap != null) {
                        Image(
                            bitmap = qrBitmap,
                            contentDescription = "Código QR para ligar para $cleanNumber",
                            modifier = Modifier.size(200.dp)
                        )
                    } else {
                        Text(
                            text = "Número inválido para gerar QR.",
                            color = TextMuted,
                            fontSize = 12.sp,
                            textAlign = TextAlign.Center
                        )
                    }
                }

                Text(
                    text = cleanNumber.ifEmpty { target.phoneNumber },
                    fontFamily = JetBrainsMonoFontFamily,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 18.sp,
                    color = TextPrimary
                )
                Text(
                    text = "Aponta a câmara de qualquer telemóvel (Android ou iPhone) para abrir logo o número pronto a ligar.",
                    fontSize = 11.5.sp,
                    color = TextMuted,
                    textAlign = TextAlign.Center
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = {
                            val cb = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
                            cb?.setPrimaryClip(ClipData.newPlainText("Telefone", cleanNumber))
                            Toast.makeText(context, "Número copiado.", Toast.LENGTH_SHORT).show()
                        },
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("qr_copy_btn")
                    ) {
                        Icon(Icons.Outlined.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Copiar", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                    Button(
                        onClick = {
                            onDismiss()
                            onDial()
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (isBtConnectedTablet) ActionBlue else ActionGreen
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("qr_dial_btn")
                    ) {
                        Icon(
                            imageVector = if (isBtConnectedTablet) Icons.Filled.BluetoothConnected else Icons.Filled.Call,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = if (isBtConnectedTablet) "BT Ligar" else "Ligar",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Fechar", fontWeight = FontWeight.Bold)
            }
        }
    )
}

@Composable
fun BluetoothBridgeDialog(
    bridgeState: BluetoothBridgeState,
    onRequestPermission: () -> Unit,
    onRequestEnableBluetooth: () -> Unit,
    onRefreshDevices: () -> Unit,
    onStartPhoneListening: () -> Unit,
    onConnectTabletToDevice: (address: String, name: String) -> Unit,
    onDisconnect: () -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val statusColor = when (bridgeState.mode) {
        BluetoothBridgeMode.CONNECTED_TABLET,
        BluetoothBridgeMode.CONNECTED_PHONE -> ActionGreen
        BluetoothBridgeMode.LISTENING_PHONE,
        BluetoothBridgeMode.CONNECTING_TABLET -> ActionBlue
        BluetoothBridgeMode.IDLE -> TextMuted
    }
    val statusLabel = when (bridgeState.mode) {
        BluetoothBridgeMode.IDLE -> "Desligado"
        BluetoothBridgeMode.LISTENING_PHONE -> "A aguardar ligação do tablet…"
        BluetoothBridgeMode.CONNECTING_TABLET -> "A ligar a ${bridgeState.connectedDeviceName ?: "telemóvel"}…"
        BluetoothBridgeMode.CONNECTED_TABLET -> "Ligado a ${bridgeState.connectedDeviceName ?: "telemóvel"} (modo Tablet)"
        BluetoothBridgeMode.CONNECTED_PHONE -> "Ligado a ${bridgeState.connectedDeviceName ?: "tablet"} (modo Telemóvel)"
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = if (bridgeState.isConnectedAsTablet || bridgeState.mode == BluetoothBridgeMode.CONNECTED_PHONE) {
                        Icons.Filled.BluetoothConnected
                    } else {
                        Icons.Filled.Bluetooth
                    },
                    contentDescription = null,
                    tint = statusColor
                )
                Column {
                    Text(
                        text = "Ligação Bluetooth",
                        fontFamily = SpaceGroteskFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp
                    )
                    Text(
                        text = "Tablet ↔ Telemóvel (qualquer marca)",
                        fontSize = 11.5.sp,
                        color = TextSecondary
                    )
                }
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Status pill
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(8.dp))
                        .background(statusColor.copy(alpha = 0.1f))
                        .border(1.dp, statusColor.copy(alpha = 0.5f), RoundedCornerShape(8.dp))
                        .padding(horizontal = 10.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(9.dp)
                            .clip(CircleShape)
                            .background(statusColor)
                    )
                    Text(
                        text = statusLabel,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary,
                        modifier = Modifier.weight(1f)
                    )
                }

                if (!bridgeState.errorMessage.isNullOrBlank()) {
                    Text(
                        text = bridgeState.errorMessage,
                        fontSize = 11.5.sp,
                        color = ActionRed,
                        fontWeight = FontWeight.SemiBold
                    )
                }

                if (!bridgeState.bluetoothSupported) {
                    Text(
                        text = "Este aparelho não suporta Bluetooth. Usa o ícone de QR Code em cada contacto.",
                        fontSize = 12.sp,
                        color = TextMuted
                    )
                } else if (!bridgeState.hasConnectPermission) {
                    Text(
                        text = "Para listar aparelhos já emparelhados e ligar tablet ao telemóvel, permite o acesso ao Bluetooth.",
                        fontSize = 12.sp,
                        color = TextSecondary
                    )
                    Button(
                        onClick = onRequestPermission,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("bt_request_perm_btn")
                    ) {
                        Text("Permitir Bluetooth", fontWeight = FontWeight.Bold)
                    }
                } else if (!bridgeState.bluetoothEnabled) {
                    Text(
                        text = "O Bluetooth está desligado. Ativa-o nos dois aparelhos e emparelha-os nas Definições.",
                        fontSize = 12.sp,
                        color = TextSecondary
                    )
                    Button(
                        onClick = onRequestEnableBluetooth,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("bt_enable_btn")
                    ) {
                        Text("Ativar Bluetooth", fontWeight = FontWeight.Bold)
                    }
                } else {
                    if (bridgeState.mode != BluetoothBridgeMode.IDLE) {
                        Button(
                            onClick = onDisconnect,
                            colors = ButtonDefaults.buttonColors(containerColor = ActionRed),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("bt_disconnect_btn")
                        ) {
                            Text("Desligar Ligação", fontWeight = FontWeight.Bold)
                        }
                    }

                    HorizontalDivider(color = BorderLight)

                    // Phone mode
                    Text(
                        text = "1. No Telemóvel (receber chamadas)",
                        fontFamily = SpaceGroteskFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.5.sp,
                        color = TextPrimary
                    )
                    Text(
                        text = "Abre a app no telemóvel com cartão SIM e toca abaixo. Quando o tablet tocar em Ligar, o marcador abre logo aqui.",
                        fontSize = 11.sp,
                        color = TextMuted
                    )
                    OutlinedButton(
                        onClick = {
                            if (bridgeState.isListeningOrConnectedAsPhone) {
                                onDisconnect()
                            } else {
                                onStartPhoneListening()
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("bt_listen_phone_btn")
                    ) {
                        Icon(Icons.Filled.PhoneAndroid, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (bridgeState.isListeningOrConnectedAsPhone) "Parar espera" else "Aguardar tablet",
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp
                        )
                    }

                    HorizontalDivider(color = BorderLight)

                    // Tablet mode
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "2. No Tablet (escolher telemóvel)",
                            fontFamily = SpaceGroteskFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.5.sp,
                            color = TextPrimary,
                            modifier = Modifier.weight(1f)
                        )
                        Box(
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .clickable { onRefreshDevices() }
                                .testTag("bt_refresh_btn"),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Refresh,
                                contentDescription = "Atualizar aparelhos",
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }

                    if (bridgeState.pairedDevices.isEmpty()) {
                        Text(
                            text = "Nenhum aparelho emparelhado encontrado. Emparelha primeiro o tablet com o telemóvel nas Definições Bluetooth do Android.",
                            fontSize = 11.5.sp,
                            color = TextMuted
                        )
                    } else {
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            bridgeState.pairedDevices.forEach { device ->
                                val isActive = bridgeState.isConnectedAsTablet &&
                                    bridgeState.connectedDeviceName == device.name
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .minimumInteractiveComponentSize()
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(if (isActive) ActionGreen.copy(alpha = 0.12f) else SurfaceSubtle)
                                        .border(
                                            1.dp,
                                            if (isActive) ActionGreen else BorderSlate,
                                            RoundedCornerShape(8.dp)
                                        )
                                        .clickable {
                                            onConnectTabletToDevice(device.address, device.name)
                                        }
                                        .padding(horizontal = 10.dp, vertical = 10.dp)
                                        .testTag("bt_device_${device.address}"),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Icon(
                                            imageVector = if (isActive) Icons.Filled.BluetoothConnected else Icons.Filled.PhoneAndroid,
                                            contentDescription = null,
                                            tint = if (isActive) ActionGreen else TextSecondary,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Column {
                                            Text(
                                                text = device.name,
                                                fontSize = 12.5.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = TextPrimary
                                            )
                                            Text(
                                                text = device.address,
                                                fontSize = 10.sp,
                                                color = TextMuted
                                            )
                                        }
                                    }
                                    Text(
                                        text = if (isActive) "Ligado" else "Ligar",
                                        fontSize = 11.5.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (isActive) ActionGreen else ActionBlue
                                    )
                                }
                            }
                        }
                    }

                    TextButton(
                        onClick = {
                            try {
                                context.startActivity(Intent(Settings.ACTION_BLUETOOTH_SETTINGS))
                            } catch (_: Exception) {
                                Toast.makeText(context, "Não foi possível abrir as definições Bluetooth.", Toast.LENGTH_SHORT).show()
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("bt_open_settings_btn")
                    ) {
                        Icon(Icons.Filled.Settings, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Abrir Definições Bluetooth", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Fechar", fontWeight = FontWeight.Bold)
            }
        }
    )
}
