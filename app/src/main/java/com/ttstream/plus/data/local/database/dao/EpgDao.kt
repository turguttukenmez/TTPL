package com.ttstream.plus.data.local.database.dao

import androidx.room.*
import com.ttstream.plus.data.local.database.entity.EpgEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface EpgDao {
    @Query("SELECT * FROM epg_programs WHERE channelId = :channelId ORDER BY startTime ASC")
    fun getProgramsForChannel(channelId: String): Flow<List<EpgEntity>>

    @Query("""
        SELECT * FROM epg_programs 
        WHERE channelId = :channelId 
        AND startTime <= :now AND endTime > :now 
        LIMIT 1
    """)
    fun getCurrentProgram(channelId: String, now: Long = System.currentTimeMillis()): Flow<EpgEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPrograms(programs: List<EpgEntity>)

    @Query("DELETE FROM epg_programs WHERE endTime < :before")
    suspend fun deleteOldPrograms(before: Long)
}