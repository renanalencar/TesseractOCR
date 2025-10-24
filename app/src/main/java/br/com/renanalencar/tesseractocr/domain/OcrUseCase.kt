package br.com.renanalencar.tesseractocr.domain

import android.graphics.Bitmap
import br.com.renanalencar.tesseractocr.data.OcrRepository

class OcrUseCase(private val repository: OcrRepository) {
    suspend operator fun invoke(bitmap: Bitmap, language: String = "auto"): String {
        return repository.recognizeText(bitmap, language)
    }
}