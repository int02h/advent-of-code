package aoc2026

import AocDay2
import Input
import util.RowColPosition

class Day9 : AocDay2 {

    private lateinit var board: Array<CharArray>

    override fun readInput(input: Input) {
        board = input.asLines().map { line -> line.toCharArray() }.toTypedArray()
    }

    override fun part1() {
        val options = mutableSetOf<Char>()
        while (true) {
            var hasChanges = false
            for (row in board.indices) {
                for (col in board[row].indices) {
                    hasChanges = fillCell(row, col, options) || hasChanges
                }
            }
            if (!hasChanges) {
                break
            }
        }
        println(calculatePrintTime())
    }

    override fun part2() {
        val expectedLoopLength = board.sumOf { row-> row.count { it != '#' } }
        fixPartial()
        val brokenList = getBroken()

        while (brokenList.isNotEmpty()) {
            val broken = brokenList.removeFirst()
            val options = mutableSetOf<Char>()
            fillCell(broken.row, broken.col, options)
            if (options.isEmpty()) {
                dump()
                error("No options for $broken")
            }
            val candidates = mutableListOf<Char>()
            for (opt in options) {
                board[broken.row][broken.col] = opt
                val positions = fixPartial()
                val hasLoop = positions.any { pos -> hasLoop(pos, expectedLoopLength) }
                if (!hasLoop) {
                    candidates += opt
                }
                (positions + broken).forEach { pos -> board[pos.row][pos.col] = '.' }
            }

            if (candidates.size == 1) {
                board[broken.row][broken.col] = candidates.first()
                val positions = fixPartial()
                brokenList.removeAll(positions + broken)
            } else {
                brokenList += broken
            }
        }

        println(calculatePrintTime())
    }

    private fun hasLoop(pos: RowColPosition, expectedLoopLength: Int): Boolean {
        var row = pos.row
        var col = pos.col
        var dRow = 0
        var dCol = 0
        var loopLength = 0

        when (board[row][col]) {
            '7' -> {
                dRow = 1; dCol = 0; }
            'J' -> {
                dRow = 0; dCol = -1; }
            'L' -> {
                dRow = -1; dCol = 0; }
            'F' -> {
                dRow = 0; dCol = 1; }
            '-' -> {
                dRow = 0; dCol = 1; }
            '|' -> {
                dRow = 1; dCol = 0; }
        }

        while (true) {
            when (board[row][col]) {
                '7' -> {
                    if (dRow < 0) {
                        col--
                        dCol = -1
                        dRow = 0
                    } else {
                        row++
                        dRow = 1
                        dCol = 0
                    }
                }
                'J' -> {
                    if (dCol > 0) {
                        row--
                        dRow = -1
                        dCol = 0
                    } else {
                        col--
                        dCol = -1
                        dRow = 0
                    }
                }
                'L' -> {
                    if (dCol < 0) {
                        row--
                        dRow = -1
                        dCol = 0
                    } else {
                        col++
                        dCol = 1
                        dRow = 0
                    }
                }
                'F' -> {
                    if (dRow < 0) {
                        col++
                        dCol = 1
                        dRow = 0
                    } else {
                        row++
                        dRow = 1
                        dCol = 0
                    }
                }
                '-' -> col += dCol
                '|' -> row += dRow
                '.' -> return false
                else -> error("Unexpected char")
            }
            loopLength++
            if (row == pos.row && col == pos.col) {
                return loopLength != expectedLoopLength
            }
        }
    }

    private fun fixPartial(): List<RowColPosition> {
        val changedPositions = mutableListOf<RowColPosition>()
        val options = mutableSetOf<Char>()
        while (true) {
            var hasChanges = false
            for (row in board.indices) {
                for (col in board[row].indices) {
                    if (fillCell(row, col, options)) {
                        changedPositions += RowColPosition(row, col)
                        hasChanges = true
                    }
                }
            }
            if (!hasChanges) {
                break
            }
        }
        return changedPositions
    }

    private fun fillCell(row: Int, col: Int, options: MutableSet<Char>): Boolean {
        if (board[row][col] != '.') {
            return false
        }
        val up = getCell(row - 1, col)
        val down = getCell(row + 1, col)
        val left = getCell(row, col - 1)
        val right = getCell(row, col + 1)

        val hasTopConnection = up == '|' || up == 'F' || up == '7'
        val hasBottomConnection = down == '|' || down == 'L' || down == 'J'
        val hasLeftConnection = left == '-' || left == 'L' || left == 'F'
        val hasRightConnection = right == '-' || right == 'J' || right == '7'

        if (hasTopConnection) {
            if (hasLeftConnection && !hasRightConnection && !hasBottomConnection) {
                board[row][col] = 'J'
                return true
            }
            if (hasRightConnection && !hasLeftConnection && !hasBottomConnection) {
                board[row][col] = 'L'
                return true
            }
        }
        if (hasBottomConnection) {
            if (hasLeftConnection && !hasRightConnection && !hasTopConnection) {
                board[row][col] = '7'
                return true
            }
            if (hasRightConnection && !hasLeftConnection && !hasTopConnection) {
                board[row][col] = 'F'
                return true
            }
        }
        if (hasTopConnection && hasBottomConnection && !hasLeftConnection && !hasRightConnection) {
            board[row][col] = '|'
            return true
        }
        if (hasLeftConnection && hasRightConnection && !hasTopConnection && !hasBottomConnection) {
            board[row][col] = '-'
            return true
        }

        val canConnectTop = hasTopConnection || up == '.'
        val canConnectBottom = hasBottomConnection || down == '.'
        val canConnectLeft = hasLeftConnection || left == '.'
        val canConnectRight = hasRightConnection || right == '.'

        options.clear()

        if (canConnectTop) {
            if (canConnectLeft && !hasRightConnection && !hasBottomConnection) {
                options += 'J'
            }
            if (canConnectRight && !hasLeftConnection && !hasBottomConnection) {
                options += 'L'
            }
        }
        if (canConnectBottom) {
            if (canConnectLeft && !hasRightConnection && !hasTopConnection) {
                options += '7'
            }
            if (canConnectRight && !hasLeftConnection && !hasTopConnection) {
                options += 'F'
            }
        }
        if (canConnectTop && canConnectBottom && !hasLeftConnection && !hasRightConnection) {
            options += '|'
        }
        if (canConnectLeft && canConnectRight && !hasTopConnection && !hasBottomConnection) {
            options += '-'
        }

        if (options.size == 1) {
            board[row][col] = options.first()
            return true
        }
        return false
    }

    private fun getCell(row: Int, col: Int): Char {
        return board.getOrNull(row)?.getOrNull(col) ?: '#'
    }

    private fun dump() {
        for (row in board.indices) {
            for (col in board[row].indices) {
                when (board[row][col]) {
                    'L' -> print('└')
                    'J' -> print('┘')
                    'F' -> print('┌')
                    '7' -> print('┐')
                    '-' -> print('─')
                    '|' -> print('│')
                    else -> print(board[row][col])
                }
            }
            println()
        }
    }

    private fun calculatePrintTime(): Long {
        var time = 0L
        for (row in board.indices) {
            for (col in board[row].indices) {
                val factor = 1 + row + col * 1000L
                time += factor * getBasePrintTime(board[row][col])
            }
        }
        return time
    }

    private fun getBasePrintTime(ch: Char): Int =
        when (ch) {
            '|' -> 2
            '-' -> 3
            'F' -> 5
            '7' -> 7
            'L' -> 11
            'J' -> 13
            else -> 0
        }

    private fun getBroken(): MutableList<RowColPosition> {
        val broken = mutableListOf<RowColPosition>()
        for (row in board.indices) {
            for (col in board[row].indices) {
                if (board[row][col] == '.') {
                    broken += RowColPosition(row, col)
                }
            }
        }
        return broken
    }
}