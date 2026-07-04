package com.pucetec.exam2.entities

import jakarta.persistence.*
import java.time.LocalDateTime

@Entity
@Table(name = "tickets")
class Ticket(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    var id: Long? = null,

    @Column(nullable = false)
    var licensePlate: String,

    @Column(nullable = false)
    var entryTime: LocalDateTime,

    @Column(nullable = true)
    var exitTime: LocalDateTime? = null,

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "parking_space_id", nullable = false)
    var parkingSpace: ParkingSpace
)
