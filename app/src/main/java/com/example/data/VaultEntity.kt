package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

enum class AppCategory(val label: String) {
    GAMES("Games"),
    SOCIAL("Social"),
    TOOLS("Tools")
}

@Entity(tableName = "hidden_apps")
data class HiddenAppEntity(
    @PrimaryKey val packageName: String,
    val originalLabel: String,
    val customAlias: String = "",
    val isGame: Boolean = false,
    val category: String = AppCategory.TOOLS.name,
    val hiddenAtMillis: Long = System.currentTimeMillis(),
    val launchCount: Int = 0,
    val lastLaunchedMillis: Long = 0L,
    val checklistRemovedFromHome: Boolean = false,
    val checklistNotificationsMuted: Boolean = false,
    val checklistHiddenInOsSearch: Boolean = false,
    val stealthNote: String = ""
) {
    val displayName: String
        get() = customAlias.ifBlank { originalLabel }

    /**
     * Real stealth percentage for this app:
     * - 25% base for being locked inside StealthVault
     * - 25% for removing from home screen
     * - 25% for muting notifications so nothing leaks in notification shade
     * - 25% for hiding in OS search / Private Space / Secure Folder
     */
    val stealthPercent: Int
        get() {
            var score = 25
            if (checklistRemovedFromHome) score += 25
            if (checklistNotificationsMuted) score += 25
            if (checklistHiddenInOsSearch) score += 25
            return score
        }
}
