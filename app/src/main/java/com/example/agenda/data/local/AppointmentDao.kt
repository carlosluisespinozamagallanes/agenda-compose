package com.example.agenda.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface AppointmentDao {

    @Query("SELECT * FROM appointments ORDER BY dateTimeMillis ASC, id ASC")
    fun getAll(): Flow<List<AppointmentEntity>>

    @Query("""
        SELECT * FROM appointments
        WHERE date(dateTimeMillis / 1000, 'unixepoch') = date('now', 'localtime')
        ORDER BY dateTimeMillis ASC
    """)
    fun getToday(): Flow<List<AppointmentEntity>>

    @Query("""
        SELECT * FROM appointments
        WHERE date(dateTimeMillis / 1000, 'unixepoch') = date('now', 'localtime', '+1 day')
        ORDER BY dateTimeMillis ASC
    """)
    fun getTomorrow(): Flow<List<AppointmentEntity>>

    @Query("""
        SELECT * FROM appointments
        WHERE date(dateTimeMillis / 1000, 'unixepoch') > date('now', 'localtime', '+1 day')
        ORDER BY dateTimeMillis ASC
    """)
    fun getUpcoming(): Flow<List<AppointmentEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(appointment: AppointmentEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(vararg appointments: AppointmentEntity): List<Long>

    @Update
    suspend fun update(appointment: AppointmentEntity)

    @Delete
    suspend fun delete(appointment: AppointmentEntity)

    @Query("DELETE FROM appointments")
    suspend fun deleteAll()

    @Query("SELECT COUNT(*) FROM appointments")
    suspend fun count(): Int
}
