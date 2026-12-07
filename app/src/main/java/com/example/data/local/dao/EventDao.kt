package com.example.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.data.local.entity.EventEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface EventDao {
  @Query("SELECT * FROM personal_events ORDER BY dateIso ASC, hour ASC, minute ASC")
  fun observeAllEvents(): Flow<List<EventEntity>>

  @Query("SELECT * FROM personal_events WHERE dateIso = :dateIso ORDER BY hour ASC, minute ASC")
  fun observeEventsForDate(dateIso: String): Flow<List<EventEntity>>

  @Query("SELECT * FROM personal_events WHERE reminderEnabled = 1 ORDER BY dateIso ASC, hour ASC, minute ASC")
  suspend fun getEventsWithRemindersOnce(): List<EventEntity>

  @Query("SELECT * FROM personal_events WHERE id = :id LIMIT 1")
  suspend fun getEventById(id: Long): EventEntity?

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertEvent(event: EventEntity): Long

  @Update
  suspend fun updateEvent(event: EventEntity)

  @Delete
  suspend fun deleteEvent(event: EventEntity)

  @Query("DELETE FROM personal_events WHERE id = :id")
  suspend fun deleteEventById(id: Long)
}
