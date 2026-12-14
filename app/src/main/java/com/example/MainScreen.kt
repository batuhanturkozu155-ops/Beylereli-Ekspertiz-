package com.example

import android.Manifest
import android.content.Context
import android.graphics.Bitmap
import android.graphics.ImageDecoder
import android.net.Uri
import android.os.Build
import android.provider.MediaStore
import android.util.Log
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.FileProvider
import coil.compose.AsyncImage
import com.example.ui.theme.*
import java.io.File

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScreen(viewModel: AiViewModel) {
    var currentTab by remember { mutableStateOf("scan") }
    val uiState by viewModel.uiState.collectAsState()
    val context = LocalContext.current

    var selectedImageUri by remember { mutableStateOf<Uri?>(null) }
    var tempCameraUri by remember { mutableStateOf<Uri?>(null) }

    // Gallery Picker
    val galleryLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            selectedImageUri = uri
            loadBitmapAndAnalyze(context, uri, viewModel)
        }
    }

    // Camera Capture
    val cameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicture()
    ) { success ->
        if (success && tempCameraUri != null) {
            val uri = tempCameraUri!!
            selectedImageUri = uri
            loadBitmapAndAnalyze(context, uri, viewModel)
        }
    }

    // Camera Permission Launcher
    val cameraPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            val photoFile = File(context.cacheDir, "temp_rosary_${System.currentTimeMillis()}.jpg")
            val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", photoFile)
            tempCameraUri = uri
            cameraLauncher.launch(uri)
        }
    }

    // Default select first item if idle
    LaunchedEffect(Unit) {
        if (uiState is ScanUiState.Idle) {
            viewModel.selectPresetItem(RosaryRepository.items[0])
        }
    }

    Scaffold(
        containerColor = BgDark,
        topBar = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(BgDark)
                    .padding(horizontal = 16.dp, vertical = 12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Brand / Logo
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(42.dp)
                                .border(1.dp, GoldColor, CircleShape)
                                .background(CardDark, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "B",
                                color = TextLight,
                                fontWeight = FontWeight.Bold,
                                fontFamily = FontFamily.Serif,
                                fontSize = 22.sp
                            )
                        }
                        Column {
                            Text(
                                text = "BEYLERELİ TESBİH",
                                color = GoldColor,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 2.sp
                            )
                            Text(
                                text = "Tanıma & Bakım Asistanı",
                                color = TextLight,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    // Tabs
                    Row(
                        modifier = Modifier
                            .background(CardDark, RoundedCornerShape(10.dp))
                            .border(1.dp, BorderDark, RoundedCornerShape(10.dp))
                            .padding(4.dp),
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(if (currentTab == "scan") GoldColor else Color.Transparent)
                                .clickable { currentTab = "scan" }
                                .padding(horizontal = 12.dp, vertical = 7.dp)
                        ) {
                            Text(
                                text = "Tanı",
                                color = if (currentTab == "scan") Color(0xFF14110d) else MutedText,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp
                            )
                        }
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(if (currentTab == "guide") GoldColor else Color.Transparent)
                                .clickable { currentTab = "guide" }
                                .padding(horizontal = 12.dp, vertical = 7.dp)
                        ) {
                            Text(
                                text = "Rehber",
                                color = if (currentTab == "guide") Color(0xFF14110d) else MutedText,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp
                            )
                        }
                    }
                }
                HorizontalDivider(
                    modifier = Modifier.padding(top = 12.dp),
                    thickness = 1.dp,
                    color = BorderDark
                )
            }
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            if (currentTab == "scan") {
                // Info Card: Firebase AI Logic active
                item {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = CardDark),
                        border = BorderStroke(1.dp, BorderDark),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(
                                text = "Yapay Zeka Analiz Asistanı",
                                color = GoldColor,
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Firebase AI Logic (Gemini) ile güçlendirilmiştir. Fotoğraf yüklediğinizde tesbih dokusu otomatik olarak analiz edilir.",
                                color = MutedText,
                                fontSize = 12.sp,
                                lineHeight = 16.sp
                            )
                        }
                    }
                }

                // Scan Action Card
                item {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = CardDark),
                        border = BorderStroke(1.dp, BorderDark),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(
                                text = "Mezat & Koleksiyon Tesbih Analizi",
                                color = TextLight,
                                fontWeight = FontWeight.Bold,
                                fontSize = 18.sp
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "Tesbihin fotoğrafını çek veya seç; görseldeki dokuya göre olası malzeme türünü ve bakım kurallarını incele.",
                                color = MutedText,
                                fontSize = 13.sp,
                                lineHeight = 18.sp
                            )
                            Spacer(modifier = Modifier.height(14.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Button(
                                    onClick = {
                                        cameraPermissionLauncher.launch(Manifest.permission.CAMERA)
                                    },
                                    modifier = Modifier.weight(1f),
                                    colors = ButtonDefaults.buttonColors(containerColor = GoldColor),
                                    shape = RoundedCornerShape(10.dp)
                                ) {
                                    Icon(Icons.Default.CameraAlt, contentDescription = null, tint = Color(0xFF14110d))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Kamera ile Çek", color = Color(0xFF14110d), fontWeight = FontWeight.Bold)
                                }

                                OutlinedButton(
                                    onClick = {
                                        galleryLauncher.launch(
                                            PickVisualMediaRequest(
                                                ActivityResultContracts.PickVisualMedia.ImageOnly
                                            )
                                        )
                                    },
                                    modifier = Modifier.weight(1f),
                                    colors = ButtonDefaults.outlinedButtonColors(contentColor = TextLight),
                                    border = BorderStroke(1.dp, BorderDark),
                                    shape = RoundedCornerShape(10.dp)
                                ) {
                                    Icon(Icons.Default.PhotoLibrary, contentDescription = null, tint = TextLight)
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Galeriden Seç", fontWeight = FontWeight.SemiBold)
                                }
                            }

                            // Quick Chips
                            Spacer(modifier = Modifier.height(14.dp))
                            LazyRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                items(RosaryRepository.items) { preset ->
                                    val isSelected = (uiState is ScanUiState.Success && (uiState as ScanUiState.Success).item.name == preset.name)
                                    Surface(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(999.dp))
                                            .clickable { viewModel.selectPresetItem(preset) },
                                        color = if (isSelected) GoldColor else CardSubDark,
                                        border = BorderStroke(1.dp, if (isSelected) GoldColor else BorderDark)
                                    ) {
                                        Text(
                                            text = preset.name,
                                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                            color = if (isSelected) Color(0xFF14110d) else TextLight,
                                            fontSize = 12.sp,
                                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                                        )
                                    }
                                }
                            }

                            // Selected Image Preview
                            if (selectedImageUri != null) {
                                Spacer(modifier = Modifier.height(14.dp))
                                AsyncImage(
                                    model = selectedImageUri,
                                    contentDescription = "Seçilen tesbih",
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(200.dp)
                                        .clip(RoundedCornerShape(10.dp))
                                        .border(1.dp, BorderDark, RoundedCornerShape(10.dp)),
                                    contentScale = ContentScale.Crop
                                )
                            }
                        }
                    }
                }

                // Result Card
                item {
                    when (val state = uiState) {
                        is ScanUiState.Loading -> {
                            Card(
                                colors = CardDefaults.cardColors(containerColor = CardDark),
                                border = BorderStroke(1.dp, BorderDark),
                                shape = RoundedCornerShape(14.dp)
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(24.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    CircularProgressIndicator(color = GoldColor)
                                    Text(
                                        text = "Fotoğraftaki tesbih dokusu, rengi ve ışığı analiz ediliyor...",
                                        color = GoldColor,
                                        fontWeight = FontWeight.SemiBold,
                                        fontSize = 14.sp
                                    )
                                }
                            }
                        }
                        is ScanUiState.Error -> {
                            Card(
                                colors = CardDefaults.cardColors(containerColor = CardDark),
                                border = BorderStroke(1.dp, BorderDark),
                                shape = RoundedCornerShape(14.dp)
                            ) {
                                Column(modifier = Modifier.padding(16.dp)) {
                                    Text(text = "Hata Oluştu", color = WarnTx, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Text(text = state.message, color = MutedText, fontSize = 13.sp)
                                }
                            }
                        }
                        is ScanUiState.Success -> {
                            RosaryResultCard(item = state.item)
                        }
                        is ScanUiState.Idle -> {
                            // idle
                        }
                    }
                }
            } else {
                // Guide Tab
                item {
                    GuideScreenView()
                }
            }
        }
    }
}

@Composable
fun RosaryResultCard(item: RosaryItem) {
    Card(
        colors = CardDefaults.cardColors(containerColor = CardDark),
        border = BorderStroke(1.dp, BorderDark),
        shape = RoundedCornerShape(14.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = item.cat.uppercase(),
                        color = GoldColor,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = item.name,
                        color = TextLight,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
                Surface(
                    color = if (item.ok) OkBg else WarnBg,
                    shape = RoundedCornerShape(999.dp)
                ) {
                    Text(
                        text = "Güven: ${item.conf}",
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                        color = if (item.ok) OkTx else WarnTx,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Text(
                text = item.summary,
                color = MutedText,
                fontSize = 14.sp,
                lineHeight = 20.sp
            )

            // Sub-box: Alts
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(CardSubDark, RoundedCornerShape(10.dp))
                    .border(1.dp, BorderDark, RoundedCornerShape(10.dp))
                    .padding(12.dp)
            ) {
                Text(
                    text = "Yakın İhtimaller: ${item.alts}",
                    color = MutedText,
                    fontSize = 13.sp
                )
            }

            // Sub-box: Tip
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(CardSubDark, RoundedCornerShape(10.dp))
                    .border(BorderStroke(1.dp, GoldColor.copy(alpha = 0.4f)), RoundedCornerShape(10.dp))
                    .padding(12.dp)
            ) {
                Text(
                    text = "İkinci Fotoğraf İpucu: ${item.tip}",
                    color = TextLight,
                    fontSize = 13.sp
                )
            }

            // Sub-box: Care
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(CardSubDark, RoundedCornerShape(10.dp))
                    .border(1.dp, BorderDark, RoundedCornerShape(10.dp))
                    .padding(12.dp)
            ) {
                Column {
                    Text(
                        text = "Bakım ve Kullanım",
                        color = GoldColor,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    item.care.forEach { step ->
                        Text(
                            text = "• $step",
                            color = MutedText,
                            fontSize = 13.sp,
                            modifier = Modifier.padding(bottom = 4.dp),
                            lineHeight = 18.sp
                        )
                    }
                }
            }

            // Sub-box: Warn
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(CardSubDark, RoundedCornerShape(10.dp))
                    .border(BorderStroke(1.dp, WarnTx.copy(alpha = 0.35f)), RoundedCornerShape(10.dp))
                    .padding(12.dp)
            ) {
                Column {
                    Text(
                        text = "Dikkat Edilmesi Gerekenler",
                        color = WarnTx,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    item.warn.forEach { warning ->
                        Text(
                            text = "• $warning",
                            color = MutedText,
                            fontSize = 13.sp,
                            modifier = Modifier.padding(bottom = 4.dp),
                            lineHeight = 18.sp
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun GuideScreenView() {
    var activeCat by remember { mutableStateOf("Tümü") }
    val categories = listOf("Tümü", "Ağaç / Organik", "Organik", "Doğal Taş", "Kehribar / Reçine")

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Card(
            colors = CardDefaults.cardColors(containerColor = CardDark),
            border = BorderStroke(1.dp, BorderDark),
            shape = RoundedCornerShape(14.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "Malzeme Bakım Rehberi",
                    color = TextLight,
                    fontSize = 19.sp,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(10.dp))
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(categories) { cat ->
                        val isSelected = (cat == activeCat)
                        Surface(
                            modifier = Modifier
                                .clip(RoundedCornerShape(999.dp))
                                .clickable { activeCat = cat },
                            color = if (isSelected) GoldColor else CardSubDark,
                            border = BorderStroke(1.dp, if (isSelected) GoldColor else BorderDark)
                        ) {
                            Text(
                                text = cat,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                color = if (isSelected) Color(0xFF14110d) else TextLight,
                                fontSize = 12.sp,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                            )
                        }
                    }
                }
            }
        }

        val filteredItems = if (activeCat == "Tümü") RosaryRepository.items else RosaryRepository.items.filter { it.cat == activeCat }
        filteredItems.forEach { item ->
            RosaryResultCard(item = item)
        }
    }
}

private fun loadBitmapAndAnalyze(context: Context, uri: Uri, viewModel: AiViewModel) {
    try {
        val bitmap = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            ImageDecoder.decodeBitmap(ImageDecoder.createSource(context.contentResolver, uri))
        } else {
            @Suppress("DEPRECATION")
            MediaStore.Images.Media.getBitmap(context.contentResolver, uri)
        }
        viewModel.analyzeRosaryPhoto(bitmap)
    } catch (e: Exception) {
        Log.e("MainScreen", "Failed to load bitmap", e)
    }
}
