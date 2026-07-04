package com.pucetec.exam2.exceptions

import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.ExceptionHandler
import org.springframework.web.bind.annotation.RestControllerAdvice
import java.time.LocalDateTime

data class ErrorResponse(val timestamp: LocalDateTime, val status: Int, val error: String, val message: String?)

@RestControllerAdvice
class GlobalExceptionHandler {

    @ExceptionHandler(ResourceNotFoundException::class)
    fun handleNotFound(ex: ResourceNotFoundException): ResponseEntity<ErrorResponse> {
        val error = ErrorResponse(LocalDateTime.now(), HttpStatus.NOT_FOUND.value(), "Not Found", ex.message)
        return ResponseEntity(error, HttpStatus.NOT_FOUND)
    }

    @ExceptionHandler(ParkingFullException::class)
    fun handleParkingFull(ex: ParkingFullException): ResponseEntity<ErrorResponse> {
        val error = ErrorResponse(LocalDateTime.now(), HttpStatus.CONFLICT.value(), "Conflict", ex.message)
        return ResponseEntity(error, HttpStatus.CONFLICT)
    }

    @ExceptionHandler(VehicleAlreadyParkedException::class)
    fun handleVehicleAlreadyParked(ex: VehicleAlreadyParkedException): ResponseEntity<ErrorResponse> {
        val error = ErrorResponse(LocalDateTime.now(), HttpStatus.CONFLICT.value(), "Conflict", ex.message)
        return ResponseEntity(error, HttpStatus.CONFLICT)
    }

    @ExceptionHandler(TicketAlreadyClosedException::class)
    fun handleTicketAlreadyClosed(ex: TicketAlreadyClosedException): ResponseEntity<ErrorResponse> {
        val error = ErrorResponse(LocalDateTime.now(), HttpStatus.BAD_REQUEST.value(), "Bad Request", ex.message)
        return ResponseEntity(error, HttpStatus.BAD_REQUEST)
    }
}
