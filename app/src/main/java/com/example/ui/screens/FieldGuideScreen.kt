package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Checklist
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.TipsAndUpdates
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.AppLanguage
import com.example.model.DetectedField
import com.example.ui.components.FormSaathiTopBar
import com.example.ui.components.PrimaryActionButton
import com.example.ui.components.StatusPill
import com.example.ui.components.VoiceAssistantControlCard
import com.example.ui.components.WorkflowStepperBar
import com.example.ui.strings.LocalizedStringsProvider
import com.example.ui.theme.AmberContainer
import com.example.ui.theme.AmberWarning
import com.example.ui.theme.NavyContainer
import com.example.ui.theme.NavyPrimary
import com.example.ui.theme.OnAmberContainer
import com.example.ui.theme.OnTealContainer
import com.example.ui.theme.TealAccent
import com.example.ui.theme.TealContainer
import com.example.voice.VoiceUiState

@Composable
fun FieldGuideScreen(
    language: AppLanguage,
    detectedFields: List<DetectedField>,
    selectedIndex: Int,
    voiceState: VoiceUiState,
    onLanguageSelected: (AppLanguage) -> Unit,
    onBack: () -> Unit,
    onSelectFieldIndex: (Int) -> Unit,
    onFieldValueChange: (String, String) -> Unit,
    onSpeakField: (DetectedField) -> Unit,
    onStopVoice: () -> Unit,
    onRateSelected: (Float) -> Unit,
    onContinueToChecklist: () -> Unit
) {
    val strings = LocalizedStringsProvider.get(language)
    val safeIndex = selectedIndex.coerceIn(0, (detectedFields.size - 1).coerceAtLeast(0))
    val currentField = detectedFields.getOrNull(safeIndex)

    Scaffold(
        contentWindowInsets = WindowInsets.safeDrawing,
        topBar = {
            FormSaathiTopBar(
                title = strings.fieldGuideTitle,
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
            if (currentField == null) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = strings.emptyOcrTitle,
                        style = MaterialTheme.typography.titleLarge
                    )
                }
            } else {
                val isPlayingCurrent = voiceState.isSpeaking &&
                    voiceState.activeUtteranceTag == "field_${currentField.definition.id}"

                Column(
                    modifier = Modifier
                        .widthIn(max = 640.dp)
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 20.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    WorkflowStepperBar(
                        currentStep = 2,
                        labels = listOf(
                            strings.step1Short,
                            "OCR",
                            strings.step2Short,
                            "Docs",
                            strings.step4Short
                        )
                    )

                    // Horizontal Field Step Selector Chips
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        detectedFields.forEachIndexed { idx, f ->
                            val isSelected = idx == safeIndex
                            FilterChip(
                                selected = isSelected,
                                onClick = { onSelectFieldIndex(idx) },
                                label = {
                                    Text(
                                        text = "${idx + 1}. ${f.definition.label.get(language)}",
                                        maxLines = 1
                                    )
                                },
                                leadingIcon = if (f.isFilled) {
                                    {
                                        Icon(
                                            imageVector = Icons.Rounded.Check,
                                            contentDescription = null,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                } else null,
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = NavyPrimary,
                                    selectedLabelColor = Color.White,
                                    selectedLeadingIconColor = Color.White
                                ),
                                modifier = Modifier.testTag("guide_chip_$idx")
                            )
                        }
                    }

                    // Field Header Card
                    Surface(
                        shape = MaterialTheme.shapes.large,
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.5.dp, NavyPrimary.copy(alpha = 0.25f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(20.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = String.format(
                                        strings.fieldCountFormat,
                                        safeIndex + 1,
                                        detectedFields.size
                                    ),
                                    style = MaterialTheme.typography.labelLarge,
                                    color = TealAccent
                                )
                                StatusPill(
                                    text = if (currentField.definition.required) strings.mandatoryBadge else strings.recommendedBadge,
                                    containerColor = if (currentField.definition.required) NavyContainer else MaterialTheme.colorScheme.surfaceVariant,
                                    contentColor = if (currentField.definition.required) NavyPrimary else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }

                            Text(
                                text = currentField.definition.label.get(language),
                                style = MaterialTheme.typography.headlineSmall,
                                color = MaterialTheme.colorScheme.onSurface
                            )

                            if (language != AppLanguage.ENGLISH) {
                                Text(
                                    text = String.format(
                                        strings.originalFormLabelFormat,
                                        currentField.definition.label.en
                                    ),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }

                    // Voice Playback Controls Card
                    VoiceAssistantControlCard(
                        strings = strings,
                        voiceState = voiceState,
                        isThisPlaying = isPlayingCurrent,
                        primaryButtonLabel = strings.listenField,
                        onPlayOrStop = {
                            if (isPlayingCurrent) onStopVoice() else onSpeakField(currentField)
                        },
                        onRateSelected = onRateSelected
                    )

                    // Plain-Language Explanation Card
                    Surface(
                        shape = MaterialTheme.shapes.medium,
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(18.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Lightbulb,
                                    contentDescription = null,
                                    tint = NavyPrimary
                                )
                                Text(
                                    text = strings.whatItMeans,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = NavyPrimary
                                )
                            }
                            Text(
                                text = currentField.definition.explanation.get(language),
                                style = MaterialTheme.typography.bodyLarge,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }

                    // Example Card
                    Surface(
                        shape = MaterialTheme.shapes.medium,
                        color = TealContainer.copy(alpha = 0.5f),
                        border = BorderStroke(1.dp, TealAccent.copy(alpha = 0.45f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(18.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.TipsAndUpdates,
                                    contentDescription = null,
                                    tint = TealAccent
                                )
                                Text(
                                    text = strings.exampleToWrite,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = OnTealContainer
                                )
                            }
                            Text(
                                text = currentField.definition.example.get(language),
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }

                    // Tip to Avoid Rejection Card
                    Surface(
                        shape = MaterialTheme.shapes.medium,
                        color = AmberContainer.copy(alpha = 0.55f),
                        border = BorderStroke(1.dp, AmberWarning.copy(alpha = 0.45f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(16.dp),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalAlignment = Alignment.Top
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.WarningAmber,
                                contentDescription = null,
                                tint = AmberWarning,
                                modifier = Modifier.size(20.dp)
                            )
                            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text(
                                    text = strings.commonMistakeTip,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = OnAmberContainer
                                )
                                Text(
                                    text = currentField.definition.tip.get(language),
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = OnAmberContainer
                                )
                            }
                        }
                    }

                    // Editable Value Input
                    Surface(
                        shape = MaterialTheme.shapes.medium,
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = strings.yourAnswerLabel,
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            OutlinedTextField(
                                value = currentField.userValue,
                                onValueChange = { onFieldValueChange(currentField.definition.id, it) },
                                placeholder = {
                                    Text(currentField.definition.example.get(language))
                                },
                                singleLine = currentField.definition.inputType != "multiline",
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("guide_field_input_${currentField.definition.id}")
                            )
                        }
                    }

                    // Previous / Next Field Navigation
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        OutlinedButton(
                            onClick = { onSelectFieldIndex(safeIndex - 1) },
                            enabled = safeIndex > 0,
                            modifier = Modifier
                                .weight(1f)
                                .height(50.dp)
                                .testTag("guide_prev_field_button")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(strings.previousField)
                        }

                        if (safeIndex < detectedFields.lastIndex) {
                            OutlinedButton(
                                onClick = { onSelectFieldIndex(safeIndex + 1) },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(50.dp)
                                    .testTag("guide_next_field_button")
                            ) {
                                Text(strings.nextField)
                                Spacer(modifier = Modifier.width(6.dp))
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }

                    PrimaryActionButton(
                        text = strings.goToChecklist,
                        icon = Icons.Rounded.Checklist,
                        onClick = onContinueToChecklist,
                        containerColor = TealAccent,
                        testTag = "guide_go_to_checklist_button"
                    )

                    Spacer(modifier = Modifier.height(16.dp))
                }
            }
        }
    }
}
