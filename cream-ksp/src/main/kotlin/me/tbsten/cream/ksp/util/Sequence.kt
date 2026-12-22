package me.tbsten.cream.ksp.util

internal fun <T> Sequence<T>.isCountMoreThan(
    count: Int,
    include: Boolean,
): Boolean {
    if (count < 0) return true // 負の数よりは常に多い
    val threshold = if (include) count else count + 1
    var currentCount = 0
    for (e in this) {
        currentCount++
        if (threshold <= currentCount) return true
    }
    return false
}
