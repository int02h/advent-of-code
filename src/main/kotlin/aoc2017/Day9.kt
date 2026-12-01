package aoc2017

import AocDay2
import Input

class Day9 : AocDay2 {

    private lateinit var root: Group
    private lateinit var stream: String

    override fun readInput(input: Input) {
        stream = input.asText()
    }

    override fun part1() {
        var score = 0
        var sum = 0
        var isGarbage = false
        var i = 0
        while (i < stream.length) {
            val ch = stream[i]
            when (ch) {
                '{' -> {
                    if (!isGarbage) {
                        score += 1
                    }
                }
                '}' -> {
                    if (!isGarbage) {
                        sum += score
                        score -= 1
                    }
                }
                '<' -> isGarbage = true
                '>' -> isGarbage = false
                '!' -> i++
                ',' -> Unit
            }
            i++
        }
        println(sum)
    }

    override fun part2() {
        var isGarbage = false
        var garbageCount = 0
        var i = 0
        while (i < stream.length) {
            val ch = stream[i]
            when (ch) {
                '<' -> {
                    if (isGarbage) {
                        garbageCount++
                    } else {
                        isGarbage = true
                    }
                }
                '>' -> isGarbage = false
                '!' -> i++
                else -> if (isGarbage) garbageCount++
            }
            i++
        }
        println(garbageCount)
    }

    private class Group(val parent: Group?, val content: String = "") {
        val subgroups = mutableListOf<Group>()

        var score: Int = 0
    }

}