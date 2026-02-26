package com.pepite.app.data.remote

import android.util.Base64
import com.pepite.app.data.model.GeminiAnalysisResult
import com.pepite.app.data.model.GeminiItem
import io.ktor.client.*
import io.ktor.client.call.*
import io.ktor.client.engine.okhttp.*
import io.ktor.client.plugins.contentnegotiation.*
import io.ktor.client.plugins.logging.*
import io.ktor.client.request.*
import io.ktor.http.*
import io.ktor.serialization.kotlinx.json.*
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import java.io.File

class GeminiApiClient(private val apiKey: String) {

    private val json = Json {
        ignoreUnknownKeys = true
        isLenient = true
        prettyPrint = false
    }

    private val client = HttpClient(OkHttp) {
        install(ContentNegotiation) {
            json(json)
        }
        install(Logging) {
            level = LogLevel.BODY
        }
    }

    suspend fun analyzeVideo(videoFile: File): Result<GeminiAnalysisResult> {
        return try {
            // Step 1: Upload video to Gemini File API
            val fileUri = uploadFile(videoFile)

            // Step 2: Generate content with the video
            val result = generateContent(fileUri)

            Result.success(result)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    private suspend fun uploadFile(file: File): String {
        // Upload using Gemini File API
        val response = client.post("https://generativelanguage.googleapis.com/upload/v1beta/files?key=$apiKey") {
            header("X-Goog-Upload-Command", "start, upload, finalize")
            header("X-Goog-Upload-Header-Content-Length", file.length().toString())
            header("X-Goog-Upload-Header-Content-Type", "video/mp4")
            contentType(ContentType.Application.OctetStream)
            setBody(file.readBytes())
        }

        val responseBody = response.body<FileUploadResponse>()
        return responseBody.file.uri
    }

    private suspend fun generateContent(fileUri: String): GeminiAnalysisResult {
        val prompt = """
            Analyze this screen recording of a shopping app. For each product/listing visible:
            
            Extract:
            1. Product title
            2. Description (brief)
            3. Seller's asking price
            4. Estimated real market value (based on your knowledge)
            5. Potential profit (market value - seller price)
            6. Source platform (e.g., Leboncoin, Vinted, eBay)
            7. Product category
            8. Product condition
            9. Confidence score (0.0 to 1.0)
            
            Return ONLY a valid JSON object with this exact structure:
            {
                "items": [
                    {
                        "title": "Product Name",
                        "description": "Brief description",
                        "imageUrl": "",
                        "sellerPrice": 50.0,
                        "estimatedValue": 200.0,
                        "profit": 150.0,
                        "sourcePlatform": "Leboncoin",
                        "sourceUrl": "",
                        "category": "Electronics",
                        "condition": "Bon état",
                        "confidenceScore": 0.85
                    }
                ]
            }
            
            Only include items where profit > 0. Sort by profit descending.
            If no profitable items found, return {"items": []}.
        """.trimIndent()

        val requestBody = GeminiRequest(
            contents = listOf(
                Content(
                    parts = listOf(
                        Part(text = prompt),
                        Part(
                            fileData = FileData(
                                mimeType = "video/mp4",
                                fileUri = fileUri
                            )
                        )
                    )
                )
            ),
            generationConfig = GenerationConfig(
                temperature = 0.1f,
                topP = 0.95f,
                maxOutputTokens = 8192,
                responseMimeType = "application/json"
            )
        )

        val response = client.post(
            "https://generativelanguage.googleapis.com/v1beta/models/gemini-1.5-flash:generateContent?key=$apiKey"
        ) {
            contentType(ContentType.Application.Json)
            setBody(requestBody)
        }

        val geminiResponse = response.body<GeminiResponse>()
        val jsonText = geminiResponse.candidates.firstOrNull()
            ?.content?.parts?.firstOrNull()?.text ?: "{\"items\":[]}"

        return json.decodeFromString<GeminiAnalysisResult>(jsonText)
    }

    fun close() {
        client.close()
    }
}

// Request/Response models for Gemini API
@Serializable
data class GeminiRequest(
    val contents: List<Content>,
    val generationConfig: GenerationConfig? = null,
)

@Serializable
data class Content(
    val parts: List<Part>,
    val role: String = "user",
)

@Serializable
data class Part(
    val text: String? = null,
    val fileData: FileData? = null,
)

@Serializable
data class FileData(
    val mimeType: String,
    val fileUri: String,
)

@Serializable
data class GenerationConfig(
    val temperature: Float = 0.1f,
    val topP: Float = 0.95f,
    val maxOutputTokens: Int = 8192,
    val responseMimeType: String = "application/json",
)

@Serializable
data class GeminiResponse(
    val candidates: List<Candidate> = emptyList(),
)

@Serializable
data class Candidate(
    val content: ResponseContent? = null,
)

@Serializable
data class ResponseContent(
    val parts: List<ResponsePart> = emptyList(),
)

@Serializable
data class ResponsePart(
    val text: String? = null,
)

@Serializable
data class FileUploadResponse(
    val file: UploadedFile,
)

@Serializable
data class UploadedFile(
    val name: String = "",
    val uri: String = "",
    val mimeType: String = "",
    val sizeBytes: String = "",
    val state: String = "",
)
