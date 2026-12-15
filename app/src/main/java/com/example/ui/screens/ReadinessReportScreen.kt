package com.example.ui.screens

import android.content.Intent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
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
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountBalance
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DocumentScanner
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.AppLanguage
import com.example.model.AuthorityProfile
import com.example.model.DetectedField
import com.example.model.ReadinessReport
import com.example.model.ReadinessStatus
import com.example.ui.components.FormSaathiTopBar
import com.example.ui.components.PrimaryActionButton
import com.example.ui.components.SecondaryActionButton
import com.example.ui.components.StatusPill
import com.example.ui.components.VoiceAssistantControlCard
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
import com.example.ui.theme.OnEmeraldContainer
import com.example.ui.theme.TealAccent
import com.example.voice.VoiceUiState

@Composable
fun ReadinessReportScreen(
    language: AppLanguage,
    authorityProfile: AuthorityProfile?,
    allDetectedFields: List<DetectedField>,
    report: ReadinessReport?,
    voiceState: VoiceUiState,
    shareableText: String,
    onLanguageSelected: (AppLanguage) -> Unit,
    onBack: () -> Unit,
    onJumpToField: (Int) -> Unit,
    onJumpToChecklist: () -> Unit,
    onSpeakReport: () -> Unit,
    onStopVoice: () -> Unit,
    onRateSelected: (Float) -> Unit,
    onBackToHome: () -> Unit,
    onStartNewScan: () -> Unit
) {
    val context = LocalContext.current
    val strings = LocalizedStringsProvider.get(language)

    Scaffold(
        contentWindowInsets = WindowInsets.safeDrawing,
        topBar = {
            FormSaathiTopBar(
                title = strings.readinessTitle,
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
            if (report == null) {
                Column(modifier = Modifier.padding(24.dp)) {
                    Text("No report available yet.")
                }
            } else {
                val (statusLabel, statusBg, statusFg, statusIcon) = when (report.status) {
                    ReadinessStatus.READY -> Quadruple(
                        strings.statusReady,
                        EmeraldContainer,
                        OnEmeraldContainer,
                        Icons.Rounded.CheckCircle
                    )
                    ReadinessStatus.ALMOST_READY -> Quadruple(
                        strings.statusAlmostReady,
                        AmberContainer,
                        OnAmberContainer,
                        Icons.Rounded.WarningAmber
                    )
                    ReadinessStatus.ACTION_REQUIRED -> Quadruple(
                        strings.statusActionRequired,
                        CrimsonContainer,
                        OnCrimsonContainer,
                        Icons.Rounded.ErrorOutline
                    )
                }

                val gaugeColor = when (report.status) {
                    ReadinessStatus.READY -> EmeraldSuccess
                    ReadinessStatus.ALMOST_READY -> AmberWarning
                    ReadinessStatus.ACTION_REQUIRED -> CrimsonError
                }

                val isPlayingReport = voiceState.isSpeaking &&
                    voiceState.activeUtteranceTag == "readiness_report"

                Column(
                    modifier = Modifier
                        .widthIn(max = 640.dp)
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 20.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    WorkflowStepperBar(
                        currentStep = 4,
                        labels = listOf(
                            strings.step1Short,
                            "OCR",
                            strings.step2Short,
                            "Docs",
                            strings.step4Short
                        )
                    )

                    // Readiness Score Hero Card
                    Surface(
                        shape = MaterialTheme.shapes.large,
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.5.dp, gaugeColor.copy(alpha = 0.5f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("readiness_score_card")
                    ) {
                        Column(
                            modifier = Modifier.padding(22.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            authorityProfile?.let { profile ->
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.AccountBalance,
                                        contentDescription = null,
                                        tint = NavyPrimary,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Text(
                                        text = profile.name.get(language),
                                        style = MaterialTheme.typography.labelLarge,
                                        color = NavyPrimary
                                    )
                                }
                            }

                            Box(
                                modifier = Modifier.size(132.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                val trackColor = MaterialTheme.colorScheme.surfaceVariant
                                Canvas(modifier = Modifier.fillMaxSize()) {
                                    val strokeWidth = 14.dp.toPx()
                                    drawArc(
                                        color = trackColor,
                                        startAngle = 0f,
                                        sweepAngle = 360f,
                                        useCenter = false,
                                        style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                                    )
                                    drawArc(
                                        color = gaugeColor,
                                        startAngle = -90f,
                                        sweepAngle = (report.readinessPercent / 100f) * 360f,
                                        useCenter = false,
                                        style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                                    )
                                }
                                Text(
                                    text = "${report.readinessPercent}%",
                                    style = MaterialTheme.typography.displaySmall,
                                    fontWeight = FontWeight.Bold,
                                    color = gaugeColor
                                )
                            }

                            StatusPill(
                                text = statusLabel,
                                containerColor = statusBg,
                                contentColor = statusFg,
                                icon = statusIcon
                            )

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                ReportMetricBox(
                                    label = strings.fieldsSummaryLabel,
                                    value = "${report.filledRequiredFields}/${report.totalRequiredFields}",
                                    modifier = Modifier.weight(1f)
                                )
                                ReportMetricBox(
                                    label = strings.docsSummaryLabel,
                                    value = "${report.availableMandatoryDocs}/${report.totalMandatoryDocs}",
                                    modifier = Modifier.weight(1f)
                                )
                                ReportMetricBox(
                                    label = strings.unknownSummaryLabel,
                                    value = "${report.activeUnknownFieldsCount}",
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }

                    // Quick-Fix Incomplete Mandatory Fields
                    if (report.incompleteRequiredFields.isNotEmpty()) {
                        Surface(
                            shape = MaterialTheme.shapes.medium,
                            color = AmberContainer.copy(alpha = 0.55f),
                            border = BorderStroke(1.dp, AmberWarning),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("report_quickfix_fields_card")
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(
                                    text = strings.quickFixFieldsTitle,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = OnAmberContainer
                                )
                                report.incompleteRequiredFields.forEach { missingField ->
                                    val idx = allDetectedFields.indexOfFirst {
                                        it.definition.id == missingField.definition.id
                                    }
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = "• ${missingField.definition.label.get(language)}",
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = OnAmberContainer,
                                            modifier = Modifier.weight(1f)
                                        )
                                        if (idx >= 0) {
                                            TextButton(
                                                onClick = { onJumpToField(idx) },
                                                modifier = Modifier.testTag("quickfix_field_${missingField.definition.id}")
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Rounded.Edit,
                                                    contentDescription = null,
                                                    modifier = Modifier.size(16.dp)
                                                )
                                                Text(" ${strings.fixNowCta}")
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // Quick-Fix Missing Mandatory Documents
                    if (report.missingMandatoryDocs.isNotEmpty() || report.uncheckedDocs.any { it.isMandatory }) {
                        Surface(
                            shape = MaterialTheme.shapes.medium,
                            color = CrimsonContainer.copy(alpha = 0.7f),
                            border = BorderStroke(1.dp, CrimsonError),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("report_quickfix_docs_card")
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
                                    Text(
                                        text = strings.quickFixDocsTitle,
                                        style = MaterialTheme.typography.titleSmall,
                                        color = OnCrimsonContainer,
                                        modifier = Modifier.weight(1f)
                                    )
                                    TextButton(
                                        onClick = onJumpToChecklist,
                                        modifier = Modifier.testTag("quickfix_docs_button")
                                    ) {
                                        Text(strings.fixNowCta, color = CrimsonError)
                                    }
                                }
                                report.missingMandatoryDocs.forEach { doc ->
                                    Text(
                                        text = "• ${doc.rule.title.get(language)}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = OnCrimsonContainer
                                    )
                                }
                            }
                        }
                    }

                    // Voice Playback Controls for Report
                    VoiceAssistantControlCard(
                        strings = strings,
                        voiceState = voiceState,
                        isThisPlaying = isPlayingReport,
                        primaryButtonLabel = strings.listenReportCta,
                        onPlayOrStop = {
                            if (isPlayingReport) onStopVoice() else onSpeakReport()
                        },
                        onRateSelected = onRateSelected
                    )

                    // Actionable Next Steps
                    Surface(
                        shape = MaterialTheme.shapes.medium,
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(18.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Text(
                                text = strings.nextStepsTitle,
                                style = MaterialTheme.typography.titleMedium,
                                color = NavyPrimary
                            )
                            report.actionSteps.forEachIndexed { idx, step ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                    verticalAlignment = Alignment.Top
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(26.dp)
                                            .clip(CircleShape)
                                            .background(TealAccent),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = "${idx + 1}",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = Color.White,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                    Text(
                                        text = step,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                            }
                        }
                    }

                    // Share & Save Actions
                    PrimaryActionButton(
                        text = strings.shareReportCta,
                        icon = Icons.Rounded.Share,
                        onClick = {
                            val sendIntent = Intent(Intent.ACTION_SEND).apply {
                                type = "text/plain"
                                putExtra(Intent.EXTRA_TEXT, shareableText)
                            }
                            context.startActivity(Intent.createChooser(sendIntent, strings.shareReportCta))
                        },
                        containerColor = TealAccent,
                        testTag = "report_share_button"
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        SecondaryActionButton(
                            text = strings.backToHomeCta,
                            icon = Icons.Rounded.Home,
                            onClick = onBackToHome,
                            modifier = Modifier.weight(1f),
                            testTag = "report_home_button"
                        )
                        SecondaryActionButton(
                            text = strings.startNewScanCta,
                            icon = Icons.Rounded.DocumentScanner,
                            onClick = onStartNewScan,
                            modifier = Modifier.weight(1f),
                            testTag = "report_new_scan_button"
                        )
                    }

                    Spacer(modifier = Modifier.height(16.dp))
                }
            }
        }
    }
}

@Composable
private fun ReportMetricBox(
    label: String,
    value: String,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = MaterialTheme.shapes.small,
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f)
    ) {
        Column(
            modifier = Modifier.padding(vertical = 10.dp, horizontal = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = value,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1
            )
        }
    }
}

private data class Quadruple<A, B, C, D>(
    val first: A,
    val second: B,
    val third: C,
    val fourth: D
)
