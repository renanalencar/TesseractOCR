package br.com.renanalencar.tesseractocr.data

import android.content.Context
import android.graphics.Bitmap
import android.util.Log
import com.googlecode.tesseract.android.TessBaseAPI
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.io.IOException

class OcrRepository(private val context: Context) {
    
    private suspend fun prepareTessData(): String = withContext(Dispatchers.IO) {
        val tessDir = File(context.filesDir, "tesseract")
        val tessDataDir = File(tessDir, "tessdata")
        
        Log.d("OcrRepository", "Preparing tessdata directory: ${tessDataDir.absolutePath}")
        
        if (!tessDataDir.exists()) {
            val created = tessDataDir.mkdirs()
            Log.d("OcrRepository", "Created tessdata directory: $created")
        }
        
        // Copy tessdata files from assets if they don't exist
        val assetManager = context.assets
        try {
            val files = assetManager.list("tessdata") ?: emptyArray()
            Log.d("OcrRepository", "Found tessdata files in assets: ${files.joinToString()}")
            
            for (filename in files) {
                val outFile = File(tessDataDir, filename)
                if (!outFile.exists()) {
                    Log.d("OcrRepository", "Copying $filename to ${outFile.absolutePath}")
                    assetManager.open("tessdata/$filename").use { inputStream ->
                        FileOutputStream(outFile).use { outputStream ->
                            inputStream.copyTo(outputStream)
                        }
                    }
                    Log.d("OcrRepository", "Successfully copied $filename, size: ${outFile.length()} bytes")
                } else {
                    Log.d("OcrRepository", "File $filename already exists, size: ${outFile.length()} bytes")
                }
            }
        } catch (e: IOException) {
            Log.e("OcrRepository", "Failed to copy tessdata files", e)
            throw RuntimeException("Failed to copy tessdata files", e)
        }
        
        // List final contents
        val finalFiles = tessDataDir.listFiles()
        Log.d("OcrRepository", "Final tessdata contents: ${finalFiles?.joinToString { "${it.name} (${it.length()} bytes)" }}")
        
        tessDir.absolutePath
    }
    
    private fun ensureARGB8888(bitmap: Bitmap): Bitmap {
        return if (bitmap.config == Bitmap.Config.ARGB_8888) {
            Log.d("OcrRepository", "Bitmap is already ARGB_8888")
            bitmap
        } else {
            Log.d("OcrRepository", "Converting bitmap from ${bitmap.config} to ARGB_8888")
            val convertedBitmap = bitmap.copy(Bitmap.Config.ARGB_8888, false)
            Log.d("OcrRepository", "Bitmap converted successfully")
            convertedBitmap
        }
    }
    
    suspend fun recognizeText(bitmap: Bitmap, language: String = "auto"): String = withContext(Dispatchers.IO) {
        val tess = TessBaseAPI()
        try {
            val dataPath = prepareTessData()
            Log.d("OcrRepository", "Initializing Tesseract with data path: $dataPath")
            
            // Check if the data path and tessdata directory exist
            val tessDataDir = File(dataPath, "tessdata")
            if (!tessDataDir.exists()) {
                return@withContext "Tessdata directory does not exist: ${tessDataDir.absolutePath}"
            }
            
            // Define available languages with better Chinese support and fallbacks
            val availableLanguages = mapOf(
                "auto" to listOf("chi_sim+eng", "chi_tra+eng", "eng"),
                "chinese_simplified" to listOf("chi_sim", "chi_sim+eng", "eng"),
                "chinese_traditional" to listOf("chi_tra", "chi_tra+eng", "eng"),
                "english" to listOf("eng"),
                "chinese_mixed" to listOf("chi_sim+chi_tra+eng", "chi_sim+eng", "chi_tra+eng", "eng")
            )
            
            val languagesToTry = availableLanguages[language] ?: availableLanguages["auto"]!!
            var initialized = false
            var usedLanguage = ""
            
            // Try each language combination in order
            for (langCode in languagesToTry) {
                Log.d("OcrRepository", "Trying to initialize with: $langCode")
                
                // Check if all required language files exist
                val requiredLangs = langCode.split("+")
                val allFilesExist = requiredLangs.all { lang ->
                    val langFile = File(tessDataDir, "$lang.traineddata")
                    val exists = langFile.exists()
                    if (exists) {
                        Log.d("OcrRepository", "$lang.traineddata found, size: ${langFile.length()} bytes")
                    } else {
                        Log.d("OcrRepository", "$lang.traineddata not found: ${langFile.absolutePath}")
                    }
                    exists
                }
                
                if (allFilesExist) {
                    if (tess.init(dataPath, langCode)) {
                        initialized = true
                        usedLanguage = langCode
                        Log.d("OcrRepository", "Successfully initialized with: $langCode")
                        break
                    } else {
                        Log.w("OcrRepository", "Failed to initialize with: $langCode")
                    }
                }
            }
            
            if (!initialized) {
                Log.e("OcrRepository", "Failed to initialize Tesseract with any available language")
                return@withContext "Failed to initialize Tesseract with any available language for: $language"
            }
            
            Log.d("OcrRepository", "Tesseract initialized successfully with: $usedLanguage")
            
            // Configure Tesseract for optimal Chinese character recognition
            val availableProcessors = Runtime.getRuntime().availableProcessors()
            tess.setVariable("tessedit_parallelize", "1")
            Log.d("OcrRepository", "Enabled parallelization for $availableProcessors processors")
            
            // Optimize for Chinese characters
            if (usedLanguage.contains("chi")) {
                tess.setVariable("tessedit_char_whitelist", "") // Allow all characters
                tess.setVariable("tessedit_char_blacklist", "") // No character blacklist
                tess.setVariable("preserve_interword_spaces", "1") // Important for Chinese
                tess.setVariable("tessedit_make_box_from_boxes", "1")
                Log.d("OcrRepository", "Applied Chinese-specific optimizations")
            }
            
            // Set OCR Engine Mode to Neural nets LSTM (best for Chinese)
            tess.setVariable("tessedit_ocr_engine_mode", "1") // LSTM only
            
            // Set Page Segmentation Mode optimized for text blocks
            tess.setPageSegMode(TessBaseAPI.PageSegMode.PSM_AUTO)
            
            // Additional optimizations
            tess.setVariable("tessedit_do_invert", "0")
            tess.setVariable("classify_enable_learning", "0")
            tess.setVariable("classify_enable_adaptive_matcher", "0")
            
            // Ensure bitmap is in the correct format
            val compatibleBitmap = ensureARGB8888(bitmap)
            Log.d("OcrRepository", "Setting image with dimensions: ${compatibleBitmap.width}x${compatibleBitmap.height}")
            
            tess.setImage(compatibleBitmap)
            val result = tess.utF8Text ?: "No text recognized"
            Log.d("OcrRepository", "OCR result (${usedLanguage}): $result")
            result
        } catch (e: Exception) {
            Log.e("OcrRepository", "Error during OCR recognition", e)
            "Error: ${e.message}"
        } finally {
            tess.recycle()
        }
    }
}