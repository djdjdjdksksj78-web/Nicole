package com.example.data.model

/**
 * Presentation layout style tailored to each day's personal gift content.
 */
enum class ContentType {
    LETTER,
    QUESTION,
    PLAYLIST,
    ANIMATED_CARDS,
    POLAROID_PHOTO,
    REASONS_LIST,
    CHRISTMAS_EVE,
    TIME_CAPSULE,
    NEW_YEARS_EVE,
    FINALE
}

/**
 * Physical lid pattern matching the pink marble Advent Calendar keepsake box.
 */
enum class DoorPattern {
    MARBLE,
    CHEVRON,
    VERTICAL_STRIPE,
    HORIZONTAL_STRIPE,
    DIAGONAL_STRIPE,
    SCALLOP,
    POLKA_DOTS,
    SNOWFLAKES,
    CHRISTMAS_TREE,
    GIFT_BOW,
    GARLAND
}

/**
 * Unlock availability state of a single compartment.
 */
enum class DoorState {
    LOCKED,
    AVAILABLE,
    OPENED
}

/**
 * Grid placement within the 5x11 asymmetric keepsake box mosaic.
 */
data class DoorPlacement(
    val col: Int,
    val row: Int,
    val colSpan: Int,
    val rowSpan: Int,
    val pattern: DoorPattern,
    val badgeOnMarbleDirectly: Boolean = false
)

/**
 * A single music track card for December 12 (Day 8).
 */
data class PlaylistTrack(
    val id: String,
    val title: String,
    val artist: String,
    val defaultUrl: String
)

/**
 * Complete definition of one Advent Calendar day (1..28).
 */
data class AdventEntry(
    val dayNumber: Int,
    val month: Int, // java.util.Calendar.DECEMBER (11) or JANUARY (0)
    val dayOfMonth: Int,
    val year: Int,
    val dateLabel: String,
    val title: String,
    val message: String,
    val contentType: ContentType,
    val placement: DoorPlacement,
    val cardItems: List<String> = emptyList(),
    val playlistTracks: List<PlaylistTrack> = emptyList()
)

/**
 * Local Q&A item saved by Nicole for December 21 (Day 17).
 */
data class WhatIfQuestion(
    val id: String,
    val question: String,
    val note: String = ""
)

/**
 * Snapshot of persisted user preferences and Advent progress.
 */
data class UserPreferences(
    val isLoggedIn: Boolean = false,
    val rememberLogin: Boolean = true,
    val hasOpenedGiftIntro: Boolean = false,
    val openedDays: Set<Int> = emptySet(),
    val day4Response: String = "",
    val day17Questions: List<WhatIfQuestion> = emptyList(),
    val customTrackLinks: Map<String, String> = emptyMap(),
    val snowfallEnabled: Boolean = true,
    val reducedMotion: Boolean = false,
    val musicEnabled: Boolean = false,
    val soundEffectsEnabled: Boolean = true,
    val developerPreviewEnabled: Boolean = false,
    val developerSimulatedUnlockedDay: Int? = null
)
