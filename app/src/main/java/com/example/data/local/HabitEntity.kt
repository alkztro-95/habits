package com.example.data.local

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(tableName = "habits")
data class HabitEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val name: String,
    val cue: String = "",
    val habitType: String = "BINARY", // BINARY, COUNTER, WEEKLY_COUNTER, ABSTINENCE
    val category: String = "NONE", // Optional category key or NONE
    val iconKey: String = "LEAF",
    val colorKey: String = "EMERALD",
    val timeOfDay: String = "ANYTIME",
    val targetDaysMask: Int = 0b1111111, // Bit 0 = Mon .. Bit 6 = Sun
    val targetCount: Int = 1, // Daily target (COUNTER) or weekly target (WEEKLY_COUNTER)
    val unitLabel: String = "",
    val isArchived: Boolean = false,
    val createdAtEpochDay: Long,
    val sortOrder: Int = 0
)

@Entity(
    tableName = "habit_completions",
    foreignKeys = [
        ForeignKey(
            entity = HabitEntity::class,
            parentColumns = ["id"],
            childColumns = ["habitId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [
        Index(value = ["habitId", "epochDay"], unique = true),
        Index(value = ["epochDay"])
    ]
)
data class HabitCompletionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val habitId: Long,
    val epochDay: Long,
    val completedCount: Int = 1,
    val note: String = "",
    val updatedAtMillis: Long = System.currentTimeMillis(),
    val binaryStatus: String = "NONE" // NONE, COMPLETED, FAILED, SKIPPED
)

@Entity(
    tableName = "habit_slips",
    foreignKeys = [
        ForeignKey(
            entity = HabitEntity::class,
            parentColumns = ["id"],
            childColumns = ["habitId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [
        Index(value = ["habitId", "epochDay"]),
        Index(value = ["epochDay"])
    ]
)
data class HabitSlipEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val habitId: Long,
    val epochDay: Long,
    val timestampMillis: Long = System.currentTimeMillis(),
    val note: String = ""
)
