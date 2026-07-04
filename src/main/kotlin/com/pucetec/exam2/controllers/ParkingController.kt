package com.pucetec.exam2.controllers

import com.pucetec.exam2.dto.EnterVehicleRequest
import com.pucetec.exam2.dto.ParkingSpaceDto
import com.pucetec.exam2.dto.TicketDto
import com.pucetec.exam2.services.ParkingService
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.*

@RestController
@RequestMapping("/api/v1/parking")
class ParkingController(
    private val parkingService: ParkingService
) {


    @GetMapping("/available")
    fun getAvailableSpaces(): ResponseEntity<List<ParkingSpaceDto>> {
        val spaces = parkingService.getAvailableSpaces()
        return ResponseEntity.ok(spaces)
    }

    @PostMapping("/entry")
    @ResponseStatus(HttpStatus.CREATED)
    fun enterVehicle(@RequestBody request: EnterVehicleRequest): ResponseEntity<TicketDto> {
        val ticket = parkingService.enterVehicle(request.licensePlate)
        return ResponseEntity.status(HttpStatus.CREATED).body(ticket)
    }

    @PostMapping("/exit/{ticketId}")
    fun exitVehicle(@PathVariable ticketId: Long): ResponseEntity<TicketDto> {
        val ticket = parkingService.exitVehicle(ticketId)
        return ResponseEntity.ok(ticket)
    }
}
