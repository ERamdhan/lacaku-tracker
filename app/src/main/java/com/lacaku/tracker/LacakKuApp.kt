package com.lacaku.tracker

import android.app.Application
import com.lacaku.tracker.data.AppDatabase
import com.lacaku.tracker.data.BackupManager
import com.lacaku.tracker.data.CoverStorage
import com.lacaku.tracker.data.MediaRepository
import com.lacaku.tracker.data.ThemePreferences

class LacakKuApp : Application() {
    val database by lazy { AppDatabase.getInstance(this) }
    val repository by lazy { MediaRepository(database.mediaDao(), database.progressLogDao()) }
    val backupManager by lazy { BackupManager(this) }
    val coverStorage by lazy { CoverStorage(this) }
    val themePreferences by lazy { ThemePreferences(this) }
}
