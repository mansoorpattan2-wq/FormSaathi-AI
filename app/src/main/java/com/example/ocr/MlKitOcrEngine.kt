package com.example.ocr

import android.graphics.Bitmap
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.text.TextRecognition
import com.google.mlkit.vision.text.latin.TextRecognizerOptions
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlin.coroutines.resume

data class RecognizedLine(
    val text: String,
    val confidence: Float? = null
)

data class RecognizedDocument(
    val rawText: String,
    val orderedLines: List<String>,
    val detailedLines: List<RecognizedLine> = orderedLines.map { RecognizedLine(it, null) },
    val averageConfidence: Float? = null
)

enum class SupportedOcrScript {
    LATIN_PRINTED_BUNDLED,
    TELUGU_PRINTED_PLANNED,
    DEVANAGARI_PRINTED_PLANNED
}

/**
 * Defines FormSaathi's offline OCR capability and future multi-script routing architecture.
 *
 * Current active engine:
 * - ML Kit Text Recognition Latin v2 (`com.google.mlkit:text-recognition:16.0.1`), which bundles
 *   `text-recognition-bundled-common` inside the APK for offline Latin/English script OCR.
 *
 * Separate Offline Telugu OCR Integration Strategy (planned, not bundled yet):
 * 1. ML Kit v2 does not ship an Indic/Telugu script recognizer.
 * 2. To support printed Telugu forms fully offline without network calls, introduce a secondary
 *    `IndicOcrEngine : OcrEngine` backed by a locally bundled OCR model (e.g., Tesseract4Android
 *    with pruned `tel.traineddata` ~4-6 MB + `eng.traineddata`, or an on-device LiteRT/ONNX
 *    CRNN/PP-OCR Telugu model in `assets/ocr_models/`).
 * 3. Route scans through a `MultiScriptOcrRouter` that runs fast Latin detection first or allows
 *    user script selection ("English Printed Form" vs "Telugu Printed Form"), then maps Telugu
 *    form labels via `ocrAliasesTe` in `knowledge_base.json`.
 */
data class OcrCapabilities(
    val activeScript: SupportedOcrScript = SupportedOcrScript.LATIN_PRINTED_BUNDLED,
    val supportsTeluguPrintedScript: Boolean = false,
    val supportsDevanagariPrintedScript: Boolean = false,
    val isBundledOffline: Boolean = true
)

interface OcrEngine {
    val capabilities: OcrCapabilities
    suspend fun recognizeText(bitmap: Bitmap): Result<RecognizedDocument>
}

class MlKitOcrEngine : OcrEngine {

    override val capabilities: OcrCapabilities = OcrCapabilities()

    private val recognizer by lazy {
        TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS)
    }

    override suspend fun recognizeText(bitmap: Bitmap): Result<RecognizedDocument> {
        if (!ImagePreprocessor.isBitmapUsableForOcr(bitmap)) {
            return Result.failure(
                IllegalArgumentException("Image resolution is too small for reliable OCR.")
            )
        }

        val preprocessed = ImagePreprocessor.prepareForOcr(bitmap)
        return try {
            suspendCancellableCoroutine { continuation ->
                val inputImage = InputImage.fromBitmap(preprocessed, 0)
                recognizer.process(inputImage)
                    .addOnSuccessListener { visionText ->
                        if (!continuation.isActive) return@addOnSuccessListener
                        val sortedLines = visionText.textBlocks
                            .flatMap { block -> block.lines }
                            .sortedWith(
                                compareBy<com.google.mlkit.vision.text.Text.Line>(
                                    { (it.boundingBox?.top ?: 0) / 18 },
                                    { it.boundingBox?.left ?: 0 }
                                )
                            )
                            .mapNotNull { line ->
                                val txt = line.text.trim()
                                if (txt.isBlank()) null else {
                                    val conf = runCatching {
                                        val c = line.confidence
                                        if (c in 0f..1f) c else null
                                    }.getOrNull()
                                    RecognizedLine(text = txt, confidence = conf)
                                }
                            }

                        val orderedTexts = sortedLines.map { it.text }
                        val rawText = if (orderedTexts.isNotEmpty()) {
                            orderedTexts.joinToString(separator = "\n")
                        } else {
                            visionText.text.trim()
                        }
                        val validConfs = sortedLines.mapNotNull { it.confidence }
                        val avgConf = if (validConfs.isNotEmpty()) {
                            validConfs.average().toFloat()
                        } else null

                        continuation.resume(
                            Result.success(
                                RecognizedDocument(
                                    rawText = rawText,
                                    orderedLines = orderedTexts,
                                    detailedLines = sortedLines,
                                    averageConfidence = avgConf
                                )
                            )
                        )
                    }
                    .addOnFailureListener { exception ->
                        if (!continuation.isActive) return@addOnFailureListener
                        continuation.resume(Result.failure(exception))
                    }
            }
        } finally {
            if (preprocessed != bitmap && !preprocessed.isRecycled) {
                preprocessed.recycle()
            }
        }
    }
}
