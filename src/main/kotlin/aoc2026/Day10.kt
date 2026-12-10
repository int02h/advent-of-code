package aoc2026

import AocDay2
import Input
import org.jgrapht.alg.shortestpath.AStarShortestPath
import org.jgrapht.graph.DefaultUndirectedGraph
import util.Maze

class Day10 : AocDay2 {

    private lateinit var regions: List<List<String>>

    override fun readInput(input: Input) {
        regions = input.asText().split("\n\n").map { it.split("\n") }
    }

    override fun part1() {
        println(regions.fold(1L) { acc, value -> acc * saveRobots(value) })
    }

    override fun part2() {
        println(regions.fold(1L) { acc, value -> acc * saveRobots2(value) })
    }

    private fun saveRobots(region: List<String>): Int {
        val positions = mutableListOf<Maze.Point>()
        for (x in region[0].indices) {
            for (y in region.indices) {
                if (region[y][x] == 'S' || region[y][x] == '@') {
                    positions += Maze.Point(x, y)
                }
            }
        }

        return positions.chunked(2).sumOf { findPathLength(it[0], it[1], region) }
    }

    private fun findPathLength(from: Maze.Point, to: Maze.Point, region: List<String>): Int {
        val maze = Maze { p ->
            region[p.y][p.x] == '.' || region[p.y][p.x] == 'S' || region[p.y][p.x] == '@'
        }
        return maze.findShortestRouteLength(from, to)
    }

    private fun saveRobots2(region: List<String>): Int {
        val distanceCache = mutableMapOf<String, Int>()
        fun getDistance(from: Maze.Point, to: Maze.Point): Int {
            val cached = distanceCache["$from-$to"]
            if (cached != null) {
                return cached
            }
            val maze = Maze { p ->
                region[p.y][p.x] == '.' || region[p.y][p.x] == 'S' || region[p.y][p.x] == '@'
            }
            val result = maze.findShortestRouteLength(from, to)
            distanceCache["$from-$to"] = result
            return result
        }

        val aStar = AStarShortestPath(MazeGraph(region)) { sourceState, targetState ->
            sourceState.positions.indices.maxOf { i ->
                getDistance(sourceState.positions[i], targetState.positions[i]).toDouble()
            }
        }
        val path = aStar.getPath(getSourceRobotState(region), getTargetRobotState(region))
        return path.edgeList.size
    }

    private fun getSourceRobotState(region: List<String>): RobotState {
        val positions = mutableListOf<Maze.Point>()
        for (row in region.indices) {
            for (col in region[row].indices) {
                if (region[row][col] == '@') {
                    positions += Maze.Point(col, row)
                }
            }
        }
        return RobotState(positions)
    }

    private fun getTargetRobotState(region: List<String>): RobotState {
        val positions = mutableListOf<Maze.Point>()
        for (row in region.indices) {
            for (col in region[row].indices) {
                if (region[row][col] == 'S') {
                    positions += Maze.Point(col, row)
                }
            }
        }
        return RobotState(positions)
    }

    private data class RobotState(val positions: List<Maze.Point>)

    private data class MazeEdge(val from: RobotState, val to: RobotState)

    private class MazeGraph(val region: List<String>) :
        DefaultUndirectedGraph<RobotState, MazeEdge>(MazeEdge::class.java) {
        val edgeCache = mutableMapOf<RobotState, Set<MazeEdge>>()

        override fun outgoingEdgesOf(state: RobotState): Set<MazeEdge> {
            val cached = edgeCache[state]
            if (cached != null) {
                return cached
            }
            val ups = mutableListOf<Maze.Point>()
            val downs = mutableListOf<Maze.Point>()
            val lefts = mutableListOf<Maze.Point>()
            val rights = mutableListOf<Maze.Point>()
            state.positions.forEach { pos ->
                ups += if (region[pos.up.y][pos.up.x] != '#') pos.up else pos
                downs += if (region[pos.down.y][pos.down.x] != '#') pos.down else pos
                lefts += if (region[pos.left.y][pos.left.x] != '#') pos.left else pos
                rights += if (region[pos.right.y][pos.right.x] != '#') pos.right else pos
            }
            val result = setOf(
                MazeEdge(state, RobotState(ups)),
                MazeEdge(state, RobotState(downs)),
                MazeEdge(state, RobotState(lefts)),
                MazeEdge(state, RobotState(rights)),
            )
            edgeCache[state] = result
            return result
        }

        override fun containsVertex(v: RobotState): Boolean = true

        override fun getEdgeSource(e: MazeEdge): RobotState {
            return e.from
        }

        override fun getEdgeTarget(e: MazeEdge): RobotState {
            return e.to
        }
    }

}