package com.pucetec.exam2.exceptions

class ResourceNotFoundException(message: String) : RuntimeException(message)
class ParkingFullException(message: String) : RuntimeException(message)
class VehicleAlreadyParkedException(message: String) : RuntimeException(message)
class TicketAlreadyClosedException(message: String) : RuntimeException(message)
