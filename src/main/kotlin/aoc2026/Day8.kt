package aoc2026

import AocDay2
import Input
import util.findAllNumbers
import kotlin.math.ceil
import kotlin.math.sqrt

class Day8 : AocDay2 {

    private lateinit var seed: String
    private var passwordStart: Int = -1
    private var passwordLength: Int = -1

    override fun readInput(input: Input) {
        val (seedLine, startLine, lengthLine) = input.asLines()
        seed = seedLine.substring(6).trim()
        passwordStart = startLine.findAllNumbers()[0]
        passwordLength = lengthLine.findAllNumbers()[0]
    }

    override fun part1() {
        repeat(passwordLength) {
            print(getCharAt(seed, 0L + passwordStart + it))
        }
        println()
    }

    override fun part2() {
        repeat(passwordLength) {
            print(getCharAt(seed, 100000000000000 + passwordStart + it))
        }
        println()
    }

    private fun getCharAt(seed: String, index: Long): Char {
        if (index <= seed.length) {
            return seed[index.toInt() - 1]
        }
        val root = triangularRoot(index - seed.length)
        val tnum = triangularNumber(root)
        val diff = tnum + seed.length - index
        val targetIndex = root + diff
        return getCharAt(seed, targetIndex)
    }

    private fun triangularNumber(n: Long): Long {
        return n * (n + 1) / 2
    }

    private fun triangularRoot(n: Long): Long {
        return ceil((sqrt(8.0 * n + 1) - 1) / 2).toLong()
    }

}