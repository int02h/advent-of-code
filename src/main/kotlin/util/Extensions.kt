package util

operator fun List<String>.get(p: Maze.Point): Char = this[p.y][p.x]

fun StringBuilder.dump(): String {
    val result = this.toString()
    clear()
    return result
}