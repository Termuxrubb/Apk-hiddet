package com.example.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface VaultDao {
    @Query("SELECT * FROM hidden_apps ORDER BY isGame DESC, hiddenAtMillis DESC")
    fun observeAllHiddenApps(): Flow<List<HiddenAppEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertApp(app: HiddenAppEntity)

    @Update
    suspend fun updateApp(app: HiddenAppEntity)

    @Query("DELETE FROM hidden_apps WHERE packageName = :packageName")
    suspend fun deleteByPackage(packageName: String)

    @Query("UPDATE hidden_apps SET launchCount = launchCount + 1, lastLaunchedMillis = :timestamp WHERE packageName = :packageName")
    suspend fun recordLaunch(packageName: String, timestamp: Long)

    @Query("UPDATE hidden_apps SET customAlias = :alias, stealthNote = :note WHERE packageName = :packageName")
    suspend fun updateAliasAndNote(packageName: String, alias: String, note: String)

    @Query(
        """
        UPDATE hidden_apps
        SET checklistRemovedFromHome = :removedHome,
            checklistNotificationsMuted = :muted,
            checklistHiddenInOsSearch = :hiddenSearch
        WHERE packageName = :packageName
        """
    )
    suspend fun updateChecklist(
        packageName: String,
        removedHome: Boolean,
        muted: Boolean,
        hiddenSearch: Boolean
    )
}
