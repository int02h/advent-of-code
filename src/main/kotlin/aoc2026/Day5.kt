package aoc2026

import AocDay2
import Input
import javax.annotation.Untainted
import kotlin.collections.plus

class Day5 : AocDay2 {

    private lateinit var buttons: MutableList<Button>

    override fun readInput(input: Input) {
        buttons = input.asText().split(" ").map { Button.parse(it) }.toMutableList()
    }

    override fun part1() {
        buttons += Button.NoOp
        val times = mutableSetOf<Int>()
        for (i in buttons.indices) {
            for (j in buttons.indices) {
                for (k in buttons.indices) {
                    var time = 0
                    time = buttons[i].press(time)
                    time = buttons[j].press(time)
                    time = buttons[k].press(time)
                    times += time
                }
            }
        }
        println(times.sum())
    }

    override fun part2() {
        val visitedTimes = mutableSetOf<Int>()
        fun dp(curTime: Int) {
            visitedTimes += curTime
            for (btn in buttons) {
                val nextTime = btn.press(curTime)
                if (nextTime in 1..<10000 && nextTime != curTime && !visitedTimes.contains(nextTime)) {
                    dp(nextTime)
                }
            }
        }
        dp(0)
        println(visitedTimes.map { it.toLong() }.sum())
    }

    private sealed interface Button {
        fun press(time: Int): Int

        data class Multiply(val value: Int) : Button {
            override fun press(time: Int): Int {
                return time * value
            }

            override fun toString(): String = "[*$value]"
        }

        data class Divide(val value: Int) : Button {
            override fun press(time: Int): Int {
                return time / value
            }

            override fun toString(): String = "[/$value]"
        }

        data class Replace(val value: Int, val withValue: Int) : Button {
            override fun press(time: Int): Int {
                val str = time.toString()
                return str.replace(value.toString(), withValue.toString()).toInt()
            }

            override fun toString(): String = "[$value->$withValue]"
        }

        data object Oct : Button {
            override fun press(time: Int): Int {
                return time.toString(8).toInt()
            }

            override fun toString(): String = "[oct]"
        }

        data object Backspace : Button {
            override fun press(time: Int): Int {
                if (time < 10) {
                    return 0
                } else {
                    return time / 10
                }
            }

            override fun toString(): String = "[bksp]"
        }

        data class Input(val value: Int) : Button {
            override fun press(time: Int): Int {
                if (time == 0) {
                    return value
                } else {
                    return time * 10 + value
                }
            }

            override fun toString(): String = "[$value]"
        }

        data object NoOp : Button {
            override fun press(time: Int): Int = time
        }

        companion object {
            fun parse(rawValue: String): Button {
                val value = rawValue.substring(1 until rawValue.lastIndex)
                return when {
                    value[0] == '*' -> Multiply(value.substring(1).toInt())
                    value[0] == '/' -> Divide(value.substring(1).toInt())
                    value.contains("->") -> {
                        val (v1, v2) = value.split("->").map { it.toInt() }
                        Replace(v1, v2)
                    }
                    value == "oct" -> Oct
                    value == "bksp" -> Backspace
                    else -> Input(value.toInt())
                }
            }
        }
    }
}