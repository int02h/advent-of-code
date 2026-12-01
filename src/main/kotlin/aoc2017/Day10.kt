package aoc2017

import AocDay2
import Input

class Day10 : AocDay2 {

    private lateinit var input: String

    override fun readInput(input: Input) {
        this.input = input.asText().trim()
    }

    override fun part1() {
//        val list = CircularList(256)
//        val lengths = input.split(",").filter { it.isNotBlank() }.map { it.trim().toInt() }
//        var skipSize = 0
//        var pos = 0
//        for (len in lengths) {
//            list.reversePart(pos, len)
//            pos += len + skipSize
//            skipSize++
//        }
//        println(list[0] * list[1])
    }

    override fun part2() {
        val list = CircularList(256)
        val lengths = mutableListOf<Int>()
        for (ch in input) {
            lengths += ch.code
        }
        lengths.addAll(listOf(17, 31, 73, 47, 23))

        var skipSize = 0
        var pos = 0
        repeat(64) {
            for (len in lengths) {
                list.reversePart(pos, len)
                pos += len + skipSize
                skipSize++
            }
        }

        val dense = list.chunked(16).map { chunk -> chunk.fold(0) { acc, value -> acc xor value } }
        println(dense.fold("") { acc, value -> acc + String.format("%02x", value) })
    }

    private class CircularList(size: Int) : ArrayList<Int>(size) {

        init {
            repeat(size) {
                add(it)
            }
        }

        override fun get(index: Int): Int {
            return super.get(normalizeIndex(index))
        }

        override fun set(index: Int, element: Int): Int {
            return super.set(normalizeIndex(index), element)
        }

        fun reversePart(pos: Int, len: Int) {
            repeat(len / 2) {
                val tmp = this[pos + it]
                this[pos + it] = this[pos + len - it - 1]
                this[pos + len - it - 1] = tmp
            }
        }

        private fun normalizeIndex(index: Int): Int {
            var index = index
            while (index < 0) {
                index += this.size
            }
            while (index >= this.size) {
                index -= this.size
            }
            return index
        }
    }

}