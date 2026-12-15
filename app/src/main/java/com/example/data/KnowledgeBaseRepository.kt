package com.example.data

import android.content.Context
import com.example.model.FormTemplate
import com.example.model.KnowledgeBase
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class KnowledgeBaseRepository(private val context: Context) {

    private val moshi: Moshi = Moshi.Builder()
        .addLast(KotlinJsonAdapterFactory())
        .build()

    @Volatile
    private var cachedKnowledgeBase: KnowledgeBase? = null

    suspend fun getKnowledgeBase(): KnowledgeBase = withContext(Dispatchers.IO) {
        cachedKnowledgeBase?.let { return@withContext it }
        val json = context.assets.open("knowledge_base.json").bufferedReader().use { it.readText() }
        val adapter = moshi.adapter(KnowledgeBase::class.java)
        val parsed = adapter.fromJson(json)
            ?: error("Failed to parse knowledge_base.json from assets")
        cachedKnowledgeBase = parsed
        parsed
    }

    suspend fun getIncomeCertificateTemplate(): FormTemplate {
        return getKnowledgeBase().forms.first { it.id == "income_certificate" }
    }
}
