package com.emotionaldiary

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import com.emotionaldiary.ui.navigation.DiaryNavHost
import com.emotionaldiary.ui.theme.EmotionalDiaryTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val app = application as EmotionalDiaryApp
        setContent {
            EmotionalDiaryTheme {
                Surface(modifier = Modifier.fillMaxSize()) {
                    DiaryNavHost(repository = app.diaryRepository)
                }
            }
        }
    }
}
