package com.nightowl.library.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.nightowl.library.data.model.Reservation

@Entity(tableName = "reservations")
data class ReservationEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val seatId: Int,
    val seatName: String,
    val zoneName: String,
    val studentName: String,
    val startHour: Int,
    val endHour: Int,
    val createdAt: Long = System.currentTimeMillis()
)

fun ReservationEntity.toReservation(): Reservation = Reservation(
    id = id,
    seatId = seatId,
    seatName = seatName,
    zoneName = zoneName,
    studentName = studentName,
    startHour = startHour,
    endHour = endHour
)