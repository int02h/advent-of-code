package aoc2026

import AocDay2
import Input

class Day2 : AocDay2 {

    private lateinit var program: String


    override fun readInput(input: Input) {
        program = input.asText().trim()
    }

    override fun part1() {
        val robot = Robot()
        for (ch in program) {
            robot.moveTo(ch)
        }
        println(robot.pos)
    }

    override fun part2() {
        val distanceMap = mutableMapOf<Char, MutableList<Char>>()
        Robot.PATTERN.forEach { ch -> distanceMap[ch] = mutableListOf() }

        for (i in Robot.PATTERN.indices) {
            val from = Robot.PATTERN[i]
            for (j in 1..Robot.PATTERN.length) {
                val to = Robot.PATTERN[(i + j) % Robot.PATTERN.length]
                distanceMap.getValue(from).add(0, to)
            }
        }

        val program = this.program.toMutableList()
        val robot = Robot()
        while (program.isNotEmpty()) {
            for(to in distanceMap.getValue(robot.currentColor)) {
                if (program.remove(to)) {
                    robot.moveTo(to)
                    break
                }
            }
        }
        println(robot.pos)
    }

    private class Robot {
        var pos = 0

        val currentColor: Char
            get() = PATTERN[pos % PATTERN.length]

        fun moveTo(ch: Char) {
            pos++
            while (currentColor != ch) {
                pos++
            }
        }

        companion object {
            const val PATTERN = "roygbv"
        }
    }
}