package util

object MatrixUtil {
    fun <T> rotateClockwise(grid: Array<Array<T>>) {
        val n = grid.size

        // Transpose the matrix
        for (i in 0..<n) {
            for (j in i + 1..<n) {
                val temp = grid[i][j]
                grid[i][j] = grid[j][i]
                grid[j][i] = temp
            }
        }

        // Reverse each row
        for (row in grid) {
            var left = 0
            var right = n - 1
            while (left < right) {
                val temp = row[left]
                row[left] = row[right]
                row[right] = temp
                left++
                right--
            }
        }
    }

    fun <T> flipHorizontally(grid: Array<Array<T>>) {
        val totalY = grid.size
        val totalX = grid[0].size
        for (y in 0..<totalY) {
            for (x in 0..<totalX / 2) {
                val tmp = grid[totalX - x - 1][y]
                grid[totalX - x - 1][y] = grid[x][y]
                grid[x][y] = tmp
            }
        }
    }

    fun <T> flipVertically(grid: Array<Array<T>>) {
        val totalY = grid.size
        val totalX = grid[0].size
        for (x in 0..<totalX) {
            for (y in 0..<totalY / 2) {
                val tmp = grid[x][totalY - y - 1]
                grid[x][totalY - y - 1] = grid[x][y]
                grid[x][y] = tmp
            }
        }
    }
}