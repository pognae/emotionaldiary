package com.emotionaldiary.ui.detail

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.emotionaldiary.data.model.Emotion
import com.emotionaldiary.util.ShareHelper
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DetailScreen(
    viewModel: DetailViewModel,
    onBack: () -> Unit,
) {
    val state by viewModel.state.collectAsState()
    val context = LocalContext.current

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("일기 상세") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "뒤로")
                    }
                },
            )
        },
    ) { padding ->
        when {
            state.isLoading -> {
                Text(
                    text = "불러오는 중…",
                    modifier = Modifier
                        .padding(padding)
                        .padding(24.dp),
                )
            }
            state.entry == null -> {
                Text(
                    text = state.error ?: "일기를 찾을 수 없습니다.",
                    modifier = Modifier
                        .padding(padding)
                        .padding(24.dp),
                    color = MaterialTheme.colorScheme.error,
                )
            }
            else -> {
                val entry = state.entry!!
                val emotion = Emotion.fromKey(entry.emotionKey)
                val dateStr = formatDiaryDate(entry.createdAtMillis)

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(padding)
                        .padding(16.dp)
                        .verticalScroll(rememberScrollState()),
                ) {
                    Text(text = dateStr, style = MaterialTheme.typography.labelMedium)
                    Text(
                        text = "감정: ${emotion.displayKo}",
                        style = MaterialTheme.typography.titleMedium,
                        modifier = Modifier.padding(top = 8.dp),
                    )

                    entry.localImagePath?.let { path ->
                        val file = File(path)
                        if (file.exists()) {
                            Spacer(Modifier.height(12.dp))
                            AsyncImage(
                                model = ImageRequest.Builder(context)
                                    .data(file)
                                    .build(),
                                contentDescription = "일기 사진",
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(240.dp),
                            )
                        }
                    }

                    Spacer(Modifier.height(16.dp))
                    Text("나의 기록", style = MaterialTheme.typography.labelLarge)
                    Text(
                        text = entry.userText.ifBlank { "(사진·음성 위주의 기록)" },
                        style = MaterialTheme.typography.bodyLarge,
                        modifier = Modifier.padding(top = 4.dp),
                    )

                    Spacer(Modifier.height(20.dp))
                    Card(
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.primaryContainer,
                        ),
                    ) {
                        Column(Modifier.padding(16.dp)) {
                            Text(
                                "AI의 위로",
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                            )
                            Text(
                                entry.comfortMessage,
                                style = MaterialTheme.typography.bodyLarge,
                                modifier = Modifier.padding(top = 8.dp),
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                            )
                        }
                    }

                    Spacer(Modifier.height(16.dp))
                    Card {
                        Column(Modifier.padding(16.dp)) {
                            Text("추천 명상·음악", style = MaterialTheme.typography.titleSmall)
                            Text(
                                entry.meditationTitle,
                                style = MaterialTheme.typography.titleMedium,
                                modifier = Modifier.padding(top = 8.dp),
                            )
                            Text(
                                entry.meditationNote,
                                style = MaterialTheme.typography.bodyMedium,
                                modifier = Modifier.padding(top = 4.dp),
                            )
                            OutlinedButton(
                                onClick = { ShareHelper.openUrl(context, entry.meditationUrl) },
                                modifier = Modifier.padding(top = 12.dp),
                            ) {
                                Text("듣기 링크 열기")
                            }
                        }
                    }

                    Spacer(Modifier.height(16.dp))
                    Card {
                        Column(Modifier.padding(16.dp)) {
                            Text("SNS 공유 (인스타·X 등)", style = MaterialTheme.typography.titleSmall)
                            Text(
                                "AI가 사진·일기에 맞춘 글과 해시태그를 만들어 드립니다.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(top = 4.dp),
                            )

                            OutlinedButton(
                                onClick = { viewModel.refreshSocialCopy() },
                                modifier = Modifier.padding(top = 12.dp),
                                enabled = !state.isRefreshingSocial,
                            ) {
                                Text(if (state.isRefreshingSocial) "생성 중…" else "캡션·해시태그 만들기")
                            }

                            entry.snsCaption?.let { cap ->
                                Spacer(Modifier.height(12.dp))
                                Text("추천 글", style = MaterialTheme.typography.labelLarge)
                                Text(cap, modifier = Modifier.padding(top = 4.dp))
                            }
                            entry.snsHashtags?.let { tags ->
                                Spacer(Modifier.height(8.dp))
                                Text("해시태그", style = MaterialTheme.typography.labelLarge)
                                Text(tags, modifier = Modifier.padding(top = 4.dp))
                            }

                            Button(
                                onClick = {
                                    val caption = buildString {
                                        entry.snsCaption?.let { append(it).append("\n\n") }
                                        entry.snsHashtags?.let { append(it) }
                                    }.ifBlank { entry.userText }
                                    ShareHelper.shareImageWithText(
                                        context = context,
                                        imagePath = entry.localImagePath,
                                        text = caption,
                                    )
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(top = 12.dp),
                                enabled = entry.snsCaption != null || entry.userText.isNotBlank(),
                            ) {
                                Text("앱 선택해서 공유")
                            }
                        }
                    }

                    state.error?.let { err ->
                        Spacer(Modifier.height(8.dp))
                        Text(err, color = MaterialTheme.colorScheme.error)
                    }
                }
            }
        }
    }
}

private fun formatDiaryDate(millis: Long): String {
    val fmt = SimpleDateFormat("yyyy.MM.dd HH:mm", Locale.KOREA)
    return fmt.format(Date(millis))
}
