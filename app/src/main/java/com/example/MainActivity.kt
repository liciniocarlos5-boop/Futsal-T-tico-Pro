package com.example

import android.Manifest
import android.bluetooth.BluetoothAdapter
import android.content.Intent
import android.graphics.BitmapFactory
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.Crossfade
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.outlined.CalendarToday
import androidx.compose.material.icons.outlined.Checklist
import androidx.compose.material.icons.outlined.ContactPhone
import androidx.compose.material.icons.outlined.EmojiEvents
import androidx.compose.material.icons.outlined.FormatListBulleted
import androidx.compose.material.icons.outlined.GridView
import androidx.compose.material.icons.outlined.HelpOutline
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.material.icons.outlined.Save
import androidx.compose.material.icons.outlined.Scoreboard
import androidx.compose.material.icons.outlined.SportsSoccer
import androidx.compose.material.icons.outlined.Timer
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.FutsalRoute
import com.example.ui.FutsalViewModel
import com.example.ui.components.BackupTotalDialog
import com.example.ui.components.OfficialSheetDialog
import com.example.ui.screens.AttendanceScreen
import com.example.ui.screens.ColorsSettingsScreen
import com.example.ui.screens.ContactsScreen
import com.example.ui.screens.GameScreen
import com.example.ui.screens.PrivacyPolicyScreen
import com.example.ui.screens.ScoreboardDesignScreen
import com.example.ui.screens.SeasonScreen
import com.example.ui.screens.TacticsScreen
import com.example.ui.screens.TutorialScreen
import com.example.ui.theme.CrestBorderGold
import com.example.ui.theme.FutsalTaticoTheme
import com.example.ui.theme.SpaceGroteskFontFamily
import com.example.ui.theme.SurfaceMuted
import com.example.ui.theme.SurfaceWhite
import com.example.ui.theme.TextPrimary
import com.example.util.BackupManager
import com.example.util.BluetoothDialBridge
import com.example.util.ReportGenerator
import kotlinx.coroutines.launch
import java.io.File

class MainActivity : ComponentActivity() {
    private val viewModel: FutsalViewModel by viewModels()
    private lateinit var bluetoothBridge: BluetoothDialBridge

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        bluetoothBridge = BluetoothDialBridge(applicationContext)
        enableEdgeToEdge()
        setContent {
            val state by viewModel.uiState.collectAsStateWithLifecycle()
            val btState by bluetoothBridge.state.collectAsStateWithLifecycle()
            val snackbarHostState = remember { SnackbarHostState() }
            val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
            val scope = rememberCoroutineScope()

            var showBackupDialog by remember { mutableStateOf(false) }
            var showInfoDialog by remember { mutableStateOf(false) }
            var tacticsMenuExpanded by remember { mutableStateOf(true) }
            var pendingTacticCategory by remember { mutableStateOf(com.example.data.TacticalCategory.CANTOS) }

            val crestPicker = rememberLauncherForActivityResult(
                contract = ActivityResultContracts.PickVisualMedia()
            ) { uri ->
                if (uri != null) viewModel.saveClubCrest(uri)
            }

            val tacticsImagePicker = rememberLauncherForActivityResult(
                contract = ActivityResultContracts.PickMultipleVisualMedia(10)
            ) { uris ->
                if (uris.isNotEmpty()) viewModel.importTacticalSchemes(uris, pendingTacticCategory)
            }

            val tacticsDocPicker = rememberLauncherForActivityResult(
                contract = ActivityResultContracts.OpenMultipleDocuments()
            ) { uris ->
                if (uris.isNotEmpty()) viewModel.importTacticalSchemes(uris, pendingTacticCategory)
            }

            val backupExportLauncher = rememberLauncherForActivityResult(
                contract = ActivityResultContracts.CreateDocument("application/json")
            ) { uri ->
                if (uri != null) viewModel.exportBackup(uri)
            }

            val backupImportLauncher = rememberLauncherForActivityResult(
                contract = ActivityResultContracts.OpenDocument()
            ) { uri ->
                if (uri != null) viewModel.importBackup(uri)
            }

            val bluetoothPermissionLauncher = rememberLauncherForActivityResult(
                contract = ActivityResultContracts.RequestPermission()
            ) { granted ->
                bluetoothBridge.refreshEnvironment()
                if (!granted) {
                    scope.launch {
                        snackbarHostState.showSnackbar("Permissão Bluetooth recusada. Usa o QR Code em cada contacto.")
                    }
                }
            }

            val enableBluetoothLauncher = rememberLauncherForActivityResult(
                contract = ActivityResultContracts.StartActivityForResult()
            ) {
                bluetoothBridge.refreshEnvironment()
            }

            LaunchedEffect(Unit) {
                viewModel.snackbarEvents.collect { msg ->
                    snackbarHostState.currentSnackbarData?.dismiss()
                    snackbarHostState.showSnackbar(msg)
                }
            }

            LaunchedEffect(Unit) {
                bluetoothBridge.events.collect { msg ->
                    snackbarHostState.currentSnackbarData?.dismiss()
                    snackbarHostState.showSnackbar(msg)
                }
            }

            LaunchedEffect(Unit) {
                bluetoothBridge.incomingDialRequests.collect { req ->
                    val label = req.label.ifBlank { req.number }
                    snackbarHostState.currentSnackbarData?.dismiss()
                    snackbarHostState.showSnackbar("Chamada recebida do tablet: $label")
                    ReportGenerator.dialPhone(this@MainActivity, req.number)
                }
            }

            BackHandler(enabled = drawerState.isOpen || state.currentRoute != FutsalRoute.JOGO) {
                when {
                    drawerState.isOpen -> scope.launch { drawerState.close() }
                    state.currentRoute != FutsalRoute.JOGO -> viewModel.navigateBackToGame()
                }
            }

            FutsalTaticoTheme(
                primaryColor = state.primaryColor,
                backgroundColor = state.backgroundColor
            ) {
                ModalNavigationDrawer(
                    drawerState = drawerState,
                    drawerContent = {
                        ModalDrawerSheet(
                            modifier = Modifier.width(284.dp),
                            drawerContainerColor = SurfaceWhite
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxHeight()
                                    .statusBarsPadding()
                                    .navigationBarsPadding()
                                    .verticalScroll(rememberScrollState())
                                    .padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(bottom = 8.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "FUTSAL TÁTICO PRO",
                                        color = MaterialTheme.colorScheme.primary,
                                        fontFamily = SpaceGroteskFontFamily,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 16.sp
                                    )
                                    IconButton(
                                        onClick = { scope.launch { drawerState.close() } },
                                        modifier = Modifier.testTag("drawer_close_btn")
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.Close,
                                            contentDescription = "Fechar menu",
                                            tint = TextPrimary
                                        )
                                    }
                                }

                                DrawerMenuButton("Ecrã de Jogo", Icons.Outlined.Timer, state.currentRoute == FutsalRoute.JOGO, "nav_jogo") {
                                    viewModel.navigateTo(FutsalRoute.JOGO)
                                    scope.launch { drawerState.close() }
                                }
                                DrawerMenuButton("Presenças & Convocados", Icons.Outlined.Checklist, state.currentRoute == FutsalRoute.PRESENCAS, "nav_presencas") {
                                    viewModel.navigateTo(FutsalRoute.PRESENCAS)
                                    scope.launch { drawerState.close() }
                                }
                                DrawerMenuButton("Contactos & Emergência", Icons.Outlined.ContactPhone, state.currentRoute == FutsalRoute.CONTACTOS, "nav_contactos") {
                                    viewModel.navigateTo(FutsalRoute.CONTACTOS)
                                    scope.launch { drawerState.close() }
                                }
                                DrawerMenuButton("Estatísticas da Época", Icons.Outlined.EmojiEvents, state.currentRoute == FutsalRoute.EPOCA, "nav_epoca") {
                                    viewModel.navigateTo(FutsalRoute.EPOCA)
                                    scope.launch { drawerState.close() }
                                }
                                DrawerMenuButton("Design do Placar", Icons.Outlined.Scoreboard, state.currentRoute == FutsalRoute.PLACAR, "nav_placar") {
                                    viewModel.navigateTo(FutsalRoute.PLACAR)
                                    scope.launch { drawerState.close() }
                                }
                                // Expandable menu group for Esquemas Táticos -> Cantos, Lançamentos, Livres, S. Pressão
                                val isTacticsActive = state.currentRoute == FutsalRoute.ESQUEMAS
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(48.dp)
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(if (isTacticsActive) MaterialTheme.colorScheme.primaryContainer else Color(0xFFF1F5F9))
                                        .clickable { tacticsMenuExpanded = !tacticsMenuExpanded }
                                        .padding(horizontal = 12.dp)
                                        .testTag("nav_esquemas"),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Outlined.GridView,
                                            contentDescription = null,
                                            tint = if (isTacticsActive) MaterialTheme.colorScheme.primary else TextPrimary,
                                            modifier = Modifier.size(20.dp)
                                        )
                                        Text(
                                            text = "Esquemas Táticos",
                                            color = if (isTacticsActive) MaterialTheme.colorScheme.primary else TextPrimary,
                                            fontFamily = SpaceGroteskFontFamily,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 14.sp
                                        )
                                    }
                                    Icon(
                                        imageVector = if (tacticsMenuExpanded) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore,
                                        contentDescription = if (tacticsMenuExpanded) "Recolher secções" else "Expandir secções",
                                        tint = if (isTacticsActive) MaterialTheme.colorScheme.primary else TextPrimary,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                                AnimatedVisibility(visible = tacticsMenuExpanded) {
                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(start = 16.dp, top = 2.dp, bottom = 2.dp),
                                        verticalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        com.example.data.TacticalCategory.entries.forEach { cat ->
                                            val count = state.tacticalSchemes.count { it.category == cat }
                                            val selectedCat = isTacticsActive && state.selectedTacticSection == cat
                                            Row(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .height(42.dp)
                                                    .clip(RoundedCornerShape(8.dp))
                                                    .background(
                                                        if (selectedCat) MaterialTheme.colorScheme.primary.copy(alpha = 0.16f)
                                                        else Color(0xFFF8FAFC)
                                                    )
                                                    .clickable {
                                                        viewModel.openTacticSection(cat)
                                                        scope.launch { drawerState.close() }
                                                    }
                                                    .padding(horizontal = 12.dp)
                                                    .testTag("nav_esquemas_${cat.name.lowercase()}"),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.SpaceBetween
                                            ) {
                                                Text(
                                                    text = "•  ${cat.label}",
                                                    color = if (selectedCat) MaterialTheme.colorScheme.primary else TextPrimary,
                                                    fontFamily = SpaceGroteskFontFamily,
                                                    fontWeight = if (selectedCat) FontWeight.ExtraBold else FontWeight.SemiBold,
                                                    fontSize = 13.sp
                                                )
                                                Box(
                                                    modifier = Modifier
                                                        .clip(RoundedCornerShape(10.dp))
                                                        .background(
                                                            if (selectedCat) MaterialTheme.colorScheme.primary
                                                            else Color(0xFFE2E8F0)
                                                        )
                                                        .padding(horizontal = 7.dp, vertical = 1.dp)
                                                ) {
                                                    Text(
                                                        text = count.toString(),
                                                        color = if (selectedCat) Color.White else TextPrimary,
                                                        fontSize = 11.sp,
                                                        fontWeight = FontWeight.Bold
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                                DrawerMenuButton("Cores & Tipos de Letra", Icons.Outlined.Palette, state.currentRoute == FutsalRoute.CORES, "nav_cores") {
                                    viewModel.navigateTo(FutsalRoute.CORES)
                                    scope.launch { drawerState.close() }
                                }
                                DrawerMenuButton("Backup Total", Icons.Outlined.Save, false, "nav_backup") {
                                    scope.launch { drawerState.close() }
                                    showBackupDialog = true
                                }
                                DrawerMenuButton("Tutorial Completo", Icons.Outlined.HelpOutline, state.currentRoute == FutsalRoute.TUTORIAL, "nav_tutorial") {
                                    viewModel.navigateTo(FutsalRoute.TUTORIAL)
                                    scope.launch { drawerState.close() }
                                }
                                DrawerMenuButton("Política de Privacidade", Icons.Outlined.Lock, state.currentRoute == FutsalRoute.PRIVACIDADE, "nav_privacidade") {
                                    viewModel.navigateTo(FutsalRoute.PRIVACIDADE)
                                    scope.launch { drawerState.close() }
                                }
                            }
                        }
                    }
                ) {
                    Scaffold(
                        modifier = Modifier.fillMaxSize(),
                        containerColor = MaterialTheme.colorScheme.background,
                        contentWindowInsets = WindowInsets(0, 0, 0, 0),
                        snackbarHost = {
                            SnackbarHost(
                                hostState = snackbarHostState,
                                modifier = Modifier.navigationBarsPadding()
                            )
                        },
                        topBar = {
                            FutsalTopBar(
                                crestPath = state.crestPath,
                                isOnGameScreen = state.currentRoute == FutsalRoute.JOGO,
                                showCourtAsList = state.showCourtAsList,
                                onToggleCourtView = viewModel::toggleCourtViewMode,
                                onOpenMenu = { scope.launch { drawerState.open() } },
                                onOpenInfo = { showInfoDialog = true },
                                onPickCrest = {
                                    crestPicker.launch(
                                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                    )
                                },
                                onOpenBackup = { showBackupDialog = true },
                                onGoToGame = { viewModel.navigateTo(FutsalRoute.JOGO) }
                            )
                        }
                    ) { innerPadding ->
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(innerPadding)
                                .navigationBarsPadding()
                        ) {
                            Crossfade(targetState = state.currentRoute, label = "route_crossfade") { route ->
                                when (route) {
                                    FutsalRoute.JOGO -> GameScreen(
                                        state = state,
                                        onHomeNameChange = viewModel::updateHomeName,
                                        onAwayNameChange = viewModel::updateAwayName,
                                        onSetPlayingAway = viewModel::setPlayingAway,
                                        onScoreChange = viewModel::changeScore,
                                        onCycleFoul = viewModel::cycleFoul,
                                        onTogglePeriod = viewModel::togglePeriod,
                                        onSetPeriod = viewModel::setPeriod,
                                        onStartClock = viewModel::startClock,
                                        onPauseClock = viewModel::pauseClock,
                                        onResetClock = viewModel::resetClockOnly,
                                        onSelectCourt = viewModel::selectCourtPlayer,
                                        onTapBench = viewModel::tapBenchPlayer,
                                        onSwapSlots = viewModel::swapSlots,
                                        onAddGoal = viewModel::addPlayerGoal,
                                        onToggleCard = viewModel::toggleCard,
                                        onNewGame = viewModel::newGame,
                                        onOpenOfficialSheet = viewModel::openGameReport,
                                        onUndoLastGoal = viewModel::undoLastGoal,
                                        onSelectFormation = viewModel::setTacticalFormation,
                                        onSaveCustomFormation = viewModel::saveCustomFormation
                                    )

                                    FutsalRoute.PRESENCAS -> AttendanceScreen(
                                        state = state,
                                        onSwitchTab = viewModel::switchAttendanceTab,
                                        onToggleLockAll = viewModel::toggleAttendanceLockAll,
                                        onToggleLock = viewModel::toggleAttendanceLock,
                                        onUpdateNum = viewModel::updateAttendanceNum,
                                        onUpdateName = viewModel::updateAttendanceName,
                                        onToggleGr = viewModel::toggleAttendanceGr,
                                        onCycleMark = viewModel::cycleAttendanceMark,
                                        onCycleDayMark = viewModel::cycleAttendanceDayMark,
                                        onShiftWeek = viewModel::shiftAttendanceWeek,
                                        onGoToday = viewModel::goToCurrentAttendanceWeek,
                                        onShiftMonth = viewModel::shiftAttendanceMonth,
                                        onToggleConvocado = viewModel::toggleAttendanceConvocado,
                                        onApplyConvocados = viewModel::applyConvocadosToGame,
                                        onClearAll = viewModel::clearAllAttendanceAndGame,
                                        onOpenOfficialSheet = viewModel::openAttendanceReport,
                                        onUpdateShiftLimit = viewModel::updateAttendanceShiftLimit,
                                        onApplyShiftLimitAll = viewModel::applyShiftLimitToAllConvocados
                                    )

                                    FutsalRoute.CONTACTOS -> ContactsScreen(
                                        state = state,
                                        onToggleLock = viewModel::toggleContactLock,
                                        onUpdateContact = viewModel::updateContactField,
                                        onClearAll = viewModel::clearAllContacts,
                                        onOpenOfficialSheet = viewModel::openContactsReport,
                                        bridgeState = btState,
                                        onRequestBtPermission = {
                                            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                                                bluetoothPermissionLauncher.launch(Manifest.permission.BLUETOOTH_CONNECT)
                                            } else {
                                                bluetoothBridge.refreshEnvironment()
                                            }
                                        },
                                        onRequestEnableBt = {
                                            try {
                                                enableBluetoothLauncher.launch(Intent(BluetoothAdapter.ACTION_REQUEST_ENABLE))
                                            } catch (_: Exception) {
                                                scope.launch {
                                                    snackbarHostState.showSnackbar("Não foi possível pedir ativação do Bluetooth.")
                                                }
                                            }
                                        },
                                        onRefreshBtDevices = { bluetoothBridge.refreshEnvironment() },
                                        onStartPhoneListening = { bluetoothBridge.startListeningAsPhone() },
                                        onConnectTabletToDevice = { address, name ->
                                            bluetoothBridge.connectToPhoneAsTablet(address, name)
                                        },
                                        onDisconnectBt = { bluetoothBridge.disconnect() },
                                        onSendBtDial = { number, label ->
                                            scope.launch {
                                                val ok = bluetoothBridge.sendDialRequest(number, label)
                                                if (ok) {
                                                    snackbarHostState.showSnackbar("A enviar $label para o telemóvel…")
                                                } else {
                                                    snackbarHostState.showSnackbar("Falha no Bluetooth — a abrir marcador local.")
                                                    ReportGenerator.dialPhone(this@MainActivity, number)
                                                }
                                            }
                                        }
                                    )

                                    FutsalRoute.EPOCA -> SeasonScreen(
                                        state = state,
                                        onResetSeason = viewModel::resetSeason,
                                        onOpenOfficialSheet = viewModel::openSeasonReport
                                    )

                                    FutsalRoute.PLACAR -> ScoreboardDesignScreen(
                                        state = state,
                                        onSelectDesign = { design ->
                                            viewModel.setScoreboardDesign(design)
                                        }
                                    )

                                    FutsalRoute.ESQUEMAS -> TacticsScreen(
                                        activeSection = state.selectedTacticSection,
                                        schemes = state.tacticalSchemes,
                                        onImportImages = { targetCategory ->
                                            pendingTacticCategory = targetCategory
                                            tacticsImagePicker.launch(
                                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                            )
                                        },
                                        onImportDocuments = { targetCategory ->
                                            pendingTacticCategory = targetCategory
                                            tacticsDocPicker.launch(arrayOf("application/pdf", "image/*"))
                                        },
                                        onUpdateScheme = viewModel::updateTacticalScheme,
                                        onDeleteScheme = viewModel::deleteTacticalScheme
                                    )

                                    FutsalRoute.CORES -> ColorsSettingsScreen(
                                        state = state,
                                        onSetPrimary = viewModel::setPrimaryColor,
                                        onSetBackground = viewModel::setBackgroundColor,
                                        onSetCourt = viewModel::setCourtColor,
                                        onSetFieldJersey = viewModel::setFieldJerseyColor,
                                        onSetGkJersey = viewModel::setGkJerseyColor,
                                        onSetBenchJersey = viewModel::setBenchJerseyColor,
                                        onSetLed = viewModel::setLedColor,
                                        onSetBenchZebra = viewModel::setBenchZebraColor,
                                        onSetSyncZebraWithBackground = viewModel::setSyncZebraWithBackground,
                                        onSetScoreboardTextFont = viewModel::setScoreboardTextFont,
                                        onSetScoreboardNumberFont = viewModel::setScoreboardNumberFont,
                                        onSetPlayerTextFont = viewModel::setPlayerTextFont,
                                        onSetPlayerNumberFont = viewModel::setPlayerNumberFont,
                                        onResetColors = viewModel::resetColors
                                    )

                                    FutsalRoute.TUTORIAL -> TutorialScreen()

                                    FutsalRoute.PRIVACIDADE -> PrivacyPolicyScreen()
                                }
                            }
                        }
                    }
                }

                state.officialSheet?.let { sheet ->
                    OfficialSheetDialog(
                        sheet = sheet,
                        onDismiss = viewModel::closeOfficialSheet
                    )
                }

                if (showBackupDialog) {
                    BackupTotalDialog(
                        state = state,
                        onExportClick = {
                            backupExportLauncher.launch(BackupManager.defaultBackupFileName())
                        },
                        onImportClick = {
                            backupImportLauncher.launch(arrayOf("application/json", "text/plain", "*/*"))
                        },
                        onDismiss = { showBackupDialog = false }
                    )
                }

                if (showInfoDialog) {
                    val leftTeam = if (state.isPlayingAway) state.awayName else state.homeName
                    val rightTeam = if (state.isPlayingAway) state.homeName else state.awayName
                    val venueText = if (state.isPlayingAway) "Fora (Visitante)" else "Casa (Visitado)"
                    MatchInfoDialog(
                        matchupSummary = "$leftTeam vs $rightTeam ($venueText)",
                        initialJornada = state.jornada,
                        initialDate = state.matchDate,
                        onSave = { newJornada, newDate ->
                            viewModel.updateMatchInfo(newJornada, newDate)
                            showInfoDialog = false
                        },
                        onDismiss = { showInfoDialog = false }
                    )
                }
            }
        }
    }

    override fun onDestroy() {
        if (::bluetoothBridge.isInitialized) {
            bluetoothBridge.release()
        }
        super.onDestroy()
    }
}

@Composable
private fun MatchInfoDialog(
    matchupSummary: String,
    initialJornada: String,
    initialDate: String,
    onSave: (String, String) -> Unit,
    onDismiss: () -> Unit
) {
    val context = androidx.compose.ui.platform.LocalContext.current
    var jornadaText by remember(initialJornada) { mutableStateOf(initialJornada) }
    var dateText by remember(initialDate) {
        mutableStateOf(initialDate.ifBlank { com.example.data.todayDateFormatted() })
    }

    fun openDatePicker() {
        val cal = java.util.Calendar.getInstance()
        val parts = dateText.split("/")
        if (parts.size == 3) {
            val d = parts[0].toIntOrNull()
            val m = parts[1].toIntOrNull()
            val y = parts[2].toIntOrNull()
            if (d != null && m != null && y != null && m in 1..12 && d in 1..31 && y >= 2000) {
                cal.set(y, m - 1, d)
            }
        }
        android.app.DatePickerDialog(
            context,
            { _, year, month, dayOfMonth ->
                dateText = "%02d/%02d/%04d".format(dayOfMonth, month + 1, year)
            },
            cal.get(java.util.Calendar.YEAR),
            cal.get(java.util.Calendar.MONTH),
            cal.get(java.util.Calendar.DAY_OF_MONTH)
        ).show()
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Outlined.Info,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = "Informação do Jogo",
                    fontFamily = SpaceGroteskFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 17.sp
                )
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = matchupSummary,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
                OutlinedTextField(
                    value = jornadaText,
                    onValueChange = { if (it.length <= 20) jornadaText = it },
                    label = { Text("Número da Jornada") },
                    placeholder = { Text("Ex: 5, 12, Taça") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("match_info_jornada_input")
                )
                OutlinedTextField(
                    value = dateText,
                    onValueChange = { if (it.length <= 20) dateText = it },
                    label = { Text("Data do Jogo") },
                    placeholder = { Text("DD/MM/AAAA") },
                    singleLine = true,
                    trailingIcon = {
                        IconButton(
                            onClick = { openDatePicker() },
                            modifier = Modifier.testTag("match_info_date_picker_btn")
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.CalendarToday,
                                contentDescription = "Selecionar data no calendário",
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("match_info_date_input")
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Integrada automaticamente no Mapa Oficial, PDF e WhatsApp.",
                        fontSize = 11.sp,
                        color = Color(0xFF64748B),
                        modifier = Modifier.weight(1f)
                    )
                    TextButton(
                        onClick = { dateText = com.example.data.todayDateFormatted() },
                        modifier = Modifier.testTag("match_info_today_btn")
                    ) {
                        Text("Hoje", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onSave(jornadaText, dateText) },
                modifier = Modifier.testTag("match_info_save_btn")
            ) {
                Text("Guardar", fontWeight = FontWeight.Bold)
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
private fun FutsalTopBar(
    crestPath: String?,
    isOnGameScreen: Boolean,
    showCourtAsList: Boolean,
    onToggleCourtView: () -> Unit,
    onOpenMenu: () -> Unit,
    onOpenInfo: () -> Unit,
    onPickCrest: () -> Unit,
    onOpenBackup: () -> Unit,
    onGoToGame: () -> Unit
) {
    val topBarContentColor = if (MaterialTheme.colorScheme.primary.luminance() > 0.55f) TextPrimary else Color.White
    val topBarPillBg = if (MaterialTheme.colorScheme.primary.luminance() > 0.55f) {
        TextPrimary.copy(alpha = 0.12f)
    } else {
        Color.White.copy(alpha = 0.18f)
    }
    Surface(
        color = MaterialTheme.colorScheme.primary,
        shadowElevation = 4.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .height(64.dp)
                .padding(horizontal = 8.dp),
            contentAlignment = Alignment.Center
        ) {
            Row(
                modifier = Modifier.align(Alignment.CenterStart),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                TopBarPillButton(
                    label = "MENU",
                    icon = Icons.Filled.Menu,
                    contentColor = topBarContentColor,
                    pillBg = topBarPillBg,
                    onClick = onOpenMenu,
                    testTag = "topbar_menu_btn"
                )
                Box(
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .clip(RoundedCornerShape(8.dp))
                        .background(topBarPillBg)
                        .clickable { onOpenInfo() }
                        .padding(horizontal = 8.dp, vertical = 8.dp)
                        .testTag("topbar_info_btn")
                        .semantics { contentDescription = "Informação do jogo e jornada" },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Info,
                        contentDescription = null,
                        tint = topBarContentColor,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            // Club Crest badge (centered horizontally & vertically, enlarged to 56.dp)
            val crestBitmap = remember(crestPath) {
                if (crestPath.isNullOrBlank()) null
                else {
                    val file = File(crestPath.substringBefore("?t="))
                    if (file.exists()) BitmapFactory.decodeFile(file.absolutePath)?.asImageBitmap() else null
                }
            }

            Box(
                modifier = Modifier
                    .align(Alignment.Center)
                    .size(56.dp)
                    .shadow(4.dp, CircleShape)
                    .clip(CircleShape)
                    .background(Color.White)
                    .border(2.5.dp, CrestBorderGold, CircleShape)
                    .clickable { onPickCrest() }
                    .testTag("club_crest_btn")
                    .semantics { contentDescription = "Alterar emblema do clube" },
                contentAlignment = Alignment.Center
            ) {
                if (crestBitmap != null) {
                    Image(
                        bitmap = crestBitmap,
                        contentDescription = "Emblema do clube",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                } else {
                    Icon(
                        imageVector = Icons.Filled.Shield,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(32.dp)
                    )
                }
            }

            Row(
                modifier = Modifier.align(Alignment.CenterEnd),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                if (isOnGameScreen) {
                    val toggleBg = if (showCourtAsList) Color.White else topBarPillBg
                    val toggleTint = if (showCourtAsList) MaterialTheme.colorScheme.primary else topBarContentColor
                    Box(
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .clip(RoundedCornerShape(8.dp))
                            .background(toggleBg)
                            .clickable { onToggleCourtView() }
                            .padding(horizontal = 8.dp, vertical = 8.dp)
                            .testTag("topbar_court_view_toggle_btn")
                            .semantics {
                                contentDescription = if (showCourtAsList) {
                                    "Mostrar meia quadra"
                                } else {
                                    "Ocultar meia quadra e mostrar 5 em campo em lista"
                                }
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = if (showCourtAsList) {
                                Icons.Outlined.SportsSoccer
                            } else {
                                Icons.Outlined.FormatListBulleted
                            },
                            contentDescription = null,
                            tint = toggleTint,
                            modifier = Modifier.size(19.dp)
                        )
                    }
                }

                Box(
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .clip(RoundedCornerShape(8.dp))
                        .background(topBarPillBg)
                        .clickable { onOpenBackup() }
                        .padding(horizontal = 8.dp, vertical = 8.dp)
                        .testTag("topbar_backup_btn")
                        .semantics { contentDescription = "Backup total" },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Save,
                        contentDescription = null,
                        tint = topBarContentColor,
                        modifier = Modifier.size(18.dp)
                    )
                }

                if (!isOnGameScreen) {
                    TopBarPillButton(
                        label = "JOGO",
                        icon = Icons.Outlined.Timer,
                        contentColor = topBarContentColor,
                        pillBg = topBarPillBg,
                        onClick = onGoToGame,
                        testTag = "topbar_game_btn"
                    )
                }
            }
        }
    }
}

@Composable
private fun TopBarPillButton(
    label: String,
    icon: ImageVector,
    contentColor: Color,
    pillBg: Color,
    onClick: () -> Unit,
    testTag: String
) {
    Box(
        modifier = Modifier
            .minimumInteractiveComponentSize()
            .clip(RoundedCornerShape(8.dp))
            .background(pillBg)
            .clickable { onClick() }
            .padding(horizontal = 8.dp, vertical = 8.dp)
            .testTag(testTag),
        contentAlignment = Alignment.Center
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = contentColor,
                modifier = Modifier.size(17.dp)
            )
            Text(
                text = label,
                color = contentColor,
                fontFamily = SpaceGroteskFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 12.sp
            )
        }
    }
}

@Composable
private fun DrawerMenuButton(
    label: String,
    icon: ImageVector,
    selected: Boolean,
    testTag: String,
    onClick: () -> Unit
) {
    val bg = if (selected) MaterialTheme.colorScheme.primaryContainer else Color(0xFFF1F5F9)
    val contentColor = if (selected) MaterialTheme.colorScheme.primary else TextPrimary

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(48.dp)
            .clip(RoundedCornerShape(8.dp))
            .background(bg)
            .clickable { onClick() }
            .padding(horizontal = 12.dp)
            .testTag(testTag),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Icon(imageVector = icon, contentDescription = null, tint = contentColor, modifier = Modifier.size(20.dp))
        Text(
            text = label,
            color = contentColor,
            fontFamily = SpaceGroteskFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 14.sp
        )
    }
}
