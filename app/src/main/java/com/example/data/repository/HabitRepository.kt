package com.example.data.repository

import com.example.data.local.HabitCompletionEntity
import com.example.data.local.HabitDao
import com.example.data.local.HabitEntity
import com.example.data.local.HabitSlipEntity
import com.example.data.model.BinaryDayStatus
import com.example.data.model.HabitAccent
import com.example.data.model.HabitCategory
import com.example.data.model.HabitIcon
import com.example.data.model.HabitItem
import com.example.data.model.HabitTemplate
import com.example.data.model.HabitTimeOfDay
import com.example.data.model.HabitType
import com.example.data.model.SimpleDate
import com.example.data.model.toDomain
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class HabitRepository(private val habitDao: HabitDao) {

    val allHabitsFlow: Flow<List<HabitItem>> = habitDao.observeAllHabits()
        .map { list -> list.map { it.toDomain() } }

    val activeHabitsFlow: Flow<List<HabitItem>> = habitDao.observeActiveHabits()
        .map { list -> list.map { it.toDomain() } }

    val allCompletionsFlow: Flow<List<HabitCompletionEntity>> = habitDao.observeAllCompletions()

    val allSlipsFlow: Flow<List<HabitSlipEntity>> = habitDao.observeAllSlips()

    fun observeHabit(habitId: Long): Flow<HabitItem?> =
        habitDao.observeHabitById(habitId).map { it?.toDomain() }

    fun observeCompletionsForHabit(habitId: Long): Flow<List<HabitCompletionEntity>> =
        habitDao.observeCompletionsForHabit(habitId)

    fun observeSlipsForHabit(habitId: Long): Flow<List<HabitSlipEntity>> =
        habitDao.observeSlipsForHabit(habitId)

    suspend fun saveHabit(
        id: Long? = null,
        name: String,
        cue: String,
        type: HabitType,
        category: HabitCategory?,
        icon: HabitIcon,
        accent: HabitAccent,
        timeOfDay: HabitTimeOfDay,
        targetDaysMask: Int,
        targetCount: Int,
        unitLabel: String
    ): Long {
        val existing = if (id != null && id > 0L) habitDao.getHabitById(id) else null
        val isSingleUnitType = type == HabitType.BINARY || type == HabitType.ABSTINENCE
        val normalizedGoal = if (isSingleUnitType) 1 else targetCount.coerceIn(1, 999)
        val normalizedUnit = if (isSingleUnitType) "" else unitLabel.trim()
        val entity = HabitEntity(
            id = existing?.id ?: 0L,
            name = name.trim(),
            cue = cue.trim(),
            habitType = type.name,
            category = category?.name ?: "NONE",
            iconKey = icon.name,
            colorKey = accent.name,
            timeOfDay = timeOfDay.name,
            targetDaysMask = if (targetDaysMask == 0) 0b1111111 else targetDaysMask,
            targetCount = normalizedGoal,
            unitLabel = normalizedUnit,
            isArchived = existing?.isArchived ?: false,
            createdAtEpochDay = existing?.createdAtEpochDay ?: SimpleDate.today().epochDay,
            sortOrder = existing?.sortOrder ?: 0
        )
        return habitDao.upsertHabit(entity)
    }

    suspend fun createFromTemplate(template: HabitTemplate): Long {
        return saveHabit(
            id = null,
            name = template.title,
            cue = template.cue,
            type = template.type,
            category = template.category,
            icon = template.icon,
            accent = template.accent,
            timeOfDay = template.timeOfDay,
            targetDaysMask = 0b1111111,
            targetCount = template.targetCount,
            unitLabel = template.unitLabel
        )
    }

    suspend fun toggleBinaryHabit(habit: HabitItem, epochDay: Long) {
        val existing = habitDao.getCompletionForDay(habit.id, epochDay)
        val currentStatus = BinaryDayStatus.fromEntity(existing, habit.targetCount)
        val nextStatus = if (currentStatus == BinaryDayStatus.COMPLETED) {
            BinaryDayStatus.UNLOGGED
        } else {
            BinaryDayStatus.COMPLETED
        }
        setBinaryStatus(habit, epochDay, nextStatus, existing?.note)
    }

    suspend fun setBinaryStatus(
        habit: HabitItem,
        epochDay: Long,
        status: BinaryDayStatus,
        noteOverride: String? = null
    ) {
        val existing = habitDao.getCompletionForDay(habit.id, epochDay)
        val resolvedNote = (noteOverride ?: existing?.note.orEmpty()).trim()
        when (status) {
            BinaryDayStatus.UNLOGGED -> {
                if (resolvedNote.isEmpty()) {
                    habitDao.deleteCompletion(habit.id, epochDay)
                } else {
                    habitDao.upsertCompletion(
                        HabitCompletionEntity(
                            id = existing?.id ?: 0L,
                            habitId = habit.id,
                            epochDay = epochDay,
                            completedCount = 0,
                            note = resolvedNote,
                            updatedAtMillis = System.currentTimeMillis(),
                            binaryStatus = "NONE"
                        )
                    )
                }
            }
            BinaryDayStatus.COMPLETED -> {
                habitDao.upsertCompletion(
                    HabitCompletionEntity(
                        id = existing?.id ?: 0L,
                        habitId = habit.id,
                        epochDay = epochDay,
                        completedCount = habit.targetCount,
                        note = if (noteOverride != null) resolvedNote else existing?.note.orEmpty(),
                        updatedAtMillis = System.currentTimeMillis(),
                        binaryStatus = "COMPLETED"
                    )
                )
            }
            BinaryDayStatus.FAILED -> {
                habitDao.upsertCompletion(
                    HabitCompletionEntity(
                        id = existing?.id ?: 0L,
                        habitId = habit.id,
                        epochDay = epochDay,
                        completedCount = 0,
                        note = resolvedNote,
                        updatedAtMillis = System.currentTimeMillis(),
                        binaryStatus = "FAILED"
                    )
                )
            }
            BinaryDayStatus.SKIPPED -> {
                habitDao.upsertCompletion(
                    HabitCompletionEntity(
                        id = existing?.id ?: 0L,
                        habitId = habit.id,
                        epochDay = epochDay,
                        completedCount = 0,
                        note = if (noteOverride != null) resolvedNote else "",
                        updatedAtMillis = System.currentTimeMillis(),
                        binaryStatus = "SKIPPED"
                    )
                )
            }
        }
    }

    suspend fun adjustHabitCount(habit: HabitItem, epochDay: Long, delta: Int) {
        val existing = habitDao.getCompletionForDay(habit.id, epochDay)
        val current = existing?.completedCount ?: 0
        val next = (current + delta).coerceIn(0, 9999)
        if (next == 0 && existing?.note.isNullOrBlank()) {
            habitDao.deleteCompletion(habit.id, epochDay)
        } else {
            habitDao.upsertCompletion(
                HabitCompletionEntity(
                    id = existing?.id ?: 0L,
                    habitId = habit.id,
                    epochDay = epochDay,
                    completedCount = next,
                    note = existing?.note.orEmpty(),
                    updatedAtMillis = System.currentTimeMillis()
                )
            )
        }
    }

    suspend fun saveDayNote(habit: HabitItem, epochDay: Long, note: String) {
        val existing = habitDao.getCompletionForDay(habit.id, epochDay)
        val cleanNote = note.trim()
        val currentBinaryStatus = BinaryDayStatus.fromEntity(existing, habit.targetCount)
        if (existing == null && cleanNote.isEmpty()) return
        if (existing != null && existing.completedCount == 0 && currentBinaryStatus == BinaryDayStatus.UNLOGGED && cleanNote.isEmpty()) {
            habitDao.deleteCompletion(habit.id, epochDay)
            return
        }
        habitDao.upsertCompletion(
            HabitCompletionEntity(
                id = existing?.id ?: 0L,
                habitId = habit.id,
                epochDay = epochDay,
                completedCount = existing?.completedCount ?: 0,
                note = cleanNote,
                updatedAtMillis = System.currentTimeMillis(),
                binaryStatus = existing?.binaryStatus ?: "NONE"
            )
        )
    }

    suspend fun logAbstinenceSlip(habitId: Long, epochDay: Long, note: String): Long {
        return habitDao.insertSlip(
            HabitSlipEntity(
                habitId = habitId,
                epochDay = epochDay,
                timestampMillis = System.currentTimeMillis(),
                note = note.trim()
            )
        )
    }

    suspend fun deleteAbstinenceSlip(slipId: Long) {
        habitDao.deleteSlipById(slipId)
    }

    suspend fun setArchived(habitId: Long, archived: Boolean) {
        habitDao.setArchived(habitId, archived)
    }

    suspend fun deleteHabit(habitId: Long) {
        habitDao.deleteHabit(habitId)
    }
}
