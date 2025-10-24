package br.com.renanalencar.tesseractocr.ui

import android.content.Context
import android.graphics.Bitmap
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import br.com.renanalencar.tesseractocr.data.OcrRepository
import br.com.renanalencar.tesseractocr.domain.OcrUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

data class LanguageOption(
    val code: String,
    val displayName: String
)

class OcrViewModel(context: Context) : ViewModel() {
    private val useCase = OcrUseCase(OcrRepository(context))

    private val _text = MutableStateFlow("")
    val text: StateFlow<String> = _text

    private val _selectedLanguage = MutableStateFlow("auto")
    val selectedLanguage: StateFlow<String> = _selectedLanguage

    private val _isProcessing = MutableStateFlow(false)
    val isProcessing: StateFlow<Boolean> = _isProcessing

    val availableLanguages = listOf(
        LanguageOption("auto", "Auto (Chinese + English)"),
        LanguageOption("english", "English"),
        LanguageOption("chinese_simplified", "Simplified Chinese (简体中文)"),
        LanguageOption("chinese_traditional", "Traditional Chinese (繁體中文)"),
        LanguageOption("chinese_mixed", "Mixed Chinese (中文混合)")
    )

    fun selectLanguage(languageCode: String) {
        _selectedLanguage.value = languageCode
    }

    fun processBitmap(bitmap: Bitmap) {
        viewModelScope.launch {
            _isProcessing.value = true
            try {
                _text.value = useCase(bitmap, _selectedLanguage.value)
            } finally {
                _isProcessing.value = false
            }
        }
    }
}