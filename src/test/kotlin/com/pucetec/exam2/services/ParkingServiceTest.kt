package com.pucetec.exam2.services

import com.pucetec.exam2.entities.ParkingSpace
import com.pucetec.exam2.entities.Ticket
import com.pucetec.exam2.exceptions.ParkingFullException
import com.pucetec.exam2.exceptions.ResourceNotFoundException
import com.pucetec.exam2.exceptions.TicketAlreadyClosedException
import com.pucetec.exam2.exceptions.VehicleAlreadyParkedException
import com.pucetec.exam2.repositories.ParkingSpaceRepository
import com.pucetec.exam2.repositories.TicketRepository
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import java.time.LocalDateTime
import java.util.Optional

class ParkingServiceTest {

    private val parkingSpaceRepository: ParkingSpaceRepository = mockk()
    private val ticketRepository: TicketRepository = mockk()
    private val parkingService = ParkingService(parkingSpaceRepository, ticketRepository)

    @Test
    fun `getAvailableSpaces should return mapped list of available spaces`() {
        val space = ParkingSpace(id = 1L, code = "A1", occupied = false)
        every { parkingSpaceRepository.findByOccupiedFalse() } returns listOf(space)

        val result = parkingService.getAvailableSpaces()

        assertEquals(1, result.size)
        assertEquals("A1", result[0].code)
        assertFalse(result[0].occupied)
        verify(exactly = 1) { parkingSpaceRepository.findByOccupiedFalse() }
    }

    @Test
    fun `enterVehicle should throw VehicleAlreadyParkedException when license plate has active ticket`() {
        val licensePlate = "ABC-1234"
        every { ticketRepository.existsByLicensePlateAndExitTimeIsNull(licensePlate) } returns true

        assertThrows<VehicleAlreadyParkedException> {
            parkingService.enterVehicle(licensePlate)
        }

        verify(exactly = 1) { ticketRepository.existsByLicensePlateAndExitTimeIsNull(licensePlate) }
        verify(exactly = 0) { parkingSpaceRepository.countByOccupiedTrue() }
    }

    @Test
    fun `enterVehicle should throw ParkingFullException when capacity is reached`() {
        val licensePlate = "ABC-1234"
        every { ticketRepository.existsByLicensePlateAndExitTimeIsNull(licensePlate) } returns false
        every { parkingSpaceRepository.countByOccupiedTrue() } returns 20L // Capacidad es 20

        assertThrows<ParkingFullException> {
            parkingService.enterVehicle(licensePlate)
        }

        verify(exactly = 1) { parkingSpaceRepository.countByOccupiedTrue() }
        verify(exactly = 0) { parkingSpaceRepository.findByOccupiedFalse() }
    }

    @Test
    fun `enterVehicle should throw ResourceNotFoundException when no spaces available unexpectedly`() {
        val licensePlate = "ABC-1234"
        every { ticketRepository.existsByLicensePlateAndExitTimeIsNull(licensePlate) } returns false
        every { parkingSpaceRepository.countByOccupiedTrue() } returns 15L
        every { parkingSpaceRepository.findByOccupiedFalse() } returns emptyList()

        assertThrows<ResourceNotFoundException> {
            parkingService.enterVehicle(licensePlate)
        }

        verify(exactly = 1) { parkingSpaceRepository.findByOccupiedFalse() }
        verify(exactly = 0) { ticketRepository.save(any()) }
    }

    @Test
    fun `enterVehicle should successfully create ticket and occupy space`() {
        val licensePlate = "ABC-1234"
        val space = ParkingSpace(id = 1L, code = "A1", occupied = false)
        val expectedTicket = Ticket(id = 100L, licensePlate = licensePlate, entryTime = LocalDateTime.now(), parkingSpace = space)
        
        every { ticketRepository.existsByLicensePlateAndExitTimeIsNull(licensePlate) } returns false
        every { parkingSpaceRepository.countByOccupiedTrue() } returns 10L
        every { parkingSpaceRepository.findByOccupiedFalse() } returns listOf(space)
        every { parkingSpaceRepository.save(any()) } returns space
        every { ticketRepository.save(any()) } returns expectedTicket

        val result = parkingService.enterVehicle(licensePlate)

        assertEquals(100L, result.id)
        assertEquals(licensePlate, result.licensePlate)
        assertEquals("A1", result.spaceCode)
        assertNull(result.exitTime)
        assertTrue(space.occupied)
        
        verify(exactly = 1) { parkingSpaceRepository.save(space) }
        verify(exactly = 1) { ticketRepository.save(any()) }
    }

    @Test
    fun `exitVehicle should throw ResourceNotFoundException when ticket does not exist`() {
        val ticketId = 1L
        every { ticketRepository.findById(ticketId) } returns Optional.empty()

        assertThrows<ResourceNotFoundException> {
            parkingService.exitVehicle(ticketId)
        }

        verify(exactly = 1) { ticketRepository.findById(ticketId) }
        verify(exactly = 0) { parkingSpaceRepository.save(any()) }
    }

    @Test
    fun `exitVehicle should throw TicketAlreadyClosedException when ticket has exitTime`() {
        val ticketId = 1L
        val space = ParkingSpace(id = 1L, code = "A1", occupied = true)
        val ticket = Ticket(id = ticketId, licensePlate = "ABC-123", entryTime = LocalDateTime.now(), exitTime = LocalDateTime.now(), parkingSpace = space)
        
        every { ticketRepository.findById(ticketId) } returns Optional.of(ticket)

        assertThrows<TicketAlreadyClosedException> {
            parkingService.exitVehicle(ticketId)
        }

        verify(exactly = 1) { ticketRepository.findById(ticketId) }
        verify(exactly = 0) { parkingSpaceRepository.save(any()) }
    }

    @Test
    fun `exitVehicle should successfully close ticket and free space`() {
        val ticketId = 1L
        val space = ParkingSpace(id = 1L, code = "A1", occupied = true)
        val ticket = Ticket(id = ticketId, licensePlate = "ABC-123", entryTime = LocalDateTime.now(), exitTime = null, parkingSpace = space)
        
        every { ticketRepository.findById(ticketId) } returns Optional.of(ticket)
        every { parkingSpaceRepository.save(any()) } returns space
        every { ticketRepository.save(any()) } answers { firstArg() }

        val result = parkingService.exitVehicle(ticketId)

        assertNotNull(result.exitTime)
        assertFalse(space.occupied)
        
        verify(exactly = 1) { parkingSpaceRepository.save(space) }
        verify(exactly = 1) { ticketRepository.save(ticket) }
    }
}
