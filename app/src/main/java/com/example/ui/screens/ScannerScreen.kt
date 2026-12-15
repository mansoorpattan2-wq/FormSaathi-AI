package com.example.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.DocumentScanner
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material.icons.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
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
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import com.example.R
import com.example.model.AppLanguage
import com.example.model.OcrOutcome
import com.example.model.ScanSourceType
import com.example.ocr.BitmapLoader
import com.example.ui.components.FormSaathiTopBar
import com.example.ui.components.OfflineTrustBadge
import com.example.ui.components.PrimaryActionButton
import com.example.ui.components.SecondaryActionButton
import com.example.ui.components.WorkflowStepperBar
import com.example.ui.strings.LocalizedStringsProvider
import com.example.ui.theme.AmberContainer
import com.example.ui.theme.AmberWarning
import com.example.ui.theme.CrimsonContainer
import com.example.ui.theme.CrimsonError
import com.example.ui.theme.NavyContainer
import com.example.ui.theme.NavyPrimary
import com.example.ui.theme.OnAmberContainer
import com.example.ui.theme.OnCrimsonContainer
import com.example.ui.theme.TealAccent
import com.example.ui.theme.TealContainer

@Composable
fun ScannerScreen(
    language: AppLanguage,
    ocrOutcome: OcrOutcome,
    onLanguageSelected: (AppLanguage) -> Unit,
    onBack: () -> Unit,
    onImageUriReady: (Uri, ScanSourceType) -> Unit,
    onScanSampleIncome: () -> Unit,
    onScanSampleReceipt: () -> Unit,
    onOcrCompletedNavigate: () -> Unit
) {
    val context = LocalContext.current
    val strings = LocalizedStringsProvider.get(language)
    var cameraDeniedMessage by remember { mutableStateOf(false) }
    var pendingCameraUri by remember { mutableStateOf<Uri?>(null) }

    // Navigate automatically to OCR Review once OCR finishes with a non-Idle, non-Processing outcome
    var waitingForResult by remember { mutableStateOf(false) }
    LaunchedEffect(ocrOutcome, waitingForResult) {
        if (waitingForResult &&
            (ocrOutcome is OcrOutcome.SupportedMatch ||
                ocrOutcome is OcrOutcome.UnsupportedForm ||
                ocrOutcome is OcrOutcome.Error)
        ) {
            waitingForResult = false
            onOcrCompletedNavigate()
        }
    }

    val takePictureLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicture()
    ) { success ->
        val uri = pendingCameraUri
        if (success && uri != null) {
            waitingForResult = true
            onImageUriReady(uri, ScanSourceType.CAMERA)
        }
    }

    val launchCameraCapture = {
        val outputFile = BitmapLoader.createCameraOutputFile(context)
        val authority = "${context.packageName}.fileprovider"
        val uri = FileProvider.getUriForFile(context, authority, outputFile)
        pendingCameraUri = uri
        takePictureLauncher.launch(uri)
    }

    val cameraPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            cameraDeniedMessage = false
            launchCameraCapture()
        } else {
            cameraDeniedMessage = true
        }
    }

    // Zero-permission Android Photo Picker (Google Play Policy compliant)
    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            waitingForResult = true
            onImageUriReady(uri, ScanSourceType.GALLERY)
        }
    }

    val isProcessing = ocrOutcome is OcrOutcome.Processing

    Scaffold(
        contentWindowInsets = WindowInsets.safeDrawing,
        topBar = {
            FormSaathiTopBar(
                title = strings.scannerTitle,
                language = language,
                onLanguageSelected = onLanguageSelected,
                onBackClick = onBack,
                backContentDescription = stringResource(R.string.cd_back)
            )
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentAlignment = Alignment.TopCenter
        ) {
            Column(
                modifier = Modifier
                    .widthIn(max = 640.dp)
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                WorkflowStepperBar(
                    currentStep = 0,
                    labels = listOf(
                        strings.step1Short,
                        "OCR",
                        strings.step2Short,
                        "Docs",
                        strings.step4Short
                    )
                )

                // Viewfinder / Offline Engine Banner
                Surface(
                    shape = MaterialTheme.shapes.large,
                    color = NavyContainer.copy(alpha = 0.55f),
                    border = BorderStroke(1.5.dp, NavyPrimary.copy(alpha = 0.25f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        if (isProcessing) {
                            CircularProgressIndicator(
                                color = TealAccent,
                                modifier = Modifier.size(48.dp)
                            )
                            Text(
                                text = strings.scanningProgress,
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        } else {
                            Box(
                                modifier = Modifier
                                    .size(72.dp)
                                    .clip(CircleShape)
                                    .background(NavyPrimary),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.DocumentScanner,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(36.dp)
                                )
                            }
                            OfflineTrustBadge(label = strings.offlineBadge)
                            Text(
                                text = strings.scannerSubtitle,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = MaterialTheme.colorScheme.surface.copy(alpha = 0.85f),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("scanner_latin_only_notice")
                            ) {
                                Text(
                                    text = strings.latinOnlyOcrNotice,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.padding(10.dp)
                                )
                            }
                        }
                    }
                }

                // Camera permission denied notice
                AnimatedVisibility(visible = cameraDeniedMessage) {
                    Surface(
                        shape = MaterialTheme.shapes.medium,
                        color = CrimsonContainer,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.WarningAmber,
                                contentDescription = null,
                                tint = CrimsonError
                            )
                            Text(
                                text = strings.cameraPermissionDenied,
                                style = MaterialTheme.typography.bodyMedium,
                                color = OnCrimsonContainer
                            )
                        }
                    }
                }

                // Camera & Photo Picker Primary Controls
                PrimaryActionButton(
                    text = strings.takePhoto,
                    icon = Icons.Rounded.CameraAlt,
                    enabled = !isProcessing,
                    onClick = {
                        val hasPerm = ContextCompat.checkSelfPermission(
                            context,
                            Manifest.permission.CAMERA
                        ) == PackageManager.PERMISSION_GRANTED
                        if (hasPerm) {
                            cameraDeniedMessage = false
                            launchCameraCapture()
                        } else {
                            cameraPermissionLauncher.launch(Manifest.permission.CAMERA)
                        }
                    },
                    containerColor = TealAccent,
                    testTag = "scanner_take_photo_button"
                )

                SecondaryActionButton(
                    text = strings.uploadImage,
                    icon = Icons.Rounded.PhotoLibrary,
                    onClick = {
                        if (!isProcessing) {
                            photoPickerLauncher.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                            )
                        }
                    },
                    testTag = "scanner_upload_photo_button"
                )

                Spacer(modifier = Modifier.height(4.dp))

                // Real-OCR Demo Forms Section
                Text(
                    text = strings.tryDemoFormsTitle,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onBackground
                )

                // Demo 1: Income Certificate Sample
                Surface(
                    shape = MaterialTheme.shapes.medium,
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.5.dp, TealAccent.copy(alpha = 0.55f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(MaterialTheme.shapes.medium)
                        .clickable(enabled = !isProcessing) {
                            waitingForResult = true
                            onScanSampleIncome()
                        }
                        .testTag("scanner_sample_income_card")
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(TealContainer),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Description,
                                contentDescription = null,
                                tint = TealAccent
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = strings.sampleIncomeTitle,
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = strings.sampleIncomeSubtitle,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                            contentDescription = null,
                            tint = TealAccent
                        )
                    }
                }

                // Demo 2: Unsupported Store Receipt Sample
                Surface(
                    shape = MaterialTheme.shapes.medium,
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(MaterialTheme.shapes.medium)
                        .clickable(enabled = !isProcessing) {
                            waitingForResult = true
                            onScanSampleReceipt()
                        }
                        .testTag("scanner_sample_receipt_card")
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(AmberContainer),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.ReceiptLong,
                                contentDescription = null,
                                tint = AmberWarning
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = strings.sampleReceiptTitle,
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = strings.sampleReceiptSubtitle,
                                style = MaterialTheme.typography.bodySmall,
                                color = OnAmberContainer.copy(alpha = 0.85f)
                            )
                        }
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }
}
