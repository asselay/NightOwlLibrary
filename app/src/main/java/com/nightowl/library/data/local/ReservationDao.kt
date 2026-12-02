package com.nightowl.library.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface ReservationDao {

    @Query("SELECT * FROM reservations ORDER BY startHour ASC, seatName ASC")
    fun observeAll(): Flow<List<ReservationEntity>>

    @Query("SELECT * FROM reservations WHERE id = :id")
    suspend fun getById(id: Int): ReservationEntity?

    @Query(
        "SELECT * FROM reservations " +
                "WHERE seatId = :seatId AND id != :excludeId " +
                "AND :startHour < endHour AND :endHour > startHour LIMIT 1"
    )
    suspend fun findConflict(seatId: Int, startHour: Int, endHour: Int, excludeId: Int): ReservationEntity?

    @Insert
    suspend fun insert(reservation: ReservationEntity): Long

    @Update
    suspend fun update(reservation: ReservationEntity)

    @Query("DELETE FROM reservations WHERE id = :id")
    suspend fun deleteById(id: Int)
}