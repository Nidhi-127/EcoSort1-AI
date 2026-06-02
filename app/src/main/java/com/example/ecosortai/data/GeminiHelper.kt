package com.example.ecosortai.data

import android.graphics.Bitmap
import com.google.ai.client.generativeai.GenerativeModel
import com.google.ai.client.generativeai.type.content
import com.google.ai.client.generativeai.type.generationConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

object GeminiHelper {
    // Default fallback API key placeholder
    private const val DEFAULT_API_KEY = "YOUR_GEMINI_API_KEY"

    suspend fun analyzeWaste(bitmap: Bitmap, customApiKey: String? = null): String = withContext(Dispatchers.IO) {
        try {
            val activeKey = if (!customApiKey.isNullOrBlank() && customApiKey != DEFAULT_API_KEY) {
                customApiKey
            } else {
                DEFAULT_API_KEY
            }

            if (activeKey == DEFAULT_API_KEY) {
                // If no real API key is set, we return an empty response so the ViewModel knows to trigger simulation mode!
                return@withContext "SIMULATE"
            }

            val generativeModel = GenerativeModel(
                modelName = "gemini-2.5-flash",
                apiKey = activeKey,
                generationConfig = generationConfig {
                    responseMimeType = "application/json"
                }
            )

            val prompt = """
                Analyze this image of a waste item.
                Respond with a JSON object strictly matching this schema:
                { 
                  "item": "String (e.g. Plastic Water Bottle, Banana Peel, Empty Battery)", 
                  "category": "Recycle|Compost|Landfill|Special", 
                  "binType": "String (e.g. Blue Recycling Bin, Organic Waste Bin, Grey Trash Can, E-Waste Collection)", 
                  "instructions": "String (Provide brief step-by-step sorting instructions, e.g. 1. Rinse the bottle. 2. Remove cap. 3. Place in blue bin.)", 
                  "impact": "String (Estimated CO2 emission offsets or environmental lifecycle impact, e.g. Prevents 0.5kg of CO2 and saves raw plastic manufacture)", 
                  "description": "String (Brief explanation of why this item belongs in this category)" 
                }
            """.trimIndent()
            
            val response = generativeModel.generateContent(
                content {
                    image(bitmap)
                    text(prompt)
                }
            )
            response.text ?: """{"item": "Unknown", "category": "Landfill", "binType": "General Waste", "instructions": "Unable to classify", "impact": "Unknown", "description": "Empty response from model."}"""
        } catch (e: Exception) {
            e.printStackTrace()
            """{"item": "Unknown", "category": "Landfill", "binType": "General Waste", "instructions": "Error analyzing image: ${e.localizedMessage}", "impact": "Unknown", "description": "Connection failed."}"""
        }
    }
}
