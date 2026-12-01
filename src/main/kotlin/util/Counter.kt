package util

class Counter<K> {
    private val data = mutableMapOf<K, Int>()

    fun count(key: K) {
        data[key] = data.getOrDefault(key, 0) + 1
    }

    fun getGreatestCountKey(): K = data.maxBy { it.value }.key

    fun getLeastCountKey(): K = data.minBy { it.value }.key

    fun getGreatestCountKeys(n: Int): List<K> {
        return data.entries.sortedByDescending { it.value }.take(n).map { it.key }
    }

    fun getLeastCountKeys(n: Int): List<K> {
        return data.entries.sortedBy { it.value }.take(n).map { it.key }
    }
}