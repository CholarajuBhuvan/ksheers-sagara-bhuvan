package com.example.ksheerasagara.service

import com.google.ai.client.generativeai.GenerativeModel
import com.google.ai.client.generativeai.type.content
import com.example.ksheerasagara.BuildConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray

class GeminiService {
    private val generativeModel = GenerativeModel(
        modelName = "gemini-1.5-flash",
        apiKey = BuildConfig.GEMINI_API_KEY
    )

    suspend fun getDairyAdvice(income: Double, expenses: Double, categories: Map<String, Double>): List<String> = withContext(Dispatchers.IO) {
        val prompt = """
            You are an expert agricultural and dairy consultant.
            A dairy farmer has the following monthly financial report:
            Total Income: $income
            Total Expenses: $expenses
            Expense Breakdown: $categories

            Provide 3 concise, actionable suggestions to improve profitability.
            Focus on things like switching to home-grown fodder if Fodder costs are high, checking herd health if Medical is high, etc.
            Keep the tone encouraging for a hard-working farmer.
            Return the advice as a raw JSON array of strings.
        """.trimIndent()

        try {
            val response = generativeModel.generateContent(prompt)
            val text = response.text ?: "[]"
            val jsonArray = JSONArray(text.substringAfter("[").substringBeforeLast("]").let { "[$it]" })
            val result = mutableListOf<String>()
            for (i in 0 until jsonArray.length()) {
                result.add(jsonArray.getString(i))
            }
            result
        } catch (e: Exception) {
            listOf(
                "Monitor your feed quality to ensure maximum milk yield.",
                "Maintain regular checkups to avoid sudden medical costs.",
                "Track labor hours to optimize farm productivity."
            )
        }
    }
}
