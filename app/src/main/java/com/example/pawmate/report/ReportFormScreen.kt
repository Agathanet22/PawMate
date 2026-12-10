@file:OptIn(ExperimentalMaterial3Api::class)

package com.example.pawmate.report

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.outlined.CameraAlt
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil3.compose.AsyncImage
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

private val animalTypes = listOf("Kucing", "Anjing", "Lainnya")

@Composable
fun ReportFormScreen(
    viewModel: ReportViewModel,
    onBack: () -> Unit,
    onSuccess: () -> Unit
) {
    val state by viewModel.form.collectAsState()
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    val photoPicker = rememberLauncherForActivityResult(
        ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            scope.launch {
                val bytes = withContext(Dispatchers.IO) {
                    context.contentResolver.openInputStream(uri)?.use { it.readBytes() }
                }
                if (bytes != null) {
                    viewModel.onFormEvent(ReportFormEvent.PhotoSelected(uri.toString(), bytes))
                }
            }
        }
    }

    LaunchedEffect(state.isSuccess) {
        if (state.isSuccess) {
            viewModel.onFormEvent(ReportFormEvent.Reset)
            onSuccess()
        }
    }

    Scaffold(
        containerColor = ReportColors.Background,
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Text("Laporkan Hewan", fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
                },
                navigationIcon = {
                    Box(Modifier.padding(start = 16.dp)) { BackCircleButton(onBack) }
                },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                    containerColor = ReportColors.Background
                )
            )
        },
        bottomBar = {
            Surface(color = ReportColors.Background, shadowElevation = 4.dp) {
                Button(
                    onClick = { viewModel.onFormEvent(ReportFormEvent.Submit) },
                    enabled = !state.isSubmitting,
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = ReportColors.Teal),
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .padding(16.dp)
                        .height(48.dp)
                ) {
                    if (state.isSubmitting) {
                        CircularProgressIndicator(
                            Modifier.size(20.dp),
                            strokeWidth = 2.dp,
                            color = Color.White
                        )
                    } else {
                        Text("Kirim Laporan", fontWeight = FontWeight.SemiBold)
                    }
                }
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .padding(horizontal = 16.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text("Bantu Hewan Terlantar", fontSize = 20.sp, fontWeight = FontWeight.Bold)
            Text(
                "Laporkan keberadaan hewan yang membutuhkan perhatian agar relawan dapat meninjau informasi ini.",
                fontSize = 12.sp,
                color = ReportColors.TextGray
            )

            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                border = BorderStroke(1.dp, ReportColors.Border)
            ) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {

                    FieldLabel("Jenis Hewan *")
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        animalTypes.forEach { type ->
                            TypeChip(
                                text = type,
                                selected = state.animalType == type,
                                onClick = { viewModel.onFormEvent(ReportFormEvent.AnimalTypeChanged(type)) }
                            )
                        }
                    }

                    Spacer(Modifier.height(4.dp))
                    FieldLabel("Deskripsi Kondisi Hewan *")
                    OutlinedTextField(
                        value = state.description,
                        onValueChange = { viewModel.onFormEvent(ReportFormEvent.DescriptionChanged(it)) },
                        placeholder = {
                            Text(
                                "Jelaskan ciri fisik, kondisi saat ditemukan, atau perilaku hewan...",
                                fontSize = 13.sp,
                                color = ReportColors.TextGray
                            )
                        },
                        minLines = 3,
                        shape = RoundedCornerShape(12.dp),
                        colors = fieldColors(),
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(Modifier.height(4.dp))
                    FieldLabel("Lokasi Penemuan *")
                    OutlinedTextField(
                        value = state.location,
                        onValueChange = { viewModel.onFormEvent(ReportFormEvent.LocationChanged(it)) },
                        placeholder = {
                            Text(
                                "Contoh: Jl. Dago No. 42, Bandung",
                                fontSize = 13.sp,
                                color = ReportColors.TextGray
                            )
                        },
                        leadingIcon = {
                            Icon(Icons.Filled.LocationOn, null, tint = ReportColors.TextGray)
                        },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        colors = fieldColors(),
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(Modifier.height(4.dp))
                    FieldLabel("Foto Hewan (Opsional)")
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(120.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(ReportColors.PhotoBox)
                            .clickable {
                                photoPicker.launch(
                                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                )
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        if (state.photoUri != null) {
                            AsyncImage(
                                model = state.photoUri,
                                contentDescription = "Foto hewan",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                        } else {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Icon(
                                    Icons.Outlined.CameraAlt,
                                    contentDescription = null,
                                    tint = ReportColors.Teal,
                                    modifier = Modifier.size(28.dp)
                                )
                                Spacer(Modifier.height(4.dp))
                                Text(
                                    "Unggah Foto Kondisi Hewan",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    "JPG atau PNG, maksimal 5 MB",
                                    fontSize = 10.sp,
                                    color = ReportColors.TextGray
                                )
                            }
                        }
                    }
                    if (state.photoUri != null) {
                        TextButton(
                            onClick = { viewModel.onFormEvent(ReportFormEvent.PhotoRemoved) }
                        ) { Text("Hapus foto", color = ReportColors.Danger, fontSize = 12.sp) }
                    }
                }
            }

            state.error?.let {
                Text(it, color = ReportColors.Danger, fontSize = 12.sp)
            }
            Spacer(Modifier.height(8.dp))
        }
    }
}

@Composable
private fun FieldLabel(text: String) {
    Text(text, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
}

@Composable
private fun TypeChip(text: String, selected: Boolean, onClick: () -> Unit) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(50),
        color = if (selected) ReportColors.Orange else Color.White,
        contentColor = if (selected) Color.White else ReportColors.TextDark,
        border = if (selected) null else BorderStroke(1.dp, ReportColors.Border)
    ) {
        Text(
            text,
            modifier = Modifier.padding(horizontal = 18.dp, vertical = 8.dp),
            fontSize = 12.sp,
            fontWeight = FontWeight.Medium
        )
    }
}

@Composable
private fun fieldColors() = OutlinedTextFieldDefaults.colors(
    focusedBorderColor = ReportColors.Teal,
    unfocusedBorderColor = ReportColors.Border,
    focusedContainerColor = Color.White,
    unfocusedContainerColor = Color.White
)