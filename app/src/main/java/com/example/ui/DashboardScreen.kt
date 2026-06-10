package com.example.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.AppLanguage
import com.example.data.Translation
import com.example.ui.theme.*
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen(viewModel: MainViewModel) {
    val lang by viewModel.language.collectAsState()
    val activeTab by viewModel.activeTab.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    val logs by viewModel.savedLogs.collectAsState()

    // Determine current text direction alignment
    val isRtl = lang == AppLanguage.AR
    val currentAlign = if (isRtl) TextAlign.Right else TextAlign.Left
    val layoutDirModifier = if (isRtl) Modifier.fillMaxWidth() else Modifier.fillMaxWidth()

    Scaffold(
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = DiaseGreyBg,
                    titleContentColor = DiaseBlueDark
                ),
                title = {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(end = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text(
                                text = "DIASE",
                                style = MaterialTheme.typography.titleLarge.copy(
                                    fontWeight = FontWeight.Black,
                                    letterSpacing = (-0.5).sp,
                                    fontSize = 24.sp,
                                    color = DiaseBlueDark
                                ),
                                modifier = Modifier.testTag("app_title")
                            )
                            Text(
                                text = if (isRtl) "نظم الخبراء لاتخاذ القرار بالذكاء الاصطناعي" else "EXPERT SYSTEMS ENGINE",
                                style = MaterialTheme.typography.bodySmall.copy(
                                    color = DiaseTextDark.copy(alpha = 0.5f),
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = 1.5.sp
                                )
                            )
                        }

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            // Bilingual toggle switch on Top Bar
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(GeometricBlue50)
                                    .clickable {
                                        viewModel.switchLanguage(
                                            if (lang == AppLanguage.FR) AppLanguage.AR else AppLanguage.FR
                                        )
                                    }
                                    .padding(horizontal = 10.dp, vertical = 6.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Language,
                                    contentDescription = "Language",
                                    tint = DiaseBlueDark,
                                    modifier = Modifier.size(14.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = if (lang == AppLanguage.FR) "AR" else "FR",
                                    color = DiaseBlueDark,
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Black)
                                )
                            }

                            // DZ Badge
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .background(DiaseWhite, RoundedCornerShape(14.dp))
                                    .border(1.dp, GeometricBorder, RoundedCornerShape(14.dp)),
                                contentAlignment = Alignment.Center
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(26.dp)
                                        .background(GeometricBlue50, RoundedCornerShape(8.dp)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = "DZ",
                                        color = DiaseBlueDark,
                                        fontWeight = FontWeight.Black,
                                        fontSize = 11.sp
                                    )
                                }
                            }
                        }
                    }
                }
            )
        },
        bottomBar = {
            // Navigation Bar showing clear modern numbering (#1, #2, #3, #4) as requested
            NavigationBar(
                containerColor = DiaseWhite,
                tonalElevation = 0.dp,
                modifier = Modifier
                    .navigationBarsPadding()
                    .border(BorderStroke(1.dp, GeometricBorder))
            ) {
                NavigationBarItem(
                    selected = activeTab == 0,
                    onClick = { viewModel.setActiveTab(0) },
                    icon = { Icon(Icons.Default.Dashboard, contentDescription = "Engine Status") },
                    label = { 
                        Text(
                            text = if (isRtl) "النظام الخبير" else "Statut Engine",
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        ) 
                    },
                    modifier = Modifier.testTag("nav_tab_init")
                )
                NavigationBarItem(
                    selected = activeTab == 1,
                    onClick = { viewModel.setActiveTab(1) },
                    icon = { Icon(Icons.Default.LocalShipping, contentDescription = "Logistics") },
                    label = { Text(text = "#1 Logistics", maxLines = 1, overflow = TextOverflow.Ellipsis) },
                    modifier = Modifier.testTag("nav_tab_logistics")
                )
                NavigationBarItem(
                    selected = activeTab == 2,
                    onClick = { viewModel.setActiveTab(2) },
                    icon = { Icon(Icons.Default.ReceiptLong, contentDescription = "Fiscal parsing") },
                    label = { Text(text = "#2 Invoices", maxLines = 1, overflow = TextOverflow.Ellipsis) },
                    modifier = Modifier.testTag("nav_tab_fiscal")
                )
                NavigationBarItem(
                    selected = activeTab == 3,
                    onClick = { viewModel.setActiveTab(3) },
                    icon = { Icon(Icons.Default.History, contentDescription = "Saved Logs") },
                    label = { Text(text = "#3 Database", maxLines = 1, overflow = TextOverflow.Ellipsis) },
                    modifier = Modifier.testTag("nav_tab_history")
                )
            }
        },
        containerColor = DiaseGreyBg
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            when (activeTab) {
                0 -> InitTabScreen(viewModel, isRtl)
                1 -> LogisticsTabScreen(viewModel, isRtl, currentAlign)
                2 -> InvoiceTabScreen(viewModel, isRtl, currentAlign)
                3 -> HistoryTabScreen(viewModel, logs, isRtl, currentAlign)
            }

            if (isLoading) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color.Black.copy(alpha = 0.4f))
                        .clickable(enabled = false) {},
                    contentAlignment = Alignment.Center
                ) {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = DiaseWhite),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            CircularProgressIndicator(color = DiaseBlueDark)
                            Spacer(modifier = Modifier.height(16.dp))
                            Text(
                                text = if (isRtl) "DIASE يقوم باتخاذ القرار وتحليل الفهارس القانونية..." else "DIASE analyse la fiscalité et les réglementations...",
                                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                                color = DiaseTextDark
                            )
                        }
                    }
                }
            }
        }
    }
}

// ---------------------- TAB 0: INITIALIZATION SCREEN ----------------------
@Composable
fun InitTabScreen(viewModel: MainViewModel, isRtl: Boolean) {
    val scrollState = rememberScrollState()
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // System Pulse / Dashboard Overview Card
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 16.dp),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = DiaseBlueDark),
            elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Top
                ) {
                    Column {
                        Text(
                            text = if (isRtl) "حالة النظام | SYSTEM STATUS" else "SYSTEM STATUS | status du système",
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = DiaseWhite.copy(alpha = 0.8f),
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 1.sp
                            )
                        )
                        Text(
                            text = if (isRtl) "النظام نشط ومتوافق بالكامل" else "Operational & Compliant",
                            style = MaterialTheme.typography.titleMedium.copy(
                                color = DiaseWhite,
                                fontWeight = FontWeight.Black,
                                fontSize = 18.sp
                            ),
                            modifier = Modifier.padding(top = 4.dp)
                        )
                    }
                    
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color.White.copy(alpha = 0.2f))
                            .padding(horizontal = 10.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = "LIVE",
                            color = DiaseWhite,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Black
                        )
                    }
                }
                
                Spacer(modifier = Modifier.height(16.dp))
                HorizontalDivider(color = Color.White.copy(alpha = 0.2f), thickness = 1.dp)
                Spacer(modifier = Modifier.height(16.dp))
                
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (isRtl) "آخر فحص / Dernier Audit" else "Last Scan / Dernier Audit",
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = DiaseWhite.copy(alpha = 0.7f),
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold
                            )
                        )
                        Text(
                            text = "JOURNAL OFFICIEL NO. 82",
                            style = MaterialTheme.typography.bodySmall.copy(
                                color = DiaseWhite,
                                fontWeight = FontWeight.Bold,
                                fontFamily = FontFamily.Monospace,
                                fontSize = 11.sp
                            ),
                            modifier = Modifier.padding(top = 2.dp)
                        )
                    }
                    
                    Box(
                        modifier = Modifier
                            .height(32.dp)
                            .width(1.dp)
                            .background(Color.White.copy(alpha = 0.2f))
                    )
                    
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .padding(start = 16.dp)
                    ) {
                        Text(
                            text = if (isRtl) "الامتثال / Conformité" else "Compliance / Conformité",
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = DiaseWhite.copy(alpha = 0.7f),
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold
                            )
                        )
                        Text(
                            text = if (isRtl) "100% متوافق قانونياً" else "100% Legal & Compliant",
                            style = MaterialTheme.typography.bodySmall.copy(
                                color = DiaseWhite,
                                fontWeight = FontWeight.Bold,
                                fontSize = 11.sp
                            ),
                            modifier = Modifier.padding(top = 2.dp)
                        )
                    }
                }
            }
        }

        // Active State Badge Card
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 16.dp)
                .border(BorderStroke(1.dp, GeometricBorder), RoundedCornerShape(24.dp)),
            colors = CardDefaults.cardColors(containerColor = DiaseWhite),
            shape = RoundedCornerShape(24.dp),
            elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(10.dp)
                        .clip(CircleShape)
                        .background(DiaseSuccess)
                )
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text(
                        text = Translation.get("status_active", if (isRtl) AppLanguage.AR else AppLanguage.FR),
                        style = MaterialTheme.typography.bodyMedium.copy(
                            fontWeight = FontWeight.Bold,
                            color = DiaseSuccess
                        )
                    )
                    Text(
                        text = Translation.get("status_gazette_loaded", if (isRtl) AppLanguage.AR else AppLanguage.FR),
                        style = MaterialTheme.typography.bodySmall.copy(color = DiaseTextLight)
                    )
                }
            }
        }

        // Architecture list
        Text(
            text = if (isRtl) "الهيكل التنظيمي لمشروع DIASE:" else "Architecture Intégrée DIASE :",
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Black),
            color = DiaseTextDark,
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp),
            textAlign = if (isRtl) TextAlign.Right else TextAlign.Left
        )

        ArchitectureStepCard(
            number = "#1",
            title = if (isRtl) "اتخاذ القرارات والمسارات اللوجستية" else "Routage & Optimisation des Flux",
            desc = if (isRtl) "حساب الطرق المثالية للشحن بين المراكز الصناعية الكبرى (عبر البلاد) مع مراعاة الموسمية ومناخ الجزائر الاستباقي." else "Calcul des trajets optimaux entre hubs économiques (Alger, Sétif, Skikda, Hassi Messaoud) intégrant contraintes de canicules et régimes saisonniers.",
            icon = Icons.Default.Map
        )

        ArchitectureStepCard(
            number = "#2",
            title = if (isRtl) "محلل الضرائب والتحقق الجبائي" else "Audit Fiscal & Facturation Algérienne",
            desc = if (isRtl) "استخراج ذكي لـ (NIF, NIS, RC, Article d'Imposition) والتحقق التلقائي من توافق حسابات الـ TVA القياسية 19% والمخفضة 9%." else "Extraction de métadonnées juridiques obligatoires et recalcul rigoureux des montants TVA à 19% et 9% afin d'éviter tout contrôle fiscal.",
            icon = Icons.Default.FactCheck
        )

        ArchitectureStepCard(
            number = "#3",
            title = if (isRtl) "مطابقة الجريدة الرسمية الجزائرية" else "Base de Références du Journal Officiel",
            desc = if (isRtl) "تدقيق شامل لمطابقة العمليات بالتوافق مع المراسيم التنفيذية المعتمدة (المرسوم 20-302، المرسوم 15-306 لنقل الحساس الجنوبي)." else "Vérification automatisée de conformité au regard des décrets exécutifs douaniers, d'achats publics et de préservations thermiques.",
            icon = Icons.Default.Gavel
        )

        Spacer(modifier = Modifier.height(24.dp))
        Button(
            onClick = { viewModel.setActiveTab(1) },
            modifier = Modifier
                .fillMaxWidth()
                .height(54.dp),
            colors = ButtonDefaults.buttonColors(containerColor = GeometricButtonBg),
            shape = RoundedCornerShape(16.dp)
        ) {
            Text(
                text = if (isRtl) "تفعيل النظام بالكامل ➔" else "INITIALIZE SYSTEM / تهيئة النظام ➔",
                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold, letterSpacing = 0.5.sp)
            )
        }
    }
}

@Composable
fun ArchitectureStepCard(number: String, title: String, desc: String, icon: androidx.compose.ui.graphics.vector.ImageVector) {
    val (bgColor, textColor) = when (number) {
        "#1" -> Pair(GeometricBlue50, DiaseBlueDark)
        "#2" -> Pair(GeometricEmerald50, DiaseSuccess)
        else -> Pair(GeometricAmber50, GeometricAmber700)
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp)
            .border(BorderStroke(1.dp, GeometricBorder), RoundedCornerShape(24.dp)),
        colors = CardDefaults.cardColors(containerColor = DiaseWhite),
        shape = RoundedCornerShape(24.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.Top
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .background(bgColor, RoundedCornerShape(12.dp)),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = number,
                    fontWeight = FontWeight.Black,
                    color = textColor,
                    fontSize = 15.sp
                )
            }
            Spacer(modifier = Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = textColor,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(text = title, fontWeight = FontWeight.Bold, color = DiaseTextDark)
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text(text = desc, style = MaterialTheme.typography.bodySmall, color = DiaseTextLight, lineHeight = 16.sp)
            }
        }
    }
}

// ---------------------- TAB 1: LOGISTICS STRATEGY (#1) ----------------------
@Composable
fun LogisticsTabScreen(viewModel: MainViewModel, isRtl: Boolean, currentAlign: TextAlign) {
    val fromHub by viewModel.selectedFromHub.collectAsState()
    val toHub by viewModel.selectedToHub.collectAsState()
    val cargoType by viewModel.selectedCargoType.collectAsState()
    val seasonality by viewModel.selectedSeasonality.collectAsState()
    val report by viewModel.logisticsReport.collectAsState()
    val enrichedCommentary by viewModel.geminiEnrichedReport.collectAsState()

    var showFromMenu by remember { mutableStateOf(false) }
    var showToMenu by remember { mutableStateOf(false) }

    val scrollState = rememberScrollState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
            .padding(16.dp)
    ) {
        Text(
            text = Translation.get("operational_decisions", if (isRtl) AppLanguage.AR else AppLanguage.FR),
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Black),
            color = DiaseBlueDark,
            textAlign = currentAlign,
            modifier = Modifier.fillMaxWidth().testTag("tab_title_logistics")
        )
        Text(
            text = if (isRtl) "قم بتسمية معايير النقل ومراكز الفرز لحساب طرق الشحن ومطابقة القوانين" else "Configurez les métriques de fret d'Algérie pour analyser l'itinéraire et les décrets.",
            style = MaterialTheme.typography.bodySmall,
            color = DiaseTextLight,
            textAlign = currentAlign,
            modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp)
        )

        // Configuration Card
        Card(
            modifier = Modifier.fillMaxWidth().border(BorderStroke(1.dp, GeometricBorder), RoundedCornerShape(24.dp)),
            colors = CardDefaults.cardColors(containerColor = DiaseWhite),
            shape = RoundedCornerShape(24.dp),
            elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                // FROM HUB Dropdown
                Text(
                    text = Translation.get("hub_from", if (isRtl) AppLanguage.AR else AppLanguage.FR),
                    fontWeight = FontWeight.Bold,
                    color = DiaseTextDark,
                    style = MaterialTheme.typography.bodyMedium,
                    textAlign = currentAlign,
                    modifier = Modifier.fillMaxWidth()
                )
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 6.dp)
                        .border(1.dp, GeometricBorder, RoundedCornerShape(12.dp))
                        .clickable { showFromMenu = true }
                        .padding(14.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(text = Translation.get(fromHub.lowercase().replace(" ", "_"), if (isRtl) AppLanguage.AR else AppLanguage.FR), color = DiaseTextDark, style = MaterialTheme.typography.bodyMedium)
                        Icon(imageVector = Icons.Default.ArrowDropDown, contentDescription = null, tint = DiaseBlueDark)
                    }
                    DropdownMenu(expanded = showFromMenu, onDismissRequest = { showFromMenu = false }) {
                        viewModel.hubFromOptions.forEach { hub ->
                            DropdownMenuItem(
                                text = { Text(Translation.get(hub.lowercase().replace(" ", "_"), if (isRtl) AppLanguage.AR else AppLanguage.FR)) },
                                onClick = {
                                    viewModel.setSelectedFromHub(hub)
                                    showFromMenu = false
                                }
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // TO HUB Dropdown
                Text(
                    text = Translation.get("hub_to", if (isRtl) AppLanguage.AR else AppLanguage.FR),
                    fontWeight = FontWeight.Bold,
                    color = DiaseTextDark,
                    style = MaterialTheme.typography.bodyMedium,
                    textAlign = currentAlign,
                    modifier = Modifier.fillMaxWidth()
                )
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 6.dp)
                        .border(1.dp, GeometricBorder, RoundedCornerShape(12.dp))
                        .clickable { showToMenu = true }
                        .padding(14.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(text = Translation.get(toHub.lowercase().replace(" ", "_"), if (isRtl) AppLanguage.AR else AppLanguage.FR), color = DiaseTextDark, style = MaterialTheme.typography.bodyMedium)
                        Icon(imageVector = Icons.Default.ArrowDropDown, contentDescription = null, tint = DiaseBlueDark)
                    }
                    DropdownMenu(expanded = showToMenu, onDismissRequest = { showToMenu = false }) {
                        viewModel.hubToOptions.forEach { hub ->
                            DropdownMenuItem(
                                text = { Text(Translation.get(hub.lowercase().replace(" ", "_"), if (isRtl) AppLanguage.AR else AppLanguage.FR)) },
                                onClick = {
                                    viewModel.setSelectedToHub(hub)
                                    showToMenu = false
                                }
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // CARGO TYPE Selector
                Text(
                    text = Translation.get("cargo_type", if (isRtl) AppLanguage.AR else AppLanguage.FR),
                    fontWeight = FontWeight.Bold,
                    color = DiaseTextDark,
                    modifier = Modifier.fillMaxWidth(),
                    textAlign = currentAlign
                )
                Column(modifier = Modifier.padding(vertical = 6.dp)) {
                    viewModel.cargoOptions.forEach { cargo ->
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { viewModel.setSelectedCargoType(cargo) }
                                .padding(vertical = 4.dp)
                        ) {
                            RadioButton(
                                selected = cargoType == cargo,
                                onClick = { viewModel.setSelectedCargoType(cargo) },
                                colors = RadioButtonDefaults.colors(selectedColor = DiaseBlueDark)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = Translation.get(cargo, if (isRtl) AppLanguage.AR else AppLanguage.FR),
                                style = MaterialTheme.typography.bodyMedium,
                                color = DiaseTextDark
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // SEASONALITY ADJUSTMENT
                Text(
                    text = Translation.get("seasonality", if (isRtl) AppLanguage.AR else AppLanguage.FR),
                    fontWeight = FontWeight.Bold,
                    color = DiaseTextDark,
                    modifier = Modifier.fillMaxWidth(),
                    textAlign = currentAlign
                )
                Column(modifier = Modifier.padding(vertical = 6.dp)) {
                    viewModel.seasonalityOptions.forEach { season ->
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { viewModel.setSelectedSeasonality(season) }
                                .padding(vertical = 4.dp)
                        ) {
                            RadioButton(
                                selected = seasonality == season,
                                onClick = { viewModel.setSelectedSeasonality(season) },
                                colors = RadioButtonDefaults.colors(selectedColor = DiaseBlueLight)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = Translation.get(season, if (isRtl) AppLanguage.AR else AppLanguage.FR),
                                style = MaterialTheme.typography.bodySmall,
                                color = DiaseTextDark,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // CALCULATION ACTION BUTTON
                Button(
                    onClick = { viewModel.analyzeLogistics() },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp)
                        .testTag("btn_calculate_logistics"),
                    colors = ButtonDefaults.buttonColors(containerColor = GeometricButtonBg),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Icon(imageVector = Icons.Default.QueryStats, contentDescription = null)
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(
                        text = Translation.get("calculate_route", if (isRtl) AppLanguage.AR else AppLanguage.FR),
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // DECISION OUTCOME REPORT BOX
        AnimatedVisibility(
            visible = report != null,
            enter = fadeIn() + expandVertically(),
            exit = fadeOut() + shrinkVertically()
        ) {
            val r = report
            if (r != null) {
                val isReportRisk = r.complianceStatus == "RISK"

                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 16.dp),
                    colors = CardDefaults.cardColors(containerColor = DiaseWhite),
                    shape = RoundedCornerShape(24.dp),
                    border = BorderStroke(
                        width = 1.5.dp,
                        color = if (isReportRisk) DiaseWarning else DiaseSuccess
                    ),
                    elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
                ) {
                    Column(modifier = Modifier.padding(20.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = Translation.get("decision_results", if (isRtl) AppLanguage.AR else AppLanguage.FR),
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = if (isReportRisk) DiaseWarning else DiaseSuccess
                            )

                            // Status Badge
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(if (isReportRisk) DiaseWarning.copy(alpha = 0.15f) else DiaseSuccess.copy(alpha = 0.15f))
                                    .padding(horizontal = 8.dp, vertical = 4.dp)
                            ) {
                                Text(
                                    text = if (isRtl) {
                                        if (isReportRisk) "مخاطر قانونية!" else "متوافق"
                                    } else {
                                        if (isReportRisk) "RISK DETECTED" else "CONFORME"
                                    },
                                    color = if (isReportRisk) DiaseWarning else DiaseSuccess,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 11.sp
                                )
                            }
                        }

                        HorizontalDivider(modifier = Modifier.padding(vertical = 12.dp), color = GeometricBorder, thickness = 1.dp)

                        // Routing metrics
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column {
                                Text(text = if (isRtl) "المسار المختار:" else "Route assignée:", style = MaterialTheme.typography.bodySmall, color = DiaseTextLight)
                                Text(text = r.selectedRoute, fontWeight = FontWeight.Bold, color = DiaseTextDark)
                            }
                            Column(horizontalAlignment = Alignment.End) {
                                Text(text = if (isRtl) "المسافة الكلية:" else "Distance brute:", style = MaterialTheme.typography.bodySmall, color = DiaseTextLight)
                                Text(text = "${r.distanceKm} Km", fontWeight = FontWeight.Black, color = DiaseBlueDark)
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        Text(
                            text = Translation.get("optimal_route", if (isRtl) AppLanguage.AR else AppLanguage.FR),
                            fontWeight = FontWeight.Bold,
                            color = DiaseTextDark,
                            style = MaterialTheme.typography.bodySmall,
                            textAlign = currentAlign,
                            modifier = Modifier.fillMaxWidth()
                        )
                        Text(
                            text = r.routingAdvice,
                            style = MaterialTheme.typography.bodyMedium,
                            color = DiaseTextDark,
                            textAlign = currentAlign,
                            modifier = Modifier.fillMaxWidth()
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        // Seasonality text
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(DiaseGreyBg)
                                .padding(12.dp)
                        ) {
                            Text(
                                text = "💡 " + r.seasonalEffect,
                                style = MaterialTheme.typography.bodySmall,
                                color = DiaseTextDark,
                                textAlign = currentAlign,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        // Gazette Verification
                        Text(
                            text = Translation.get("compliance_badge", if (isRtl) AppLanguage.AR else AppLanguage.FR),
                            fontWeight = FontWeight.Bold,
                            color = if (isReportRisk) DiaseWarning else DiaseSuccess,
                            style = MaterialTheme.typography.bodySmall,
                            textAlign = currentAlign,
                            modifier = Modifier.fillMaxWidth()
                        )
                        Text(
                            text = r.gazetteVerification,
                            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                            color = DiaseTextDark,
                            textAlign = currentAlign,
                            modifier = Modifier.fillMaxWidth()
                        )

                        // If enriched live Gemini data is found
                        if (enrichedCommentary.isNotEmpty()) {
                            Spacer(modifier = Modifier.height(16.dp))
                            Text(
                                text = "✨ " + (if (isRtl) "تحليل الذكاء الاصطناعي مع التتبع الجغرافي (Gemini 3.5):" else "Analyse augmentée d'Intégrité IA (Gemini 3.5) :"),
                                fontWeight = FontWeight.Bold,
                                color = DiaseBlueLight,
                                style = MaterialTheme.typography.bodySmall,
                                textAlign = currentAlign,
                                modifier = Modifier.fillMaxWidth()
                            )
                            Text(
                                text = enrichedCommentary,
                                style = MaterialTheme.typography.bodySmall,
                                color = DiaseTextDark,
                                textAlign = currentAlign,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        // PERSIST TO DATABASE DIRECT ACTION
                        Button(
                            onClick = { 
                                viewModel.saveLogisticsToDatabase()
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (isReportRisk) DiaseWarning else DiaseSuccess
                            ),
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("btn_save_logistics_log")
                        ) {
                            Icon(imageVector = Icons.Default.Save, contentDescription = null)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = Translation.get("btn_save_log", if (isRtl) AppLanguage.AR else AppLanguage.FR),
                                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold)
                            )
                        }
                    }
                }
            }
        }
    }
}

// ---------------------- TAB 2: FISCAL INVOICE AUDITOR (#2) ----------------------
@Composable
fun InvoiceTabScreen(viewModel: MainViewModel, isRtl: Boolean, currentAlign: TextAlign) {
    val selectedPresetIndex by viewModel.selectedPresetIndex.collectAsState()
    val invoiceText by viewModel.invoiceText.collectAsState()
    val report by viewModel.invoiceReport.collectAsState()
    val enrichedCommentary by viewModel.geminiEnrichedReport.collectAsState()

    val scrollState = rememberScrollState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
            .padding(16.dp)
    ) {
        Text(
            text = Translation.get("facture_parsing_section", if (isRtl) AppLanguage.AR else AppLanguage.FR),
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Black),
            color = DiaseBlueDark,
            textAlign = currentAlign,
            modifier = Modifier.fillMaxWidth().testTag("tab_title_fiscal")
        )
        Text(
            text = if (isRtl) "اختر ملف فاتورة أو الصق النص البرمجي الجبائي لاستخراج معلومات NIF/NIS والتحقق من TVA" else "Auditez vos factures d'approvisionnement en un clic selon les dispositions de TVA d'Algérie.",
            style = MaterialTheme.typography.bodySmall,
            color = DiaseTextLight,
            textAlign = currentAlign,
            modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp)
        )

        // Preset Options Selector - Simulate File Upload
        Text(
            text = Translation.get("invoice_select_preset", if (isRtl) AppLanguage.AR else AppLanguage.FR),
            fontWeight = FontWeight.Bold,
            color = DiaseTextDark,
            style = MaterialTheme.typography.bodySmall,
            modifier = Modifier.fillMaxWidth(),
            textAlign = currentAlign
        )
        Spacer(modifier = Modifier.height(6.dp))
        
        viewModel.invoicePresets.forEachIndexed { idx, preset ->
            val isSelected = selectedPresetIndex == idx
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp)
                    .border(
                        BorderStroke(
                            width = if (isSelected) 1.5.dp else 1.0.dp,
                            color = if (isSelected) DiaseBlueDark else GeometricBorder
                        ),
                        RoundedCornerShape(16.dp)
                    )
                    .clickable { viewModel.selectInvoicePreset(idx) },
                colors = CardDefaults.cardColors(
                    containerColor = if (isSelected) GeometricBlue50 else DiaseWhite
                ),
                shape = RoundedCornerShape(16.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(24.dp)
                            .clip(CircleShape)
                            .background(if (isSelected) DiaseBlueDark else GeometricBlue50),
                        contentAlignment = Alignment.Center
                    ) {
                        if (isSelected) {
                            Icon(imageVector = Icons.Default.Check, contentDescription = null, sizeX(12), tint = DiaseWhite)
                        } else {
                            Text(text = "${idx + 1}", fontWeight = FontWeight.Bold, fontSize = 12.sp, color = DiaseBlueDark)
                        }
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(
                        text = if (isRtl) preset.titleAr else preset.titleFr,
                        style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
                        color = DiaseTextDark,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Raw Input text panel
        Text(
            text = Translation.get("invoice_text_input", if (isRtl) AppLanguage.AR else AppLanguage.FR),
            fontWeight = FontWeight.Bold,
            color = DiaseTextDark,
            style = MaterialTheme.typography.bodySmall,
            modifier = Modifier.fillMaxWidth(),
            textAlign = currentAlign
        )
        Spacer(modifier = Modifier.height(6.dp))
        OutlinedTextField(
            value = invoiceText,
            onValueChange = { viewModel.updateInvoiceText(it) },
            modifier = Modifier
                .fillMaxWidth()
                .height(140.dp)
                .testTag("invoice_raw_text_input"),
            shape = RoundedCornerShape(16.dp),
            textStyle = MaterialTheme.typography.bodySmall.copy(fontFamily = FontFamily.Monospace),
            placeholder = { Text(text = if (isRtl) "الصق بيانات الفاتورة هنا..." else "Collez les détails de la facture ici...", style = MaterialTheme.typography.bodySmall) },
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = DiaseWhite,
                unfocusedContainerColor = DiaseWhite,
                focusedBorderColor = DiaseBlueDark,
                unfocusedBorderColor = GeometricBorder
            )
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Trigger Analysis BUTTON
        Button(
            onClick = { viewModel.analyzeInvoice() },
            modifier = Modifier
                .fillMaxWidth()
                .height(54.dp)
                .testTag("btn_parse_invoice"),
            colors = ButtonDefaults.buttonColors(containerColor = GeometricButtonBg),
            shape = RoundedCornerShape(16.dp)
        ) {
            Icon(imageVector = Icons.Default.Analytics, contentDescription = null)
            Spacer(modifier = Modifier.width(12.dp))
            Text(
                text = Translation.get("invoice_parse_btn", if (isRtl) AppLanguage.AR else AppLanguage.FR),
                fontWeight = FontWeight.Bold
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Outlined outcomes
        AnimatedVisibility(
            visible = report != null,
            enter = fadeIn() + expandVertically(),
            exit = fadeOut() + shrinkVertically()
        ) {
            val r = report
            if (r != null) {
                val isRisk = r.auditStatus == "RISK"
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = DiaseWhite),
                    shape = RoundedCornerShape(24.dp),
                    border = BorderStroke(1.5.dp, if (isRisk) DiaseWarning else DiaseSuccess),
                    elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
                ) {
                    Column(modifier = Modifier.padding(20.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = Translation.get("parsing_results", if (isRtl) AppLanguage.AR else AppLanguage.FR),
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = if (isRisk) DiaseWarning else DiaseSuccess
                            )

                            // Status badge
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(if (isRisk) DiaseWarning.copy(alpha = 0.15f) else DiaseSuccess.copy(alpha = 0.15f))
                                    .padding(horizontal = 8.dp, vertical = 4.dp)
                            ) {
                                Text(
                                    text = if (isRtl) {
                                        if (isRisk) "خطر جبائي!" else "مطابق"
                                    } else {
                                        if (isRisk) "ALERT RISK" else "SECURE"
                                    },
                                    color = if (isRisk) DiaseWarning else DiaseSuccess,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 11.sp
                                )
                            }
                        }

                        HorizontalDivider(modifier = Modifier.padding(vertical = 12.dp), color = GeometricBorder, thickness = 1.dp)

                        // Extracted Identifiers grid
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            IdentifierValueRow(label = Translation.get("nif", if (isRtl) AppLanguage.AR else AppLanguage.FR), value = r.nif, isRtl)
                            IdentifierValueRow(label = Translation.get("nis", if (isRtl) AppLanguage.AR else AppLanguage.FR), value = r.nis, isRtl)
                            IdentifierValueRow(label = Translation.get("rc", if (isRtl) AppLanguage.AR else AppLanguage.FR), value = r.rc, isRtl)
                            IdentifierValueRow(label = Translation.get("article_imposition", if (isRtl) AppLanguage.AR else AppLanguage.FR), value = r.articleImposition, isRtl)
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        // Calculations block
                        Text(text = if (isRtl) "التذكرة الحسابية والضرائب الفيدرالية:" else "Recapitulatif Budgétaire & Taxes :", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodySmall, color = DiaseTextDark, textAlign = currentAlign, modifier = Modifier.fillMaxWidth())
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(DiaseGreyBg)
                                .padding(12.dp)
                        ) {
                            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                InvoiceSummaryLine(label = Translation.get("subtotal", if (isRtl) AppLanguage.AR else AppLanguage.FR), value = "${String.format("%,.2f", r.subtotal)} DZD", isRtl)
                                InvoiceSummaryLine(label = Translation.get("tva_rate", if (isRtl) AppLanguage.AR else AppLanguage.FR), value = "${(r.tvaRate * 100).toInt()}%", isRtl)
                                InvoiceSummaryLine(label = Translation.get("tva_amount", if (isRtl) AppLanguage.AR else AppLanguage.FR), value = "${String.format("%,.2f", r.tvaAmount)} DZD", isRtl)
                                HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp), color = GeometricBorder, thickness = 1.dp)
                                InvoiceSummaryLine(label = Translation.get("total_ttc", if (isRtl) AppLanguage.AR else AppLanguage.FR), value = "${String.format("%,.2f", r.totalTtc)} DZD", isRtl, bold = true)
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        // Audit notes
                        Text(
                            text = Translation.get("accounting_log_status", if (isRtl) AppLanguage.AR else AppLanguage.FR),
                            fontWeight = FontWeight.Bold,
                            color = DiaseTextDark,
                            style = MaterialTheme.typography.bodySmall,
                            textAlign = currentAlign,
                            modifier = Modifier.fillMaxWidth()
                        )
                        Text(
                            text = r.auditNotes,
                            style = MaterialTheme.typography.bodySmall,
                            color = if (isRisk) DiaseWarning else DiaseTextDark,
                            textAlign = currentAlign,
                            modifier = Modifier.fillMaxWidth()
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        // Gazette matched
                        Text(
                            text = if (isRtl) "دليل المراسيم والالتزام بمدونات الضرائب:" else "Référence réglementaire (Code des Taxes) :",
                            fontWeight = FontWeight.Bold,
                            color = DiaseBlueLight,
                            style = MaterialTheme.typography.bodySmall,
                            textAlign = currentAlign,
                            modifier = Modifier.fillMaxWidth()
                        )
                        Text(
                            text = r.gazetteVerification,
                            style = MaterialTheme.typography.bodySmall,
                            color = DiaseTextDark,
                            textAlign = currentAlign,
                            modifier = Modifier.fillMaxWidth()
                        )

                        // Enriched commentary if exists
                        if (enrichedCommentary.isNotEmpty()) {
                            Spacer(modifier = Modifier.height(14.dp))
                            Text(
                                text = "✨ " + (if (isRtl) "دليل المطابقة المالية المدعوم بالذكاء الاصطناعي (Gemini 3.5):" else "Audit Fiscal Amélioré (Gemini 3.5) :"),
                                fontWeight = FontWeight.Bold,
                                color = DiaseBlueLight,
                                style = MaterialTheme.typography.bodySmall,
                                textAlign = currentAlign,
                                modifier = Modifier.fillMaxWidth()
                            )
                            Text(
                                text = enrichedCommentary,
                                style = MaterialTheme.typography.bodySmall,
                                color = DiaseTextDark,
                                textAlign = currentAlign,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        // SAVE BUTTON FOR DATABASE
                        Button(
                            onClick = { viewModel.saveInvoiceToDatabase() },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (isRisk) DiaseWarning else DiaseSuccess
                            ),
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("btn_save_invoice_log")
                        ) {
                            Icon(imageVector = Icons.Default.CloudUpload, contentDescription = null)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = Translation.get("btn_save_log", if (isRtl) AppLanguage.AR else AppLanguage.FR),
                                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun IdentifierValueRow(label: String, value: String, isRtl: Boolean) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = if (isRtl) Arrangement.End else Arrangement.Start,
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (isRtl) {
            Text(text = value, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodySmall, color = DiaseTextDark, modifier = Modifier.padding(end = 6.dp))
            Text(text = label, style = MaterialTheme.typography.bodySmall, color = DiaseTextLight)
        } else {
            Text(text = label, style = MaterialTheme.typography.bodySmall, color = DiaseTextLight)
            Text(text = value, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodySmall, color = DiaseTextDark, modifier = Modifier.padding(start = 6.dp))
        }
    }
}

@Composable
fun InvoiceSummaryLine(label: String, value: String, isRtl: Boolean, bold: Boolean = false) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (isRtl) {
            Text(text = value, fontWeight = if (bold) FontWeight.Black else FontWeight.Bold, color = if (bold) DiaseBlueDark else DiaseTextDark, style = MaterialTheme.typography.bodySmall)
            Text(text = label, style = MaterialTheme.typography.bodySmall, fontWeight = if (bold) FontWeight.Bold else FontWeight.Normal)
        } else {
            Text(text = label, style = MaterialTheme.typography.bodySmall, fontWeight = if (bold) FontWeight.Bold else FontWeight.Normal)
            Text(text = value, fontWeight = if (bold) FontWeight.Black else FontWeight.Bold, color = if (bold) DiaseBlueDark else DiaseTextDark, style = MaterialTheme.typography.bodySmall)
        }
    }
}

// ---------------------- TAB 3: THE HISTORY SQL ROOM DATABASE (#3) ----------------------
@Composable
fun HistoryTabScreen(
    viewModel: MainViewModel,
    logs: List<com.example.data.OperationLog>,
    isRtl: Boolean,
    currentAlign: TextAlign
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = Translation.get("logs_history", if (isRtl) AppLanguage.AR else AppLanguage.FR),
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Black),
                    color = DiaseBlueDark,
                    textAlign = currentAlign,
                    modifier = Modifier.fillMaxWidth()
                )
                Text(
                    text = if (isRtl) "بطاقات اتخاذ القرار وعمليات التدقيق والفرز المخزنة في قاعدة البيانات" else "Audits d'intégrité enregistrés localement en BD SQLite Room.",
                    style = MaterialTheme.typography.bodySmall,
                    color = DiaseTextLight,
                    textAlign = currentAlign,
                    modifier = Modifier.fillMaxWidth()
                )
            }

            if (logs.isNotEmpty()) {
                IconButton(
                    onClick = { viewModel.clearHistory() },
                    modifier = Modifier.testTag("btn_clear_history")
                ) {
                    Icon(imageVector = Icons.Default.DeleteSweep, contentDescription = "Clear all", tint = DiaseWarning)
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        if (logs.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        imageVector = Icons.Default.Inbox,
                        contentDescription = null,
                        modifier = Modifier.size(64.dp),
                        tint = DiaseTextLight.copy(alpha = 0.5f)
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = Translation.get("logs_empty", if (isRtl) AppLanguage.AR else AppLanguage.FR),
                        style = MaterialTheme.typography.bodyMedium,
                        color = DiaseTextLight,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(horizontal = 24.dp)
                    )
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .testTag("history_logs_list"),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(logs, key = { it.id }) { log ->
                    LogHistoryCard(log, onDelete = { viewModel.deleteLog(log.id) }, isRtl, currentAlign)
                }
            }
        }
    }
}

@Composable
fun LogHistoryCard(log: com.example.data.OperationLog, onDelete: () -> Unit, isRtl: Boolean, currentAlign: TextAlign) {
    val isRisk = log.complianceStatus == "RISK"
    val isLogistics = log.logType == "LOGISTICS"
    
    val sdf = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault())
    val timestampString = sdf.format(Date(log.timestamp))

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("log_item_${log.id}")
            .border(
                BorderStroke(
                    width = 1.dp,
                    color = if (isRisk) DiaseWarning.copy(alpha = 0.5f) else GeometricBorder
                ),
                RoundedCornerShape(24.dp)
            ),
        colors = CardDefaults.cardColors(containerColor = DiaseWhite),
        shape = RoundedCornerShape(24.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(28.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(if (isLogistics) DiaseBlueDark.copy(alpha = 0.1f) else DiaseYellowAccent.copy(alpha = 0.1f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = if (isLogistics) Icons.Default.LocalShipping else Icons.Default.Percent,
                            contentDescription = null,
                            tint = if (isLogistics) DiaseBlueDark else DiaseYellowAccent,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = if (isLogistics) {
                            if (isRtl) "التحسين اللوجستي" else "Audit Logistique (#1)"
                        } else {
                            if (isRtl) "التدقيق المالي والجبائي" else "Audit Fiscal (#2)"
                        },
                        fontWeight = FontWeight.Bold,
                        color = DiaseTextDark
                    )
                }

                IconButton(onClick = onDelete, modifier = Modifier.size(24.dp)) {
                    Icon(imageVector = Icons.Default.Delete, contentDescription = "Delete", tint = DiaseTextLight, modifier = Modifier.size(18.dp))
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Sub-details depending on log type
            if (isLogistics) {
                Text(
                    text = "${log.hubFrom} ➔ ${log.hubTo}",
                    fontWeight = FontWeight.Bold,
                    color = DiaseBlueLight,
                    style = MaterialTheme.typography.bodySmall,
                    textAlign = currentAlign,
                    modifier = Modifier.fillMaxWidth()
                )
                Text(
                    text = log.description,
                    style = MaterialTheme.typography.bodySmall,
                    color = DiaseTextDark,
                    textAlign = currentAlign,
                    modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)
                )
            } else {
                Text(
                    text = "NIF: ${log.nif} | RC: ${log.rc}",
                    fontWeight = FontWeight.Bold,
                    color = DiaseTextDark,
                    style = MaterialTheme.typography.bodySmall,
                    textAlign = currentAlign,
                    modifier = Modifier.fillMaxWidth()
                )
                Text(
                    text = "${log.description} | Net HT: ${String.format("%,.2f", log.subtotal)} | Total TTC: ${String.format("%,.2f", log.totalTtc)} DZD",
                    style = MaterialTheme.typography.bodySmall,
                    color = DiaseTextDark,
                    textAlign = currentAlign,
                    modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)
                )
            }

            HorizontalDivider(modifier = Modifier.padding(vertical = 10.dp), color = GeometricBorder, thickness = 1.dp)

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(text = "📅 $timestampString", style = MaterialTheme.typography.bodySmall, color = DiaseTextLight)

                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(if (isRisk) DiaseWarning.copy(alpha = 0.12f) else DiaseSuccess.copy(alpha = 0.12f))
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = if (isRtl) {
                            if (isRisk) "مخالفة كشفت!" else "مطابق بالكامل"
                        } else {
                            if (isRisk) "ALERT RISK" else "COMPLIANT"
                        },
                        color = if (isRisk) DiaseWarning else DiaseSuccess,
                        fontWeight = FontWeight.Bold,
                        fontSize = 10.sp
                    )
                }
            }
        }
    }
}

// Helper spacer function to avoid unresolved resource calls and maintain simple size scaling
fun sizeX(size: Int): androidx.compose.ui.Modifier {
    return Modifier.size(size.dp)
}
