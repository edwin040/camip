package com.colorpalette.camera.data.database
import androidx.room.Entity
import androidx.room.PrimaryKey
@Entity(tableName = "presets")
data class PresetEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val category: String = "CUSTOM",
    val parametersJson: String,
    val thumbnailUri: String? = null,
    val isBuiltin: Boolean = false,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)
