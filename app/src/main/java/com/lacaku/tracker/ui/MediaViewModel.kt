package com.lacaku.tracker.ui

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.lacaku.tracker.data.AppThemeMode
import com.lacaku.tracker.data.BackupManager
import com.lacaku.tracker.data.CoverStorage
import com.lacaku.tracker.data.MediaCategory
import com.lacaku.tracker.data.MediaItem
import com.lacaku.tracker.data.MediaRepository
import com.lacaku.tracker.data.MediaStatus
import com.lacaku.tracker.data.ProgressLog
import com.lacaku.tracker.data.ThemePreferences
import com.lacaku.tracker.data.tagList
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class HomeFilterState(
    val searchQuery: String = "",
    val selectedStatus: MediaStatus? = null,
    val selectedCategory: MediaCategory? = null,
    val selectedTag: String? = null
)

class MediaViewModel(
    private val repository: MediaRepository,
    private val backupManager: BackupManager,
    private val coverStorage: CoverStorage,
    private val themePreferences: ThemePreferences
) : ViewModel() {

    private val _searchQuery = MutableStateFlow("")
    private val _selectedStatus = MutableStateFlow<MediaStatus?>(null)
    private val _selectedCategory = MutableStateFlow<MediaCategory?>(null)
    private val _selectedTag = MutableStateFlow<String?>(null)
    private val _feedbackMessage = MutableStateFlow<String?>(null)

    val themeMode: StateFlow<AppThemeMode> = themePreferences.themeMode

    val allItems: StateFlow<List<MediaItem>> = repository.allItems
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val recentLogs: StateFlow<List<ProgressLog>> = repository.recentLogs
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allTags: StateFlow<List<String>> = allItems
        .map { items ->
            items.flatMap { it.tagList() }
                .distinctBy { it.lowercase() }
                .sortedBy { it.lowercase() }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val filterState: StateFlow<HomeFilterState> = combine(
        _searchQuery,
        _selectedStatus,
        _selectedCategory,
        _selectedTag
    ) { query, status, category, tag ->
        HomeFilterState(
            searchQuery = query,
            selectedStatus = status,
            selectedCategory = category,
            selectedTag = tag
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), HomeFilterState())

    val filteredItems: StateFlow<List<MediaItem>> = combine(
        allItems,
        filterState
    ) { items, filter ->
        val q = filter.searchQuery.trim().lowercase()
        val tagFilter = filter.selectedTag?.lowercase()
        items.filter { item ->
            val matchStatus = filter.selectedStatus == null || item.status == filter.selectedStatus.name
            val matchCategory = filter.selectedCategory == null || item.category == filter.selectedCategory.name
            val matchTag = tagFilter == null || item.tagList().any { it.lowercase() == tagFilter }
            val matchQuery = q.isEmpty() ||
                item.title.lowercase().contains(q) ||
                item.alternativeTitle.lowercase().contains(q) ||
                item.notes.lowercase().contains(q) ||
                item.tags.lowercase().contains(q)
            matchStatus && matchCategory && matchTag && matchQuery
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val feedbackMessage: StateFlow<String?> = _feedbackMessage

    fun observeById(id: Long): Flow<MediaItem?> = repository.observeById(id)

    fun observeLogsForMedia(mediaId: Long): Flow<List<ProgressLog>> =
        repository.observeLogsForMedia(mediaId)

    suspend fun getById(id: Long): MediaItem? = repository.getById(id)

    fun setThemeMode(mode: AppThemeMode) {
        themePreferences.setThemeMode(mode)
    }

    fun setSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun setStatusFilter(status: MediaStatus?) {
        _selectedStatus.value = status
    }

    fun setCategoryFilter(category: MediaCategory?) {
        _selectedCategory.value = category
    }

    fun setTagFilter(tag: String?) {
        _selectedTag.value = tag
    }

    suspend fun importCoverImage(uri: Uri): String? {
        return coverStorage.copyFromUri(uri)
            .onFailure { _feedbackMessage.value = "Gagal menyimpan gambar cover." }
            .getOrNull()
    }

    fun deleteCoverFile(path: String) {
        coverStorage.deleteCover(path)
    }

    fun findSimilarItems(query: String, excludeId: Long = 0L): List<MediaItem> {
        val normalized = normalizeTitle(query)
        if (normalized.length < 2) return emptyList()
        return allItems.value.filter { item ->
            if (item.id == excludeId) return@filter false
            val t = normalizeTitle(item.title)
            val alt = normalizeTitle(item.alternativeTitle)
            t.contains(normalized) || normalized.contains(t) ||
                (alt.isNotEmpty() && (alt.contains(normalized) || normalized.contains(alt)))
        }.take(5)
    }

    fun saveItem(item: MediaItem, onSaved: () -> Unit = {}) {
        viewModelScope.launch {
            repository.saveItem(item)
            _feedbackMessage.value = if (item.id == 0L) {
                "\"${item.title}\" ditambahkan"
            } else {
                "Perubahan disimpan"
            }
            onSaved()
        }
    }

    fun incrementProgress(item: MediaItem) {
        viewModelScope.launch {
            repository.incrementProgress(item)
        }
    }

    fun decrementProgress(item: MediaItem) {
        viewModelScope.launch {
            repository.decrementProgress(item)
        }
    }

    fun deleteItem(id: Long, coverPath: String = "", onDeleted: () -> Unit = {}) {
        viewModelScope.launch {
            if (coverPath.isNotBlank()) {
                coverStorage.deleteCover(coverPath)
            }
            repository.deleteItem(id)
            _feedbackMessage.value = "Item dihapus"
            onDeleted()
        }
    }

    fun exportBackup(uri: Uri) {
        viewModelScope.launch {
            val items = repository.getAll()
            val logs = repository.getAllLogs()
            backupManager.exportToUri(uri, items, logs)
                .onSuccess { count ->
                    _feedbackMessage.value = "Backup berhasil: $count item & ${logs.size} log disimpan."
                }
                .onFailure { error ->
                    _feedbackMessage.value = "Gagal backup: ${error.localizedMessage}"
                }
        }
    }

    fun importBackup(uri: Uri, replaceExisting: Boolean) {
        viewModelScope.launch {
            backupManager.importFromUri(uri)
                .onSuccess { payload ->
                    repository.restoreItems(payload.items, payload.logs, replaceExisting)
                    val mode = if (replaceExisting) "mengganti data lama" else "digabungkan"
                    _feedbackMessage.value = "Restore berhasil: ${payload.items.size} item ($mode)."
                }
                .onFailure { error ->
                    _feedbackMessage.value = "Gagal restore: ${error.localizedMessage}"
                }
        }
    }

    fun clearFeedback() {
        _feedbackMessage.value = null
    }

    private fun normalizeTitle(raw: String): String {
        return raw.lowercase().replace(Regex("[^a-z0-9]"), "")
    }

    class Factory(
        private val repository: MediaRepository,
        private val backupManager: BackupManager,
        private val coverStorage: CoverStorage,
        private val themePreferences: ThemePreferences
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return MediaViewModel(repository, backupManager, coverStorage, themePreferences) as T
        }
    }
}
