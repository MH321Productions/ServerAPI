package de._321productions.pixelgames.util.collection

import kotlin.math.min

/**
 * Split the list in pages and return a sublist containing a single page.
 *
 * @param page The page to extract
 * @param entriesPerPage The page size
 *
 * @return The sublist containing the page or an empty list on three conditions:
 *
 * 1. `page < 0`
 * 2. `entriesPerPage <= 0`
 * 3. This list is empty
 *
 * @author 321Productions
 */
fun <T> List<T>.paginate(page: Int, entriesPerPage: Int): List<T> {
    if (entriesPerPage <= 0 || page < 0 || isEmpty()) return listOf()

    val startIndex = min(page * entriesPerPage, size - 1)
    val endIndex = min((page + 1) * entriesPerPage, size)
    if (endIndex == startIndex) return listOf()

    return subList(startIndex, endIndex)
}

/**
 * Calculates the number of pages this list can be split into
 *
 * @param entriesPerPage The page size
 *
 * @return The number of pages
 * @author 321Productions
 */
fun <T> List<T>.getPageCount(entriesPerPage: Int): Int {
    val num = size
    val count = num / entriesPerPage
    return if (num % entriesPerPage == 0) count else count + 1
}