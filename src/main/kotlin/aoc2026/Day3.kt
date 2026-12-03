package aoc2026

import AocDay2
import Input
import kotlin.math.min

class Day3 : AocDay2 {

    private lateinit var field: List<String>

    override fun readInput(input: Input) {
        field = input.asLines()
    }

    override fun part1() {
        var count = 0
        for (y in 0 until field.lastIndex) {
            for (x in 0 until field[0].lastIndex) {
                var size = min(field.lastIndex - y, field[0].lastIndex - x)
                while (size > 0) {
                    if (
                        field[y][x] == '#' &&
                        field[y + size][x] == '#' &&
                        field[y][x + size] == '#' &&
                        field[y + size][x + size] == '#'
                    ) {
                        count++
                    }
                    size -= 1
                }
            }
        }
        println(count)
    }

    override fun part2() {
        var count = 0
        for (y in 0 until field.lastIndex) {
            for (x in 0 until field[0].lastIndex) {
                var size = min(field.lastIndex - y, field[0].lastIndex - x)
                while (size > 0) {
                    for (d in 0 until size) {
                        if (
                            field[y][x + d] == '#' &&
                            field[y + size - d][x] == '#' &&
                            field[y + d][x + size] == '#' &&
                            field[y + size][x + size - d] == '#'
                        ) {
                            count++
                        }
                    }
                    size -= 1
                }
            }
        }
        println(count)
    }
}