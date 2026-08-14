package dev.hush.launcher.domain

fun <T> List<T>.move(index: Int, delta: Int): List<T> {
    val target = index + delta
    if (index !in indices || target !in indices) return this
    val result = toMutableList()
    val tmp = result[index]
    result[index] = result[target]
    result[target] = tmp
    return result
}
