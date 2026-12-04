package aoc2026

import AocDay2
import Input

class Day4 : AocDay2 {

    private lateinit var barcodes: List<String>

    override fun readInput(input: Input) {
        barcodes = input.asLines()
    }

    override fun part1() {
        var sum = 0
        for (barcode in barcodes) {
            val result = Result()
            backtrack(barcode, "", result)
            sum += result.pattern.length
        }
        println(sum)
    }

    override fun part2() {
        val barcode = barcodes.joinToString(separator = "")
        for (i in 1..barcode.lastIndex) {
            val pattern = "?".repeat(i).toCharArray()
            var isValid = true
            for ((bi, ch) in barcode.withIndex()) {
                if (ch != '?') {
                    val pi = bi % pattern.size
                    if (pattern[pi] == '?') {
                        pattern[pi] = ch
                    } else if (pattern[pi] != ch) {
                        isValid = false
                        break
                    }
                }
            }
            if (isValid) {
                println(i)
                break
            }
        }
    }

    private fun backtrack(target: String, pattern: String, result: Result) {
        if (!isPartialMatch(current = pattern, target = target)) {
            return
        }
        if (result.pattern.isNotEmpty() && pattern.length >= result.pattern.length) {
            return
        }
        if (isFullMatch(current = pattern, target = target)) {
            result.update(pattern)
            return
        }
        if (target[pattern.length] != '?') {
            backtrack(target, pattern + target[pattern.length], result)
        } else {
            for (color in COLORS) {
                backtrack(target, pattern + color, result)
            }
        }
    }

    private fun isPartialMatch(current: String, target: String): Boolean {
        for ((index, ch) in current.withIndex()) {
            if (target[index] != '?' && target[index] != ch) {
                return false
            }
        }
        return true
    }

    private fun isFullMatch(current: String, target: String): Boolean {
        if (current.isEmpty()) {
            return false
        }
        for ((index, ch) in target.withIndex()) {
            if (target[index] != '?' && current[index % current.length] != ch) {
                return false
            }
        }
        return true
    }

    private class Result(var pattern: String = "") {
        fun update(pattern: String) {
            if (this.pattern.isEmpty() || pattern.length < this.pattern.length) {
                this.pattern = pattern
            }
        }
    }

    companion object {
        private val COLORS = listOf('r', 'o', 'y', 'g', 'b', 'v')
    }
}