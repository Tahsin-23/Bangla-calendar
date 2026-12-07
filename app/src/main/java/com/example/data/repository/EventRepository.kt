package com.example.data.repository

import com.example.data.local.dao.EventDao
import com.example.data.local.entity.EventEntity
import kotlinx.coroutines.flow.Flow

class EventRepository(private val eventDao: EventDao) {
  val allEvents: Flow<List<EventEntity>> = eventDao.observeAllEvents()

  fun observeEventsForDate(dateIso: String): Flow<List<EventEntity>> =
    eventDao.observeEventsForDate(dateIso)

  suspend fun getEventsWithRemindersOnce(): List<EventEntity> =
    eventDao.getEventsWithRemindersOnce()

  suspend fun getEventById(id: Long): EventEntity? = eventDao.getEventById(id)

  suspend fun upsertEvent(event: EventEntity): Long =
    if (event.id == 0L) {
      eventDao.insertEvent(event)
    } else {
      eventDao.updateEvent(event)
      event.id
    }

  suspend fun deleteEvent(event: EventEntity) = eventDao.deleteEvent(event)

  suspend fun deleteEventById(id: Long) = eventDao.deleteEventById(id)
}
