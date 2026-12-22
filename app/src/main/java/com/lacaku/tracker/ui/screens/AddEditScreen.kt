package com.lacaku.tracker.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AddPhotoAlternate
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.lacaku.tracker.data.MediaCategory
import com.lacaku.tracker.data.MediaItem
import com.lacaku.tracker.data.MediaStatus
import com.lacaku.tracker.data.categoryEnum
import com.lacaku.tracker.data.formatProgress
import com.lacaku.tracker.data.statusEnum
import com.lacaku.tracker.ui.MediaViewModel
import com.lacaku.tracker.ui.components.CoverThumbnail
import com.lacaku.tracker.ui.theme.AmberAccent
import com.lacaku.tracker.ui.theme.AmberContainer
import kotlinx.coroutines.launch

private val SuggestedTags = listOf(
    "Action", "Romance", "Fantasy", "Comedy", "Thriller",
    "Sci-Fi", "Slice of Life", "Drama", "Mystery", "Isekai"
)

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun AddEditScreen(
    itemId: Long,
    viewModel: MediaViewModel,
    onNavigateBack: () -> Unit,
    onOpenExisting: (Long) -> Unit
) {
    val isEditing = itemId > 0L
    val scope = rememberCoroutineScope()

    var title by remember { mutableStateOf("") }
    var altTitle by remember { mutableStateOf("") }
    var category by remember { mutableStateOf(MediaCategory.SERIES) }
    var status by remember { mutableStateOf(MediaStatus.ONGOING) }
    var seasonText by remember { mutableStateOf("1") }
    var progressText by remember { mutableStateOf("0") }
    var totalText by remember { mutableStateOf("") }
    var rating by remember { mutableIntStateOf(0) }
    var tagsText by remember { mutableStateOf("") }
    var coverPath by remember { mutableStateOf("") }
    var notes by remember { mutableStateOf("") }
    var createdAt by remember { mutableLongStateOf(System.currentTimeMillis()) }
    var completedAt by remember { mutableStateOf<Long?>(null) }
    var titleError by remember { mutableStateOf(false) }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        uri?.let {
            scope.launch {
                val savedPath = viewModel.importCoverImage(it)
                if (savedPath != null) {
                    if (coverPath.isNotBlank() && coverPath != savedPath) {
                        viewModel.deleteCoverFile(coverPath)
                    }
                    coverPath = savedPath
                }
            }
        }
    }

    LaunchedEffect(itemId) {
        if (isEditing) {
            viewModel.getById(itemId)?.let { existing ->
                title = existing.title
                altTitle = existing.alternativeTitle
                category = existing.categoryEnum()
                status = existing.statusEnum()
                seasonText = existing.season.toString()
                progressText = existing.currentProgress.toString()
                totalText = existing.totalProgress?.toString() ?: ""
                rating = existing.rating
                tagsText = existing.tags
                coverPath = existing.coverPath
                notes = existing.notes
                createdAt = existing.createdAt
                completedAt = existing.completedAt
            }
        }
    }

    val similarItems = remember(title, altTitle, itemId) {
        val byTitle = viewModel.findSimilarItems(title, excludeId = itemId)
        val byAlt = viewModel.findSimilarItems(altTitle, excludeId = itemId)
        (byTitle + byAlt).distinctBy { it.id }.take(3)
    }

    val currentTags = remember(tagsText) {
        tagsText.split(",").map { it.trim() }.filter { it.isNotEmpty() }.distinct()
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(if (isEditing) "Edit Item" else "Tambah Baru")
                },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = "Kembali"
                        )
                    }
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                CoverThumbnail(
                    coverPath = coverPath,
                    category = category,
                    contentDescription = "Cover",
                    modifier = Modifier.size(width = 72.dp, height = 96.dp),
                    cornerRadius = 12.dp,
                    iconSize = 32.dp
                )
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = "Cover / Poster (Opsional)",
                        style = MaterialTheme.typography.titleMedium
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilledTonalButton(
                            onClick = {
                                photoPickerLauncher.launch(
                                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                )
                            }
                        ) {
                            Icon(Icons.Rounded.AddPhotoAlternate, contentDescription = null)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(if (coverPath.isBlank()) "Pilih Gambar" else "Ganti")
                        }
                        if (coverPath.isNotBlank()) {
                            TextButton(
                                onClick = {
                                    viewModel.deleteCoverFile(coverPath)
                                    coverPath = ""
                                }
                            ) {
                                Icon(Icons.Rounded.DeleteOutline, contentDescription = null)
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Hapus")
                            }
                        }
                    }
                }
            }

            OutlinedTextField(
                value = title,
                onValueChange = {
                    title = it
                    titleError = false
                },
                label = { Text("Judul Utama *") },
                placeholder = { Text("Contoh: Solo Leveling, Breaking Bad, Atomic Habits") },
                isError = titleError,
                supportingText = if (titleError) {
                    { Text("Judul tidak boleh kosong") }
                } else null,
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            if (similarItems.isNotEmpty()) {
                Card(
                    colors = CardDefaults.cardColors(containerColor = AmberContainer),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Rounded.WarningAmber,
                                contentDescription = null,
                                tint = AmberAccent
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Judul mirip sudah ada di daftar kamu:",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = AmberAccent
                            )
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        similarItems.forEach { match ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { onOpenExisting(match.id) }
                                    .padding(vertical = 4.dp),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = "• ${match.title} (${match.categoryEnum().displayName})",
                                    style = MaterialTheme.typography.bodyMedium,
                                    modifier = Modifier.weight(1f)
                                )
                                Text(
                                    text = match.formatProgress(),
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    color = AmberAccent
                                )
                            }
                        }
                    }
                }
            }

            OutlinedTextField(
                value = altTitle,
                onValueChange = { altTitle = it },
                label = { Text("Judul Alternatif (Opsional)") },
                placeholder = { Text("Judul Korea / Jepang / Inggris / Indonesia") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            Text(
                text = "Kategori",
                style = MaterialTheme.typography.titleMedium
            )
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                MediaCategory.entries.forEach { cat ->
                    FilterChip(
                        selected = category == cat,
                        onClick = { category = cat },
                        label = { Text(cat.displayName) }
                    )
                }
            }

            Text(
                text = "Status",
                style = MaterialTheme.typography.titleMedium
            )
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                MediaStatus.entries.forEach { st ->
                    FilterChip(
                        selected = status == st,
                        onClick = { status = st },
                        label = { Text(st.displayName) }
                    )
                }
            }

            Text(
                text = "Progres (${category.unitLabel})",
                style = MaterialTheme.typography.titleMedium
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (category.usesSeason) {
                    OutlinedTextField(
                        value = seasonText,
                        onValueChange = { seasonText = it.filter { c -> c.isDigit() } },
                        label = { Text("Season") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }
                OutlinedTextField(
                    value = progressText,
                    onValueChange = { progressText = it.filter { c -> c.isDigit() } },
                    label = { Text("${category.unitLabel} Saat Ini") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
                OutlinedTextField(
                    value = totalText,
                    onValueChange = { totalText = it.filter { c -> c.isDigit() } },
                    label = { Text("Total (Ops.)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
            }

            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = "Tag / Genre (Opsional)",
                    style = MaterialTheme.typography.titleMedium
                )
                OutlinedTextField(
                    value = tagsText,
                    onValueChange = { tagsText = it },
                    placeholder = { Text("Pisahkan dengan koma, misal: Action, Fantasy") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    SuggestedTags.forEach { tag ->
                        val isSelected = currentTags.any { it.equals(tag, ignoreCase = true) }
                        FilterChip(
                            selected = isSelected,
                            onClick = {
                                val updated = if (isSelected) {
                                    currentTags.filterNot { it.equals(tag, ignoreCase = true) }
                                } else {
                                    currentTags + tag
                                }
                                tagsText = updated.joinToString(", ")
                            },
                            label = { Text(tag) }
                        )
                    }
                }
            }

            Column {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "Rating",
                        style = MaterialTheme.typography.titleMedium
                    )
                    Text(
                        text = if (rating == 0) "Belum dinilai" else "$rating / 10",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
                Slider(
                    value = rating.toFloat(),
                    onValueChange = { rating = it.toInt() },
                    valueRange = 0f..10f,
                    steps = 9
                )
            }

            OutlinedTextField(
                value = notes,
                onValueChange = { notes = it },
                label = { Text("Catatan / Kesan Terakhir (Opsional)") },
                placeholder = { Text("Contoh: Berhenti pas masuk arc dungeon es, seru banget!") },
                minLines = 3,
                maxLines = 5,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(8.dp))

            Button(
                onClick = {
                    val trimmedTitle = title.trim()
                    if (trimmedTitle.isEmpty()) {
                        titleError = true
                        return@Button
                    }
                    val cleanedTags = currentTags.joinToString(", ")
                    val item = MediaItem(
                        id = if (isEditing) itemId else 0L,
                        title = trimmedTitle,
                        alternativeTitle = altTitle.trim(),
                        category = category.name,
                        status = status.name,
                        season = seasonText.toIntOrNull()?.coerceAtLeast(1) ?: 1,
                        currentProgress = progressText.toIntOrNull()?.coerceAtLeast(0) ?: 0,
                        totalProgress = totalText.toIntOrNull()?.takeIf { it > 0 },
                        rating = rating,
                        tags = cleanedTags,
                        coverPath = coverPath,
                        notes = notes.trim(),
                        completedAt = completedAt,
                        createdAt = createdAt
                    )
                    viewModel.saveItem(item) {
                        onNavigateBack()
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                shape = RoundedCornerShape(14.dp)
            ) {
                Icon(Icons.Rounded.Check, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text(if (isEditing) "Simpan Perubahan" else "Simpan ke Daftar")
            }

            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}
