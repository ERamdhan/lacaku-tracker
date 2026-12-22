package com.lacaku.tracker.data

enum class MediaCategory(
    val displayName: String,
    val unitLabel: String,
    val unitShort: String,
    val usesSeason: Boolean
) {
    MOVIE("Film", "Menit", "mnt", false),
    SERIES("Series", "Episode", "Ep", true),
    ANIME("Anime", "Episode", "Ep", true),
    BOOK("Buku", "Halaman", "Hal", false),
    MANGA("Manga", "Chapter", "Ch", false),
    MANHWA("Manhwa", "Chapter", "Ch", false),
    MANHUA("Manhua", "Chapter", "Ch", false),
    COMIC("Komik", "Chapter", "Ch", false),
    OTHER("Lainnya", "Progres", "Prg", false);

    companion object {
        fun fromName(name: String): MediaCategory {
            return entries.firstOrNull { it.name == name } ?: OTHER
        }
    }
}

enum class MediaStatus(val displayName: String) {
    ONGOING("Sedang Jalan"),
    PLANNED("Rencana"),
    COMPLETED("Selesai"),
    ON_HOLD("Ditunda"),
    DROPPED("Berhenti");

    companion object {
        fun fromName(name: String): MediaStatus {
            return entries.firstOrNull { it.name == name } ?: PLANNED
        }
    }
}
