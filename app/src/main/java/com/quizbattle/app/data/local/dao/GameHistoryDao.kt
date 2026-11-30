package com.quizbattle.app.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.quizbattle.app.data.local.entity.GameHistoryEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface GameHistoryDao {

    @Query("SELECT * FROM game_history ORDER BY playedAtMillis DESC, id DESC")
    fun observeHistory(): Flow<List<GameHistoryEntity>>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertHistory(record: GameHistoryEntity): Long

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertHistory(records: List<GameHistoryEntity>)

    @Query("DELETE FROM game_history")
    suspend fun clearHistory()
}
