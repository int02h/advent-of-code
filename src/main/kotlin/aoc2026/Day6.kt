package aoc2026

import AocDay2
import Input
import util.MatrixUtil
import util.RowColPosition
import kotlin.math.roundToInt
import kotlin.math.sqrt


class Day6 : AocDay2 {

    private val lights = mutableMapOf<Int, Light>()

    override fun readInput(input: Input) {
        input.asLines()
            .map { it.split("-") }
            .forEach { (from, to) ->
                val light = lights.getOrPut(from.toInt()) { Light(from.toInt()) }
                to.split(",")
                    .map { it.toInt() }
                    .map { id -> lights.getOrPut(id) { Light(id) } }
                    .forEach { l ->
                        light.connections += l
                        l.connections += light
                    }
            }

    }

    override fun part1() {
        val lights = lights.values.toMutableList()
        while (lights.size > 5) {
            val toRemove = lights.filter { l -> l.connections.size <= 2 }
            toRemove.forEach { l ->
                l.connections.forEach { c ->
                    c.connections.remove(l)
                }
            }
            lights.removeAll(toRemove)
        }
        println(lights.find { it.connections.size == 4 }!!.id)
    }

    override fun part2() {
        val size = sqrt(lights.size.toFloat()).roundToInt()
        val grid = Array(size) { Array<Light?>(size) { null } }
        var light = lights.values.first { it.connections.size == 2 }
        var pos = RowColPosition(0, 0)
        val visited = mutableSetOf<Light>()
        while (true) {
            grid[pos.row][pos.col] = light
            visited += light
            light = light.connections.first { it.connections.size != 4 && !visited.contains(it) }
            pos = pos.right
            if (light.connections.size == 2) {
                break
            }
        }
        while (true) {
            grid[pos.row][pos.col] = light
            visited += light
            light = light.connections.first { it.connections.size != 4 && !visited.contains(it) }
            pos = pos.down
            if (light.connections.size == 2) {
                break
            }
        }
        grid[pos.row][pos.col] = light

        for (row in 1 until size) {
            for (col in (size - 2) downTo 0) {
                pos = RowColPosition(row, col)
                light = getCommonLight(
                    grid[pos.up.row][pos.up.col]!!,
                    grid[pos.right.row][pos.right.col]!!,
                    visited
                )
                grid[pos.row][pos.col] = light
                visited += light
            }
        }

        MatrixUtil.flipHorizontally(grid)

        val pos1 = findLightPosition(1, grid)
        val pos2 = findLightPosition(2, grid)
        val pos3 = findLightPosition(3, grid)
        val pos2026 = findLightPosition(2026, grid)
        val drow = 47 - pos1.row
        val dcol = 30 - pos1.col

        println("${pos2.row + drow},${pos2.col + dcol}")
        println("${pos3.row + drow},${pos3.col + dcol}")
        println("${pos2026.row + drow},${pos2026.col + dcol}")
    }

    private fun getCommonLight(light: Light, light2: Light, visited: MutableSet<Light>): Light {
        return light.connections.first { l -> light2.connections.contains(l) && !visited.contains(l) }
    }

    private fun findLightPosition(id: Int, grid: Array<Array<Light?>>): RowColPosition {
        for (row in grid.indices) {
            for (col in grid[row].indices) {
                if (grid[row][col]?.id == id) {
                    return RowColPosition(row, col)
                }
            }
        }
        error("Not found")
    }


    private class Light(val id: Int) {
        val connections = mutableListOf<Light>()

        override fun toString(): String = "$id"
    }
}