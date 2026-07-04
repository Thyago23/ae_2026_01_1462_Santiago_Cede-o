package com.pucetec.exam2.mappers

import com.pucetec.exam2.dto.ParkingSpaceDto
import com.pucetec.exam2.dto.TicketDto
import com.pucetec.exam2.entities.ParkingSpace
import com.pucetec.exam2.entities.Ticket

object ParkingSpaceMapper {
    fun toDto(entity: ParkingSpace): ParkingSpaceDto {
        return ParkingSpaceDto(
            id = entity.id,
            code = entity.code,
            occupied = entity.occupied
        )
    }
}

object TicketMapper {
    fun toDto(entity: Ticket): TicketDto {
        return TicketDto(
            id = entity.id,
            licensePlate = entity.licensePlate,
            entryTime = entity.entryTime,
            exitTime = entity.exitTime,
            spaceCode = entity.parkingSpace.code
        )
    }
}
