package com.example.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.domain.model.CalDate
import com.example.domain.model.EventCategory
import com.example.domain.model.ReminderOffset

@Entity(tableName = "personal_events")
data class EventEntity(
  @PrimaryKey(autoGenerate = true)
  val id: Long = 0L,
  val title: String,
  val description: String = "",
  val dateIso: String, // YYYY-MM-DD
  val hour: Int = 9,
  val minute: Int = 0,
  val categoryName: String = EventCategory.TASK.name,
  val reminderMinutesBefore: Int = ReminderOffset.THIRTY_MINUTES.minutesBefore,
  val reminderEnabled: Boolean = true,
  val createdAtMillis: Long = System.currentTimeMillis(),
) {
  val date: CalDate
    get() = CalDate.fromIsoString(dateIso)

  val category: EventCategory
    get() = runCatching { EventCategory.valueOf(categoryName) }.getOrDefault(EventCategory.CUSTOM)

  val reminderOffset: ReminderOffset
    get() = ReminderOffset.fromMinutes(reminderMinutesBefore)

  fun eventTimestampMillis(): Long = date.toMillisAt(hour, minute)

  fun triggerTimestampMillis(): Long? {
    if (!reminderEnabled || reminderMinutesBefore < 0) return null
    return eventTimestampMillis() - reminderMinutesBefore * 60_000L
  }
}
