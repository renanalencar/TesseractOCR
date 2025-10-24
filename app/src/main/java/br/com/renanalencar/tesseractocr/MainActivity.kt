package br.com.renanalencar.tesseractocr

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.viewmodel.compose.viewModel
import br.com.renanalencar.tesseractocr.ui.OcrScreen
import br.com.renanalencar.tesseractocr.ui.OcrViewModel
import br.com.renanalencar.tesseractocr.ui.theme.TesseractOCRTheme
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory


class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val viewModel: OcrViewModel = viewModel(
                factory = viewModelFactory {
                    initializer {
                        OcrViewModel(this@MainActivity)
                    }
                }
            )
            TesseractOCRTheme {
                OcrScreen(viewModel)
            }
        }
    }
}

@Composable
fun Greeting(name: String, modifier: Modifier = Modifier) {
    Text(
        text = "Hello $name!",
        modifier = modifier
    )
}

@Preview(showBackground = true)
@Composable
fun GreetingPreview() {
    TesseractOCRTheme {
        Greeting("Android")
    }
}