package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.AccountBalance
import androidx.compose.material.icons.rounded.Assessment
import androidx.compose.material.icons.rounded.Cancel
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.AppLanguage
import com.example.model.AuthorityProfile
import com.example.model.DocumentAvailability
import com.example.model.EvaluatedDocument
import com.example.ui.components.FormSaathiTopBar
import com.example.ui.components.PrimaryActionButton
import com.example.ui.components.StatusPill
import com.example.ui.components.WorkflowStepperBar
import com.example.ui.strings.LocalizedStringsProvider
import com.example.ui.theme.AmberContainer
import com.example.ui.theme.AmberWarning
import com.example.ui.theme.CrimsonContainer
import com.example.ui.theme.CrimsonError
import com.example.ui.theme.EmeraldContainer
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.NavyContainer
import com.example.ui.theme.NavyPrimary
import com.example.ui.theme.OnAmberContainer
import com.example.ui.theme.OnCrimsonContainer
import com.example.ui.theme.TealAccent
import com.example.voice.VoiceUiState

@Composable
fun ChecklistScreen(
    language: AppLanguage,
    authorityProfiles: List<AuthorityProfile>,
    selectedAuthorityId: String,
    evaluatedDocuments: List<EvaluatedDocument>,
    voiceState: VoiceUiState,
    onLanguageSelected: (AppLanguage) -> Unit,
    onAuthoritySelected: (String) -> Unit,
    onBack: () -> Unit,
    onSetAvailability: (String, DocumentAvailability) -> Unit,
    onSpeakDocument: (EvaluatedDocument) -> Unit,
    onStopVoice: () -> Unit,
    onGenerateReport: () -> Unit
) {
    val strings = LocalizedStringsProvider.get(language)
    val selectedProfile = authorityProfiles.firstOrNull { it.id == selectedAuthorityId }
    val missingMandatory = evaluatedDocuments.filter {
        it.isMandatory && it.availability == DocumentAvailability.UNAVAILABLE
    }
    val uncheckedCount = evaluatedDocuments.count {
        it.availability == DocumentAvailability.UNCHECKED
    }

    Scaffold(
        contentWindowInsets = WindowInsets.safeDrawing,
        topBar = {
            FormSaathiTopBar(
                title = strings.checklistTitle,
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
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                WorkflowStepperBar(
                    currentStep = 3,
                    labels = listOf(
                        strings.step1Short,
                        "OCR",
                        strings.step2Short,
                        "Docs",
                        strings.step4Short
                    )
                )

                Text(
                    text = strings.checklistSubtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                // Configurable Issuing Authority Profile Card
                if (authorityProfiles.isNotEmpty()) {
                    Surface(
                        shape = MaterialTheme.shapes.medium,
                        color = NavyContainer.copy(alpha = 0.45f),
                        border = BorderStroke(1.dp, NavyPrimary.copy(alpha = 0.25f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.AccountBalance,
                                    contentDescription = null,
                                    tint = NavyPrimary,
                                    modifier = Modifier.size(18.dp)
                                )
                                Text(
                                    text = strings.issuingAuthorityLabel,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = NavyPrimary
                                )
                            }

                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                authorityProfiles.forEach { profile ->
                                    val selected = profile.id == selectedAuthorityId
                                    FilterChip(
                                        selected = selected,
                                        onClick = { onAuthoritySelected(profile.id) },
                                        label = { Text(profile.name.get(language)) },
                                        leadingIcon = if (selected) {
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
                                        modifier = Modifier.testTag("authority_chip_${profile.id}")
                                    )
                                }
                            }

                            selectedProfile?.let { profile ->
                                Text(
                                    text = profile.note.get(language),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    text = "${profile.portalName} • ${String.format(strings.lastVerifiedFormat, profile.lastVerifiedDate)}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = NavyPrimary
                                )
                            }
                        }
                    }
                }

                // Missing Document Warnings Banner
                AnimatedVisibility(visible = missingMandatory.isNotEmpty()) {
                    Surface(
                        shape = MaterialTheme.shapes.medium,
                        color = CrimsonContainer,
                        border = BorderStroke(1.5.dp, CrimsonError),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("missing_documents_warning_banner")
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.WarningAmber,
                                    contentDescription = null,
                                    tint = CrimsonError
                                )
                                Text(
                                    text = "${strings.missingWarningBannerTitle} (${missingMandatory.size})",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = OnCrimsonContainer
                                )
                            }
                            missingMandatory.forEach { doc ->
                                Text(
                                    text = "• ${doc.rule.title.get(language)}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = OnCrimsonContainer
                                )
                            }
                        }
                    }
                }

                // Unchecked hint banner
                AnimatedVisibility(visible = missingMandatory.isEmpty() && uncheckedCount > 0) {
                    Surface(
                        shape = MaterialTheme.shapes.medium,
                        color = AmberContainer.copy(alpha = 0.65f),
                        border = BorderStroke(1.dp, AmberWarning.copy(alpha = 0.5f)),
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
                                tint = AmberWarning
                            )
                            Text(
                                text = strings.missingWarningBannerBody,
                                style = MaterialTheme.typography.bodySmall,
                                color = OnAmberContainer
                            )
                        }
                    }
                }

                evaluatedDocuments.forEach { doc ->
                    val isPlaying = voiceState.isSpeaking &&
                        voiceState.activeUtteranceTag == "doc_${doc.rule.id}"
                    val isAvailable = doc.availability == DocumentAvailability.AVAILABLE
                    val isMissing = doc.availability == DocumentAvailability.UNAVAILABLE
                    val isVerifiedRule = doc.rule.verificationStatus == "verified"

                    Surface(
                        shape = MaterialTheme.shapes.medium,
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(
                            width = if (isMissing && doc.isMandatory) 1.5.dp else 1.dp,
                            color = when {
                                isAvailable -> EmeraldSuccess.copy(alpha = 0.6f)
                                isMissing && doc.isMandatory -> CrimsonError
                                isMissing -> AmberWarning
                                else -> MaterialTheme.colorScheme.outlineVariant
                            }
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("checklist_doc_card_${doc.rule.id}")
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
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.weight(1f)
                                ) {
                                    StatusPill(
                                        text = if (doc.isMandatory) strings.mandatoryBadge else strings.recommendedBadge,
                                        containerColor = if (doc.isMandatory) NavyContainer else MaterialTheme.colorScheme.surfaceVariant,
                                        contentColor = if (doc.isMandatory) NavyPrimary else MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    StatusPill(
                                        text = if (isVerifiedRule) strings.ruleVerifiedBadge else strings.ruleProvisionalBadge,
                                        containerColor = if (isVerifiedRule) EmeraldContainer else AmberContainer,
                                        contentColor = if (isVerifiedRule) EmeraldSuccess else OnAmberContainer,
                                        icon = if (isVerifiedRule) Icons.Rounded.Verified else null
                                    )
                                }

                                IconButton(
                                    onClick = {
                                        if (isPlaying) onStopVoice() else onSpeakDocument(doc)
                                    },
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .testTag("checklist_listen_${doc.rule.id}")
                                ) {
                                    Icon(
                                        imageVector = if (isPlaying) Icons.Rounded.Stop else Icons.AutoMirrored.Rounded.VolumeUp,
                                        contentDescription = strings.listenField,
                                        tint = if (isPlaying) CrimsonError else TealAccent
                                    )
                                }
                            }

                            Text(
                                text = doc.rule.title.get(language),
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )

                            Text(
                                text = doc.rule.description.get(language),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )

                            Text(
                                text = doc.ruleReason.get(language),
                                style = MaterialTheme.typography.labelMedium,
                                color = NavyPrimary
                            )

                            // Source provenance line
                            if (doc.rule.issuingAuthority.isNotBlank()) {
                                val metaParts = buildList {
                                    add(doc.rule.issuingAuthority)
                                    if (doc.rule.lastVerifiedDate.isNotBlank()) {
                                        add(String.format(strings.lastVerifiedFormat, doc.rule.lastVerifiedDate))
                                    }
                                    if (doc.rule.sourceUrl.isNotBlank()) {
                                        add(doc.rule.sourceUrl)
                                    }
                                }
                                Text(
                                    text = metaParts.joinToString(" • "),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }

                            Row(
                                verticalAlignment = Alignment.Top,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.LocationOn,
                                    contentDescription = null,
                                    tint = TealAccent,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = "${strings.whereToGetLabel} ${doc.rule.whereToGet.get(language)}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                if (isAvailable) {
                                    Button(
                                        onClick = {
                                            onSetAvailability(doc.rule.id, DocumentAvailability.AVAILABLE)
                                        },
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = EmeraldSuccess,
                                            contentColor = Color.White
                                        ),
                                        shape = RoundedCornerShape(12.dp),
                                        modifier = Modifier
                                            .weight(1f)
                                            .heightIn(min = 48.dp)
                                            .testTag("doc_available_${doc.rule.id}")
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.CheckCircle,
                                            contentDescription = null,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(strings.availableBtn)
                                    }
                                } else {
                                    OutlinedButton(
                                        onClick = {
                                            onSetAvailability(doc.rule.id, DocumentAvailability.AVAILABLE)
                                        },
                                        shape = RoundedCornerShape(12.dp),
                                        modifier = Modifier
                                            .weight(1f)
                                            .heightIn(min = 48.dp)
                                            .testTag("doc_available_${doc.rule.id}")
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.CheckCircle,
                                            contentDescription = null,
                                            tint = EmeraldSuccess,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(strings.availableBtn, color = EmeraldSuccess)
                                    }
                                }

                                if (isMissing) {
                                    Button(
                                        onClick = {
                                            onSetAvailability(doc.rule.id, DocumentAvailability.UNAVAILABLE)
                                        },
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = CrimsonError,
                                            contentColor = Color.White
                                        ),
                                        shape = RoundedCornerShape(12.dp),
                                        modifier = Modifier
                                            .weight(1f)
                                            .heightIn(min = 48.dp)
                                            .testTag("doc_missing_${doc.rule.id}")
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Cancel,
                                            contentDescription = null,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(strings.missingBtn)
                                    }
                                } else {
                                    OutlinedButton(
                                        onClick = {
                                            onSetAvailability(doc.rule.id, DocumentAvailability.UNAVAILABLE)
                                        },
                                        shape = RoundedCornerShape(12.dp),
                                        modifier = Modifier
                                            .weight(1f)
                                            .heightIn(min = 48.dp)
                                            .testTag("doc_missing_${doc.rule.id}")
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Cancel,
                                            contentDescription = null,
                                            tint = CrimsonError,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(strings.missingBtn, color = CrimsonError)
                                    }
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(6.dp))

                PrimaryActionButton(
                    text = strings.generateReportCta,
                    icon = Icons.Rounded.Assessment,
                    onClick = onGenerateReport,
                    containerColor = NavyPrimary,
                    testTag = "checklist_generate_report_button"
                )

                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }
}
