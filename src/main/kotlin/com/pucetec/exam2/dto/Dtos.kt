package com.pucetec.exam2.dto

import java.time.LocalDateTime

data class ParkingSpaceDto(
    val id: Long?,
    val code: String,
    val occupied: Boolean
)

data class TicketDto(
    val id: Long?,
    val licensePlate: String,
    val entryTime: LocalDateTime,
    val exitTime: LocalDateTime?,
    val spaceCode: String
)

data class EnterVehicleRequest(
    val licensePlate: String
)
