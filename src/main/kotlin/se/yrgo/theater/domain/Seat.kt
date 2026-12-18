package se.yrgo.theater.domain

import java.math.BigDecimal

class Seat(val row : Char, val num : Int, val price : BigDecimal, val desc : String ) {

    data class Seat(val row: Char, val num: Int, val price: BigDecimal, val description: String) {
        override fun toString(): String = "Seat $row-$num $$price ($description)"
    }

    override fun toString(): String {
        return "Seat($num $row)"
    }
}