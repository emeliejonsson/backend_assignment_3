package se.yrgo.theater.domain

import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.GeneratedValue
import jakarta.persistence.Id
import java.math.BigDecimal

@Entity
class Seat(
    @Column(name = "seat_row")  var row : Char,
    val num : Int,
    val price : BigDecimal,
    val description : String,
    @Id @GeneratedValue var id: Long? = null) {

    override fun toString(): String {
        return "Seat $row$num, $$price ($description)"
    }

}