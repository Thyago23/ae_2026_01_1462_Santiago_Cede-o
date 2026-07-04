package com.pucetec.exam2.services

import com.pucetec.exam2.dto.ParkingSpaceDto
import com.pucetec.exam2.dto.TicketDto
import com.pucetec.exam2.entities.Ticket
import com.pucetec.exam2.exceptions.*
import com.pucetec.exam2.mappers.ParkingSpaceMapper
import com.pucetec.exam2.mappers.TicketMapper
import com.pucetec.exam2.repositories.ParkingSpaceRepository
import com.pucetec.exam2.repositories.TicketRepository
import org.slf4j.LoggerFactory
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.time.LocalDateTime

@Service
class ParkingService(
    private val parkingSpaceRepository: ParkingSpaceRepository,
    private val ticketRepository: TicketRepository
) {
    private val log = LoggerFactory.getLogger(ParkingService::class.java)

    private val capacidad = 20

    @Transactional(readOnly = true)
    fun getAvailableSpaces(): List<ParkingSpaceDto> {
        log.info("Consultando espacios disponibles")
        val availableSpaces = parkingSpaceRepository.findByOccupiedFalse()
        return availableSpaces.map { ParkingSpaceMapper.toDto(it) }
    }

    @Transactional
    fun enterVehicle(licensePlate: String): TicketDto {
        log.info("Intentando registrar entrada para el veh?culo: {}", licensePlate)
        

        if (ticketRepository.existsByLicensePlateAndExitTimeIsNull(licensePlate)) {
            log.warn("El veh?culo {} ya se encuentra en el estacionamiento", licensePlate)
            throw VehicleAlreadyParkedException("El veh?culo con placa  ya tiene un ticket activo.")
        }
        

        val occupiedCount = parkingSpaceRepository.countByOccupiedTrue()
        if (occupiedCount >= capacidad) {
            log.warn("El estacionamiento alcanz? su capacidad m?xima de {}", capacidad)
            throw ParkingFullException("El estacionamiento est? lleno. Capacidad m?xima: ")
        }

        val availableSpaces = parkingSpaceRepository.findByOccupiedFalse()
        val space = availableSpaces.firstOrNull() 
            ?: throw ResourceNotFoundException("No hay espacios disponibles en este momento.") // Fallback por si hay concurrencia
            
        space.occupied = true
        parkingSpaceRepository.save(space)
        
        val ticket = Ticket(
            licensePlate = licensePlate,
            entryTime = LocalDateTime.now(),
            parkingSpace = space
        )
        val savedTicket = ticketRepository.save(ticket)
        
        log.info("Entrada registrada exitosamente. Ticket ID: {}, Espacio: {}", savedTicket.id, space.code)
        return TicketMapper.toDto(savedTicket)
    }

    @Transactional
    fun exitVehicle(ticketId: Long): TicketDto {
        log.info("Intentando registrar salida para el ticket ID: {}", ticketId)
        
        val ticket = ticketRepository.findById(ticketId).orElseThrow {
            log.warn("Ticket ID {} no encontrado", ticketId)
            ResourceNotFoundException("Ticket con ID  no encontrado.")
        }

        if (ticket.exitTime != null) {
            log.warn("El ticket ID {} ya se encuentra cerrado", ticketId)
            throw TicketAlreadyClosedException("El ticket con ID  ya registr? su salida.")
        }
        
        ticket.exitTime = LocalDateTime.now()
        
        val space = ticket.parkingSpace
        space.occupied = false
        
        parkingSpaceRepository.save(space)
        val updatedTicket = ticketRepository.save(ticket)
        
        log.info("Salida registrada exitosamente para el ticket ID: {}", ticketId)
        return TicketMapper.toDto(updatedTicket)
    }
}
