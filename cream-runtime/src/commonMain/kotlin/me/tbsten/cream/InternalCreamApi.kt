package me.tbsten.cream

/**
 * Marks a declaration that is `public` only for cream.kt's internal use. Using it directly is not
 * recommended, so doing it anyway requires an explicit opt-in.
 *
 * ## Example
 *
 * ```kt
 * @InternalCreamApi
 * public fun internalHelper() { /* ... */ }
 *
 * // Calling it without opting in is a compilation error.
 * @OptIn(InternalCreamApi::class)
 * fun caller() = internalHelper()
 * ```
 */
@Target(
    AnnotationTarget.CLASS,
    AnnotationTarget.FUNCTION,
)
@RequiresOptIn(message = "This API is used internally within cream.kt. Direct use is not recommended.")
public annotation class InternalCreamApi
