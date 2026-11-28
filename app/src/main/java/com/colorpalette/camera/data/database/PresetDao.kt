package com.colorpalette.camera.data.database
import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow
@Dao
interface PresetDao {
    @Query("SELECT * FROM presets ORDER BY isBuiltin DESC, name ASC")
    fun observeAll(): Flow<List<PresetEntity>>
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(preset: PresetEntity): Long
    @Query("DELETE FROM presets WHERE id = :id AND isBuiltin = 0")
    suspend fun deleteCustom(id: Long): Int
    @Query("SELECT COUNT(*) FROM presets")
    suspend fun count(): Int
}
