package com.example.data

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface

/**
 * Generates crisp, realistic high-resolution document Bitmaps for demonstration.
 * These Bitmaps are processed pixel-by-pixel by the real on-device ML Kit OCR engine —
 * never bypassed with hardcoded OCR text.
 */
object SampleDocumentGenerator {

    fun createIncomeCertificateBitmap(): Bitmap {
        val width = 1240
        val height = 1754
        val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)

        // Warm off-white official paper background
        canvas.drawColor(Color.rgb(249, 250, 251))

        val borderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.rgb(30, 58, 102)
            style = Paint.Style.STROKE
            strokeWidth = 4f
        }
        canvas.drawRect(44f, 44f, width - 44f, height - 44f, borderPaint)

        val headerBandPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.rgb(230, 238, 248)
            style = Paint.Style.FILL
        }
        canvas.drawRect(48f, 48f, width - 48f, 250f, headerBandPaint)

        val titlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.rgb(13, 36, 71)
            textSize = 38f
            typeface = Typeface.create(Typeface.SERIF, Typeface.BOLD)
            textAlign = Paint.Align.CENTER
        }
        val subtitlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.rgb(30, 58, 102)
            textSize = 27f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
            textAlign = Paint.Align.CENTER
        }
        val smallHeaderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.rgb(71, 85, 105)
            textSize = 22f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
            textAlign = Paint.Align.CENTER
        }

        canvas.drawText("GOVERNMENT REVENUE DEPARTMENT", width / 2f, 112f, titlePaint)
        canvas.drawText("APPLICATION FOR INCOME CERTIFICATE", width / 2f, 164f, subtitlePaint)
        canvas.drawText("MeeSeva / Tehsildar Office • Form IC-2026", width / 2f, 212f, smallHeaderPaint)

        val labelPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.rgb(15, 23, 42)
            textSize = 27f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        }
        val valuePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.rgb(15, 23, 42)
            textSize = 27f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
        }
        val linePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.rgb(148, 163, 184)
            strokeWidth = 2f
        }
        val boxPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.rgb(100, 116, 139)
            style = Paint.Style.STROKE
            strokeWidth = 2.5f
        }

        // Photo box on top right below header
        val photoBox = RectF(width - 260f, 285f, width - 80f, 505f)
        canvas.drawRect(photoBox, boxPaint)
        val photoTextPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.rgb(100, 116, 139)
            textSize = 20f
            textAlign = Paint.Align.CENTER
        }
        canvas.drawText("Affix Passport", photoBox.centerX(), photoBox.centerY() - 10f, photoTextPaint)
        canvas.drawText("Photo Here", photoBox.centerX(), photoBox.centerY() + 20f, photoTextPaint)

        val rows = listOf(
            "Applicant Name:" to "Ramesh Kumar Goud",
            "Father / Husband Name:" to "Srinivas Rao",
            "Aadhaar Number:" to "4829 1034 7712",
            "Ration Card No:" to "WAP1234567890",
            "Residential Address:" to "H.No 4-12, Gandhi Nagar, Suryapet Mandal",
            "Occupation:" to "Private Shop Assistant",
            "Annual Income:" to "",
            "Purpose of Certificate:" to "College Scholarship & Fee Reimbursement",
            "Mandal Revenue Inspector Code:" to "MRI-SURYAPET-08"
        )

        var y = 335f
        rows.forEachIndexed { index, (label, value) ->
            val maxRight = if (index < 2) width - 290f else width - 84f
            canvas.drawText("$label $value", 84f, y, if (value.isEmpty()) labelPaint else valuePaint)
            canvas.drawLine(84f, y + 18f, maxRight, y + 18f, linePaint)
            y += 116f
        }

        val notePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.rgb(51, 65, 85)
            textSize = 22f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.ITALIC)
        }
        canvas.drawText(
            "Declaration: I hereby declare that the annual family income stated above is true.",
            84f,
            1460f,
            notePaint
        )
        canvas.drawText("Enclosures: Aadhaar Card, Address Proof, Ration Card, Income Proof", 84f, 1515f, notePaint)
        canvas.drawText("Signature of Applicant: ______________________", 84f, 1625f, labelPaint)

        return bitmap
    }

    fun createUnsupportedReceiptBitmap(): Bitmap {
        val width = 1080
        val height = 1440
        val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        canvas.drawColor(Color.rgb(252, 252, 250))

        val headerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.rgb(30, 41, 59)
            textSize = 42f
            typeface = Typeface.create(Typeface.MONOSPACE, Typeface.BOLD)
            textAlign = Paint.Align.CENTER
        }
        val bodyPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.rgb(51, 65, 85)
            textSize = 30f
            typeface = Typeface.create(Typeface.MONOSPACE, Typeface.NORMAL)
        }

        canvas.drawText("SRINIVASA SUPER MARKET", width / 2f, 140f, headerPaint)
        canvas.drawText("TAX INVOICE / CASH RECEIPT", width / 2f, 200f, bodyPaint.apply {
            textAlign = Paint.Align.CENTER
        })

        bodyPaint.textAlign = Paint.Align.LEFT
        val lines = listOf(
            "Bill No: INV-98421        Date: 15-12-2026",
            "------------------------------------------",
            "1. Sona Masoori Rice 10kg       Rs. 580.00",
            "2. Toor Dal 2kg                 Rs. 310.00",
            "3. Cooking Oil 1L               Rs. 155.00",
            "4. Fresh Milk 2L                Rs. 116.00",
            "------------------------------------------",
            "Subtotal:                       Rs. 1161.00",
            "CGST + SGST (5%):               Rs.   58.05",
            "Grand Total Paid (UPI):         Rs. 1219.05",
            "",
            "Thank you for shopping with us!"
        )
        var y = 320f
        lines.forEach { line ->
            canvas.drawText(line, 90f, y, bodyPaint)
            y += 72f
        }
        return bitmap
    }
}
