package com.example

import android.content.Context
import android.graphics.Bitmap
import androidx.test.core.app.ApplicationProvider
import com.example.data.KnowledgeBaseRepository
import com.example.data.LocalPreferencesRepository
import com.example.data.SampleDocumentGenerator
import com.example.model.AppLanguage
import com.example.model.DocumentAvailability
import com.example.ocr.ImagePreprocessor
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class KnowledgeBaseAndStorageTest {

    @Test
    fun knowledgeBaseLoadsAuditedIncomeFormAndUnsupportedForms() = runTest {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val repo = KnowledgeBaseRepository(context)
        val kb = repo.getKnowledgeBase()

        assertTrue(kb.authorityProfiles.size >= 3)
        val income = kb.forms.first { it.id == "income_certificate" }
        assertTrue(income.supported)
        assertEquals(8, income.fields.size)
        assertTrue(income.requiredDocuments.any { it.verificationStatus == "verified" && it.sourceUrl.isNotBlank() })
        assertTrue(income.requiredDocuments.any { it.verificationStatus == "provisional_demo" })

        val caste = kb.forms.first { it.id == "caste_certificate" }
        val residence = kb.forms.first { it.id == "residence_certificate" }
        assertFalse(caste.supported)
        assertFalse(residence.supported)
    }

    @Test
    fun localPreferencesPersistsLanguageAuthorityAndProgress() = runTest {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val prefs = LocalPreferencesRepository(context)

        prefs.completeOnboarding(AppLanguage.TELUGU)
        prefs.setAuthorityId("ap_sachivalayam")
        prefs.saveFormProgress(
            formId = "income_certificate",
            fieldValues = mapOf("applicant_name" to "Ramesh"),
            docAvailability = mapOf("doc_aadhaar" to DocumentAvailability.AVAILABLE)
        )

        val state = prefs.preferencesFlow.first()
        assertEquals(AppLanguage.TELUGU, state.language)
        assertTrue(state.hasCompletedOnboarding)
        assertEquals("ap_sachivalayam", state.authorityId)
        assertNotNull(state.savedProgress)
        assertEquals("Ramesh", state.savedProgress?.fieldValues?.get("applicant_name"))
    }

    @Test
    fun imagePreprocessorAndSampleGeneratorsProduceValidBitmaps() {
        val tiny = Bitmap.createBitmap(50, 50, Bitmap.Config.ARGB_8888)
        assertFalse(ImagePreprocessor.isBitmapUsableForOcr(tiny))

        val incomeBitmap = SampleDocumentGenerator.createIncomeCertificateBitmap()
        assertTrue(ImagePreprocessor.isBitmapUsableForOcr(incomeBitmap))
        val processed = ImagePreprocessor.prepareForOcr(incomeBitmap)
        assertEquals(incomeBitmap.width, processed.width)

        val receiptBitmap = SampleDocumentGenerator.createUnsupportedReceiptBitmap()
        assertTrue(ImagePreprocessor.isBitmapUsableForOcr(receiptBitmap))
    }
}
