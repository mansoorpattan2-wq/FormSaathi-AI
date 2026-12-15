package com.example.ui.screens

import android.graphics.Bitmap
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DocumentScanner
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.HelpOutline
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.KeyboardArrowUp
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.AppLanguage
import com.example.model.DetectedField
import com.example.model.OcrOutcome
import com.example.model.UnknownField
import com.example.ui.components.FormSaathiTopBar
import com.example.ui.components.PrimaryActionButton
import com.example.ui.components.SecondaryActionButton
import com.example.ui.components.StatusPill
import com.example.ui.components.WorkflowStepperBar
import com.example.ui.strings.LocalizedStringsProvider
import com.example.ui.theme.AmberContainer
import com.example.ui.theme.AmberWarning
import com.example.ui.theme.CrimsonContainer
import com.example.ui.theme.CrimsonError
import com.example.ui.theme.EmeraldContainer
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.NavyPrimary
import com.example.ui.theme.OnAmberContainer
import com.example.ui.theme.OnCrimsonContainer
import com.example.ui.theme.TealAccent
import com.example.ui.theme.TealContainer

@Composable
fun OcrReviewScreen(
    language: AppLanguage,
    scannedBitmap: Bitmap?,
    ocrOutcome: OcrOutcome,
    detectedFields: List<DetectedField>,
    unknownFields: List<UnknownField>,
    onLanguageSelected: (AppLanguage) -> Unit,
    onBack: () -> Unit,
    onFieldValueChange: (String, String) -> Unit,
    onDismissUnknown: (String) -> Unit,
    onOpenFieldGuide: (Int) -> Unit,
    onScanAnother: () -> Unit,
    onOpenIncomeGuideAnyway: () -> Unit
) {
    val strings = LocalizedStringsProvider.get(language)
    var showRawOcr by remember { mutableStateOf(false) }

    Scaffold(
        contentWindowInsets = WindowInsets.safeDrawing,
        topBar = {
            FormSaathiTopBar(
                title = strings.ocrReviewTitle,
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
                    currentStep = 1,
                    labels = listOf(
                        strings.step1Short,
                        "OCR",
                        strings.step2Short,
                        "Docs",
                        strings.step4Short
                    )
                )

                // Scanned Image Preview Card (if from scan)
                if (scannedBitmap != null) {
                    val imageBitmap = remember(scannedBitmap) { scannedBitmap.asImageBitmap() }
                    Surface(
                        shape = MaterialTheme.shapes.medium,
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Image(
                            bitmap = imageBitmap,
                            contentDescription = stringResource(R.string.cd_scanned_preview),
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(160.dp)
                                .clip(MaterialTheme.shapes.medium)
                        )
                    }
                }

                when (ocrOutcome) {
                    is OcrOutcome.UnsupportedForm -> {
                        Surface(
                            shape = MaterialTheme.shapes.large,
                            color = AmberContainer.copy(alpha = 0.7f),
                            border = BorderStroke(1.5.dp, AmberWarning),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("unsupported_form_card")
                        ) {
                            Column(
                                modifier = Modifier.padding(20.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.WarningAmber,
                                        contentDescription = null,
                                        tint = AmberWarning,
                                        modifier = Modifier.size(28.dp)
                                    )
                                    Text(
                                        text = strings.unsupportedFormTitle,
                                        style = MaterialTheme.typography.titleLarge,
                                        color = OnAmberContainer
                                    )
                                }
                                Text(
                                    text = "${strings.detectedHeaderLabel} \"${ocrOutcome.detectedHeadline}\"",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = OnAmberContainer
                                )
                                Text(
                                    text = strings.unsupportedFormHint,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = OnAmberContainer
                                )
                            }
                        }

                        RawOcrExpandableCard(
                            rawText = ocrOutcome.rawText,
                            expanded = true,
                            onToggle = { showRawOcr = !showRawOcr },
                            viewLabel = strings.viewRawOcr,
                            hideLabel = strings.hideRawOcr
                        )

                        PrimaryActionButton(
                            text = strings.scanAnother,
                            icon = Icons.Rounded.DocumentScanner,
                            onClick = onScanAnother,
                            containerColor = TealAccent,
                            testTag = "unsupported_scan_another_button"
                        )

                        SecondaryActionButton(
                            text = strings.openIncomeGuideAnyway,
                            icon = Icons.AutoMirrored.Rounded.ArrowForward,
                            onClick = onOpenIncomeGuideAnyway,
                            testTag = "unsupported_open_income_guide_button"
                        )
                    }

                    is OcrOutcome.Error -> {
                        Surface(
                            shape = MaterialTheme.shapes.large,
                            color = CrimsonContainer,
                            border = BorderStroke(1.5.dp, CrimsonError),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("ocr_error_card")
                        ) {
                            Column(
                                modifier = Modifier.padding(20.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.ErrorOutline,
                                        contentDescription = null,
                                        tint = CrimsonError,
                                        modifier = Modifier.size(28.dp)
                                    )
                                    Text(
                                        text = if (ocrOutcome.isEmptyText) strings.emptyOcrTitle else strings.ocrErrorTitle,
                                        style = MaterialTheme.typography.titleLarge,
                                        color = OnCrimsonContainer
                                    )
                                }
                                Text(
                                    text = if (ocrOutcome.isEmptyText) strings.emptyOcrHint else ocrOutcome.message,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = OnCrimsonContainer
                                )
                            }
                        }

                        PrimaryActionButton(
                            text = strings.scanAnother,
                            icon = Icons.Rounded.DocumentScanner,
                            onClick = onScanAnother,
                            containerColor = NavyPrimary,
                            testTag = "error_scan_another_button"
                        )
                    }

                    is OcrOutcome.SupportedMatch -> {
                        // Detected Form Banner
                        Surface(
                            shape = MaterialTheme.shapes.medium,
                            color = EmeraldContainer.copy(alpha = 0.65f),
                            border = BorderStroke(1.dp, EmeraldSuccess.copy(alpha = 0.5f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(16.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.CheckCircle,
                                    contentDescription = null,
                                    tint = EmeraldSuccess,
                                    modifier = Modifier.size(26.dp)
                                )
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = strings.detectedFormBadge,
                                        style = MaterialTheme.typography.labelMedium,
                                        color = EmeraldSuccess
                                    )
                                    Text(
                                        text = ocrOutcome.formTemplate.title.get(language),
                                        style = MaterialTheme.typography.titleMedium,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    ocrOutcome.averageConfidence?.let { conf ->
                                        val pct = (conf * 100).toInt()
                                        Text(
                                            text = "OCR Confidence: $pct%",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = EmeraldSuccess
                                        )
                                    }
                                }
                            }
                        }

                        if (ocrOutcome.rawText.isNotBlank()) {
                            RawOcrExpandableCard(
                                rawText = ocrOutcome.rawText,
                                expanded = showRawOcr,
                                onToggle = { showRawOcr = !showRawOcr },
                                viewLabel = strings.viewRawOcr,
                                hideLabel = strings.hideRawOcr
                            )
                        }

                        // Known Editable Fields
                        Text(
                            text = strings.knownFieldsHeader,
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onBackground
                        )

                        detectedFields.forEachIndexed { index, field ->
                            Surface(
                                shape = MaterialTheme.shapes.medium,
                                color = MaterialTheme.colorScheme.surface,
                                border = BorderStroke(
                                    1.dp,
                                    if (!field.isFilled && field.definition.required) {
                                        AmberWarning.copy(alpha = 0.55f)
                                    } else {
                                        MaterialTheme.colorScheme.outlineVariant
                                    }
                                ),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier.padding(16.dp),
                                    verticalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = field.definition.label.get(language),
                                            style = MaterialTheme.typography.titleSmall,
                                            color = MaterialTheme.colorScheme.onSurface,
                                            modifier = Modifier.weight(1f)
                                        )
                                        StatusPill(
                                            text = if (field.definition.required) strings.mandatoryBadge else strings.recommendedBadge,
                                            containerColor = if (field.isFilled) TealContainer else AmberContainer,
                                            contentColor = if (field.isFilled) TealAccent else AmberWarning
                                        )
                                    }

                                    OutlinedTextField(
                                        value = field.userValue,
                                        onValueChange = { onFieldValueChange(field.definition.id, it) },
                                        placeholder = {
                                            Text(
                                                text = field.definition.example.get(language),
                                                style = MaterialTheme.typography.bodyMedium
                                            )
                                        },
                                        singleLine = field.definition.inputType != "multiline",
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .testTag("ocr_field_input_${field.definition.id}")
                                    )

                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        if (field.wasDetectedInScan && field.ocrConfidence != null) {
                                            val conf = field.ocrConfidence
                                            val (confText, confBg, confFg) = when {
                                                conf >= 0.85f -> Triple(strings.ocrConfidenceHigh, EmeraldContainer, EmeraldSuccess)
                                                conf >= 0.65f -> Triple(strings.ocrConfidenceMedium, AmberContainer, AmberWarning)
                                                else -> Triple(strings.ocrConfidenceLow, CrimsonContainer, CrimsonError)
                                            }
                                            StatusPill(
                                                text = "$confText (${(conf * 100).toInt()}%)",
                                                containerColor = confBg,
                                                contentColor = confFg
                                            )
                                        } else {
                                            Spacer(modifier = Modifier.width(1.dp))
                                        }

                                        TextButton(
                                            onClick = { onOpenFieldGuide(index) },
                                            modifier = Modifier.testTag("ocr_explain_field_${field.definition.id}")
                                        ) {
                                            Icon(
                                                imageVector = Icons.Rounded.HelpOutline,
                                                contentDescription = null,
                                                modifier = Modifier.size(18.dp)
                                            )
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text(text = strings.whatItMeans)
                                        }
                                    }
                                }
                            }
                        }

                        // Unknown / Unrecognized Fields Handling
                        val activeUnknowns = unknownFields.filter { !it.dismissed }
                        if (activeUnknowns.isNotEmpty()) {
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = strings.unknownFieldsHeader,
                                style = MaterialTheme.typography.titleMedium,
                                color = AmberWarning
                            )
                            activeUnknowns.forEach { unknown ->
                                Surface(
                                    shape = MaterialTheme.shapes.medium,
                                    color = AmberContainer.copy(alpha = 0.45f),
                                    border = BorderStroke(1.dp, AmberWarning.copy(alpha = 0.6f)),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("unknown_field_card_${unknown.id}")
                                ) {
                                    Column(
                                        modifier = Modifier.padding(16.dp),
                                        verticalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            StatusPill(
                                                text = strings.unknownFieldBadge,
                                                containerColor = AmberContainer,
                                                contentColor = OnAmberContainer,
                                                icon = Icons.Rounded.WarningAmber
                                            )
                                            TextButton(
                                                onClick = { onDismissUnknown(unknown.id) },
                                                modifier = Modifier.testTag("dismiss_unknown_${unknown.id}")
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Rounded.Close,
                                                    contentDescription = null,
                                                    modifier = Modifier.size(16.dp)
                                                )
                                                Spacer(modifier = Modifier.width(4.dp))
                                                Text(strings.dismissField)
                                            }
                                        }
                                        Text(
                                            text = unknown.rawLine,
                                            style = MaterialTheme.typography.titleSmall,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        Text(
                                            text = strings.unknownFieldHelper,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = OnAmberContainer
                                        )
                                    }
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(4.dp))

                        PrimaryActionButton(
                            text = strings.continueToGuide,
                            icon = Icons.AutoMirrored.Rounded.ArrowForward,
                            onClick = { onOpenFieldGuide(0) },
                            containerColor = NavyPrimary,
                            testTag = "ocr_continue_to_guide_button"
                        )

                        SecondaryActionButton(
                            text = strings.scanAgainCta,
                            icon = Icons.Rounded.DocumentScanner,
                            onClick = onScanAnother,
                            testTag = "ocr_scan_again_button"
                        )
                    }

                    else -> Unit
                }

                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }
}

@Composable
private fun RawOcrExpandableCard(
    rawText: String,
    expanded: Boolean,
    onToggle: () -> Unit,
    viewLabel: String,
    hideLabel: String
) {
    Surface(
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            TextButton(
                onClick = onToggle,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("toggle_raw_ocr_button")
            ) {
                Text(
                    text = if (expanded) hideLabel else viewLabel,
                    modifier = Modifier.weight(1f)
                )
                Icon(
                    imageVector = if (expanded) Icons.Rounded.KeyboardArrowUp else Icons.Rounded.KeyboardArrowDown,
                    contentDescription = null
                )
            }
            AnimatedVisibility(visible = expanded) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = MaterialTheme.colorScheme.surface,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 6.dp)
                ) {
                    Text(
                        text = rawText,
                        style = MaterialTheme.typography.bodySmall.copy(fontFamily = FontFamily.Monospace),
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.padding(12.dp)
                    )
                }
            }
        }
    }
}
