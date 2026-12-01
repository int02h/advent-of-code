package aoc2026

import AocDay2
import Input
import util.Counter

class Day1 : AocDay2 {

    private lateinit var ids: List<Long>

    override fun readInput(input: Input) {
        ids = input.asLines().map { it.trim().toLong() }
    }

    override fun part1() {
        val counter = Counter<Long>()
        for (id in ids) {
            counter.count(id)
        }
        println(counter.getGreatestCountKeys(3).fold(1L) { acc, k -> acc * k })
    }

    override fun part2() {
        val counter = Counter<Long>()
        for (id in ids) {
            counter.count(id)
        }
        println(counter.getLeastCountKeys(3).fold(1L) { acc, k -> acc * k })
    }
}