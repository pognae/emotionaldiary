package com.emotionaldiary

import android.app.Application
import com.emotionaldiary.data.local.DiaryDatabase
import com.emotionaldiary.data.repository.DiaryRepository

class EmotionalDiaryApp : Application() {

    lateinit var diaryRepository: DiaryRepository
        private set

    override fun onCreate() {
        super.onCreate()
        val db = DiaryDatabase.create(this)
        diaryRepository = DiaryRepository(this, db.diaryDao())
    }
}
