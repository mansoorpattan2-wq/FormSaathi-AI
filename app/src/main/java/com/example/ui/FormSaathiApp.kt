package com.example.ui

import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.ui.screens.ChecklistScreen
import com.example.ui.screens.FieldGuideScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.OcrReviewScreen
import com.example.ui.screens.ReadinessReportScreen
import com.example.ui.screens.ScannerScreen
import com.example.ui.screens.WelcomeScreen
import com.example.ui.theme.TealAccent
import com.example.viewmodel.FormSaathiViewModel

object Routes {
    const val WELCOME = "welcome"
    const val HOME = "home"
    const val SCANNER = "scanner"
    const val OCR_REVIEW = "ocr_review"
    const val FIELD_GUIDE = "field_guide"
    const val CHECKLIST = "checklist"
    const val READINESS_REPORT = "readiness_report"
}

@Composable
fun FormSaathiApp(
    viewModel: FormSaathiViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    if (uiState.isInitializing) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background),
            contentAlignment = Alignment.Center
        ) {
            CircularProgressIndicator(color = TealAccent)
        }
        return
    }

    val navController = rememberNavController()
    val startDestination = if (uiState.hasCompletedOnboarding) Routes.HOME else Routes.WELCOME

    NavHost(
        navController = navController,
        startDestination = startDestination,
        enterTransition = { fadeIn() },
        exitTransition = { fadeOut() }
    ) {
        composable(Routes.WELCOME) {
            WelcomeScreen(
                selectedLanguage = uiState.language,
                voiceState = uiState.voiceState,
                onSelectLanguage = { viewModel.selectLanguage(it) },
                onHearSample = { viewModel.speakWelcomeSample(it) },
                onStopVoice = { viewModel.stopVoice() },
                onContinue = {
                    viewModel.completeOnboarding(uiState.language)
                    navController.navigate(Routes.HOME) {
                        popUpTo(Routes.WELCOME) { inclusive = true }
                    }
                }
            )
        }

        composable(Routes.HOME) {
            HomeScreen(
                language = uiState.language,
                formsCatalog = uiState.formsCatalog,
                savedProgress = uiState.savedProgress,
                onLanguageSelected = { viewModel.selectLanguage(it) },
                onScanFormClick = {
                    viewModel.resetCurrentScan()
                    navController.navigate(Routes.SCANNER)
                },
                onResumeProgressClick = {
                    if (viewModel.resumeSavedProgress()) {
                        navController.navigate(Routes.FIELD_GUIDE)
                    }
                },
                onOpenSupportedFormGuide = {
                    viewModel.openIncomeCertificateTemplateDirectly()
                    navController.navigate(Routes.FIELD_GUIDE)
                },
                onChangeLanguageScreen = {
                    navController.navigate(Routes.WELCOME)
                }
            )
        }

        composable(Routes.SCANNER) {
            ScannerScreen(
                language = uiState.language,
                ocrOutcome = uiState.ocrOutcome,
                onLanguageSelected = { viewModel.selectLanguage(it) },
                onBack = {
                    viewModel.stopVoice()
                    navController.popBackStack()
                },
                onImageUriReady = { uri, sourceType ->
                    viewModel.scanUri(uri, sourceType)
                },
                onScanSampleIncome = {
                    viewModel.scanSampleIncomeForm()
                },
                onScanSampleReceipt = {
                    viewModel.scanSampleUnsupportedReceipt()
                },
                onOcrCompletedNavigate = {
                    navController.navigate(Routes.OCR_REVIEW)
                }
            )
        }

        composable(Routes.OCR_REVIEW) {
            OcrReviewScreen(
                language = uiState.language,
                scannedBitmap = uiState.scannedBitmap,
                ocrOutcome = uiState.ocrOutcome,
                detectedFields = uiState.detectedFields,
                unknownFields = uiState.unknownFields,
                onLanguageSelected = { viewModel.selectLanguage(it) },
                onBack = {
                    viewModel.stopVoice()
                    navController.popBackStack()
                },
                onFieldValueChange = { fieldId, newVal ->
                    viewModel.updateFieldValue(fieldId, newVal)
                },
                onDismissUnknown = { unknownId ->
                    viewModel.dismissUnknownField(unknownId)
                },
                onOpenFieldGuide = { fieldIndex ->
                    viewModel.selectFieldIndex(fieldIndex)
                    navController.navigate(Routes.FIELD_GUIDE)
                },
                onScanAnother = {
                    viewModel.resetCurrentScan()
                    navController.popBackStack(Routes.SCANNER, inclusive = false)
                },
                onOpenIncomeGuideAnyway = {
                    viewModel.openIncomeCertificateTemplateDirectly()
                    navController.navigate(Routes.FIELD_GUIDE)
                }
            )
        }

        composable(Routes.FIELD_GUIDE) {
            FieldGuideScreen(
                language = uiState.language,
                detectedFields = uiState.detectedFields,
                selectedIndex = uiState.selectedFieldIndex,
                voiceState = uiState.voiceState,
                onLanguageSelected = { viewModel.selectLanguage(it) },
                onBack = {
                    viewModel.stopVoice()
                    navController.popBackStack()
                },
                onSelectFieldIndex = { idx ->
                    viewModel.selectFieldIndex(idx)
                },
                onFieldValueChange = { fieldId, newVal ->
                    viewModel.updateFieldValue(fieldId, newVal)
                },
                onSpeakField = { field ->
                    viewModel.speakField(field)
                },
                onStopVoice = {
                    viewModel.stopVoice()
                },
                onRateSelected = { rate ->
                    viewModel.setSpeechRate(rate)
                },
                onContinueToChecklist = {
                    viewModel.stopVoice()
                    navController.navigate(Routes.CHECKLIST)
                }
            )
        }

        composable(Routes.CHECKLIST) {
            ChecklistScreen(
                language = uiState.language,
                authorityProfiles = uiState.authorityProfiles,
                selectedAuthorityId = uiState.selectedAuthorityId,
                evaluatedDocuments = uiState.evaluatedDocuments,
                voiceState = uiState.voiceState,
                onLanguageSelected = { viewModel.selectLanguage(it) },
                onAuthoritySelected = { viewModel.selectAuthority(it) },
                onBack = {
                    viewModel.stopVoice()
                    navController.popBackStack()
                },
                onSetAvailability = { docId, availability ->
                    viewModel.setDocumentAvailability(docId, availability)
                },
                onSpeakDocument = { doc ->
                    viewModel.speakDocument(doc)
                },
                onStopVoice = {
                    viewModel.stopVoice()
                },
                onGenerateReport = {
                    viewModel.stopVoice()
                    navController.navigate(Routes.READINESS_REPORT)
                }
            )
        }

        composable(Routes.READINESS_REPORT) {
            val selectedProfile = uiState.authorityProfiles.firstOrNull {
                it.id == uiState.selectedAuthorityId
            }
            ReadinessReportScreen(
                language = uiState.language,
                authorityProfile = selectedProfile,
                allDetectedFields = uiState.detectedFields,
                report = uiState.readinessReport,
                voiceState = uiState.voiceState,
                shareableText = viewModel.buildShareableReportText(),
                onLanguageSelected = { viewModel.selectLanguage(it) },
                onBack = {
                    viewModel.stopVoice()
                    navController.popBackStack()
                },
                onJumpToField = { fieldIdx ->
                    viewModel.stopVoice()
                    viewModel.selectFieldIndex(fieldIdx)
                    navController.popBackStack(Routes.FIELD_GUIDE, inclusive = false)
                },
                onJumpToChecklist = {
                    viewModel.stopVoice()
                    navController.popBackStack(Routes.CHECKLIST, inclusive = false)
                },
                onSpeakReport = {
                    viewModel.speakReadinessReport()
                },
                onStopVoice = {
                    viewModel.stopVoice()
                },
                onRateSelected = { rate ->
                    viewModel.setSpeechRate(rate)
                },
                onBackToHome = {
                    viewModel.stopVoice()
                    navController.popBackStack(Routes.HOME, inclusive = false)
                },
                onStartNewScan = {
                    viewModel.resetCurrentScan()
                    navController.navigate(Routes.SCANNER) {
                        popUpTo(Routes.HOME) { inclusive = false }
                    }
                }
            )
        }
    }
}
