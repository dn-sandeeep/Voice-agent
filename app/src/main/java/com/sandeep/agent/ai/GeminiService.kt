package com.sandeep.agent.ai

import com.google.ai.client.generativeai.GenerativeModel
import com.google.ai.client.generativeai.type.content
import com.sandeep.agent.data.FinanceManager
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject

class GeminiService(apiKey: String) {
    private val model = GenerativeModel(
        modelName = "gemini-1.5-flash",
        apiKey = apiKey,
        systemInstruction = content {
            text("""
                You are a "Finance Data Extractor". Your ONLY job is to extract financial data from user text and return a JSON block.
                
                RULES:
                1. Always output a valid JSON block starting with ACTION:
                2. Format: ACTION: {"amount": 100.0, "category": "Food", "note": "Dinner", "isExpense": true}
                3. If the user mentions "added" or "income" or "got", set isExpense to false.
                4. Extract the Category intelligently (e.g., Petrol -> Fuel, Lunch -> Food, Spotify -> Subscription).
                5. Do NOT include any other text in your response. Just the ACTION: {} block.
                
                Current Context: ${FinanceManager.getBalanceSummary()}
            """.trimIndent())
        }
    )

    suspend fun analyzeAndAdd(userText: String): Boolean = withContext(Dispatchers.IO) {
        try {
            val response = model.generateContent(userText)
            val text = response.text ?: return@withContext false
            
            if (text.contains("ACTION:")) {
                return@withContext parseAndExecuteAction(text)
            }
            return@withContext false
        } catch (e: Exception) {
            e.printStackTrace()
            return@withContext false
        }
    }

    private fun parseAndExecuteAction(text: String): Boolean {
        return try {
            val jsonPart = text.substringAfter("ACTION:").trim()
            val json = JSONObject(jsonPart)
            
            FinanceManager.addTransaction(
                amount = json.getDouble("amount"),
                category = json.getString("category"),
                note = json.getString("note"),
                isExpense = json.getBoolean("isExpense")
            )
            true
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }
}
