package com.example.habittracker.ui

import kotlin.math.ceil
import kotlin.math.sqrt

internal class BrickLayout(private val target: Int) {
    val maxColumns = ceil(sqrt(target.toDouble())).toInt()
    val rows = 1 + (target - 1) / maxColumns

    // Round cumulative capacity so the longer rows are spread across the wall.
    fun capacity(rowsBuilt: Int): Int =
        ((rowsBuilt.toLong() * target + rows / 2) / rows).toInt()

    fun columns(row: Int) = capacity(row + 1) - capacity(row)

    fun fullRows(completed: Int): Int {
        var low = 0
        var high = rows
        while (low < high) {
            val middle = (low + high + 1) / 2
            if (capacity(middle) <= completed) low = middle else high = middle - 1
        }
        return low
    }
}
