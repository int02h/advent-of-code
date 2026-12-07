package aoc2026

import AocDay2
import Input
import aoc2026.Day7.Location.Between
import com.microsoft.z3.Context
import com.microsoft.z3.RealExpr
import com.microsoft.z3.Status
import util.dump
import util.findAllSignedNumbers

class Day7 : AocDay2 {

    private val locations = mutableMapOf<String, MutableList<Location>>()

    override fun readInput(input: Input) {
        input.asLines()
            .map { line -> line.split(" is ") }
            .forEach { (name, location) ->
                val location = if (location.startsWith("at ")) {
                    val (x, y) = location.findAllSignedNumbers()
                    Location.Exact(x, y)
                } else if (location.startsWith("between ")) {
                    val (entity1, entity2) = location.findAllNames()
                    Between(entity1, entity2)
                } else {
                    val (x, y) = location.findAllSignedNumbers()
                    val (entity) = location.findAllNames()
                    Location.Relative(x, y, entity)
                }
                locations.getOrPut(name) { mutableListOf() } += location
            }
    }

    override fun part1() {
        solve("SHOVEL")
    }

    override fun part2() {
        solve("X")
    }

    private fun solve(name: String) {
        val ctx = Context()
        val solver = ctx.mkSolver()
        val variables = mutableMapOf<String, RealExpr>()

        locations.forEach { (name, list) ->
            val xn = variables.getOrPut("${name}_x") { ctx.mkRealConst("${name}_x") }
            val yn = variables.getOrPut("${name}_y") { ctx.mkRealConst("${name}_y") }
            list.forEach { location ->
                when (location) {
                    is Between -> {
                        val x1 =
                            variables.getOrPut("${location.entity1}_x") { ctx.mkRealConst("${location.entity1}_x") }
                        val y1 =
                            variables.getOrPut("${location.entity1}_y") { ctx.mkRealConst("${location.entity1}_y") }
                        val x2 =
                            variables.getOrPut("${location.entity2}_x") { ctx.mkRealConst("${location.entity2}_x") }
                        val y2 =
                            variables.getOrPut("${location.entity2}_y") { ctx.mkRealConst("${location.entity2}_y") }
                        solver.add(ctx.mkEq(xn, ctx.mkDiv(ctx.mkAdd(x1, x2), ctx.mkReal(2))))
                        solver.add(ctx.mkEq(yn, ctx.mkDiv(ctx.mkAdd(y1, y2), ctx.mkReal(2))))
                    }
                    is Location.Exact -> {
                        solver.add(ctx.mkEq(xn, ctx.mkReal(location.x)))
                        solver.add(ctx.mkEq(yn, ctx.mkReal(location.y)))
                    }
                    is Location.Relative -> {
                        val xe = variables.getOrPut("${location.entity}_x") { ctx.mkRealConst("${location.entity}_x") }
                        val ye = variables.getOrPut("${location.entity}_y") { ctx.mkRealConst("${location.entity}_y") }
                        solver.add(ctx.mkEq(xn, ctx.mkAdd(xe, ctx.mkReal(location.dx))))
                        solver.add(ctx.mkEq(yn, ctx.mkAdd(ye, ctx.mkReal(location.dy))))
                    }
                }
            }
        }

        if (solver.check() === Status.SATISFIABLE) {
            val model = solver.getModel()
            print(model.evaluate(variables.getValue("${name}_x"), false))
            print(",")
            println(model.evaluate(variables.getValue("${name}_y"), false))
        } else {
            error("No solution exists (UNSAT).")
        }
    }

    private sealed interface Location {
        data class Exact(val x: Int, val y: Int) : Location

        data class Relative(val dx: Int, val dy: Int, val entity: String) : Location

        data class Between(val entity1: String, val entity2: String) : Location
    }

    private fun String.findAllNames(): List<String> {
        val builder = StringBuilder()
        val result = mutableListOf<String>()
        for (ch in this) {
            if (ch in 'A'..'Z') {
                builder.append(ch)
            } else {
                if (builder.isNotEmpty()) {
                    result += builder.dump()
                }
            }
        }
        if (builder.isNotEmpty()) {
            result += builder.dump()
        }
        return result
    }
}