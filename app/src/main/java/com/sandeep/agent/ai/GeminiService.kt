package com.sandeep.agent.ai

import com.google.ai.client.generativeai.GenerativeModel
import com.google.ai.client.generativeai.type.content
import com.sandeep.agent.data.FinanceManager
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject

class GeminiService(apiKey: String) {
    private val model = GenerativeModel(
        modelName = "gemini-2.5-flash",
        apiKey = apiKey,
        systemInstruction = content {
            text("""
                You are a "Finance Data Extractor". Your ONLY job is to extract financial data from user text and return a JSON block.
                
                RULES:
                1. Always output a valid JSON block containing: amount (Double), category (String), note (String), isExpense (Boolean).
                2. Extract the Category intelligently (e.g., Petrol -> Fuel, Lunch -> Food).
                3. If the user mentions "added" or "income" or "got", set isExpense to false.
                4. Do NOT include any other text in your response. Just the JSON block.
                
                EXAMPLE OUTPUT:
                {"amount": 100.0, "category": "Food", "note": "Chai", "isExpense": true}
            """.trimIndent())
        }
    )

    /**
     * Analyzes and adds a transaction.
     * @return null if successful, or an error message string if failed.
     */
    suspend fun analyzeAndAdd(userText: String): String? = withContext(Dispatchers.IO) {
        try {
            val context = FinanceManager.getBalanceSummary()
            val fullPrompt = "Context: $context\n\nUser Input: $userText"
            
            val response = model.generateContent(fullPrompt)
            val text = response.text
            
            if (text == null) {
                return@withContext "Error: Gemini returned a null response."
            }
            
            println("Gemini Raw Response: $text")
            
            return@withContext parseAndExecuteAction(text)
        } catch (e: Exception) {
            println("GeminiService: API Error")
            e.printStackTrace()
            return@withContext "API Error: ${e.localizedMessage ?: "Unknown error"}"
        }
    }

    private fun parseAndExecuteAction(text: String): String? {
        return try {
            val startIndex = text.indexOf('{')
            val endIndex = text.lastIndexOf('}')
            
            if (startIndex == -1 || endIndex == -1 || endIndex <= startIndex) {
                return "Parse Error: No JSON block found in response. Response was: $text"
            }
            
            val jsonPart = text.substring(startIndex, endIndex + 1)
            val json = JSONObject(jsonPart)
            
            FinanceManager.addTransaction(
                amount = json.getDouble("amount"),
                category = json.getString("category"),
                note = json.getString("note"),
                isExpense = json.getBoolean("isExpense")
            )
            null // Success
        } catch (e: Exception) {
            println("GeminiService: Parsing failed")
            e.printStackTrace()
            "Parse Error: ${e.localizedMessage}. Response was: $text"
        }
    }
}
