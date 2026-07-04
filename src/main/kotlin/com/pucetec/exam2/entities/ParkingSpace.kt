package com.pucetec.exam2.entities

import jakarta.persistence.*

@Entity
@Table(name = "parking_spaces")
class ParkingSpace(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    var id: Long? = null,

    @Column(nullable = false, unique = true)
    var code: String,

    @Column(nullable = false)
    var occupied: Boolean = false
)
