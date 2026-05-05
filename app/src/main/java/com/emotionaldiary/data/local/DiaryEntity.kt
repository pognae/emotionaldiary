package com.emotionaldiary.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "diary_entries")
data class DiaryEntity(
    @PrimaryKey val id: String,
    val createdAtMillis: Long,
    val userText: String,
    val localImagePath: String?,
    val emotionKey: String,
    val comfortMessage: String,
    val meditationTitle: String,
    val meditationNote: String,
    val meditationUrl: String,
    val snsCaption: String?,
    val snsHashtags: String?,
)
