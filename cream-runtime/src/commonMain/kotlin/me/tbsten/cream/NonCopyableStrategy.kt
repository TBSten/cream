package me.tbsten.cream

/**
 * Strategy for handling subtypes that cannot delegate to a `copy(...)` function inside
 * `@SealedCopy`-generated code.
 *
 * A subtype is considered "non-copyable" when:
 * - It is an `object` / `data object` (singleton, no copy concept), OR
 * - It is a normal `class` that has no compatible `copy(...)` member function
 *   (and no [SealedCopy.Via] redirect to one).
 *
 * The three strategies differ in **what cream emits for the non-copyable branches**
 * and, for [RETURN_NULL], in the return type of the generated function.
 *
 * ## Example
 *
 * Given:
 *
 * ```kt
 * @SealedCopy(nonCopyableStrategy = <strategy>)
 * sealed interface MyState {
 *   val name: String
 *   data class Loading(override val name: String) : MyState
 *   data object Empty : MyState { override val name = "" }
 *   class Frozen(override val name: String) : MyState
 * }
 * ```
 *
 * See each entry's KDoc for the concrete generated code.
 *
 * @see SealedCopy.nonCopyableStrategy
 */
public enum class NonCopyableStrategy {
    /**
     * Refuse to generate the function. The KSP processor raises an
     * `InvalidCreamUsageException` whose message names the offending subtype(s) and
     * recommends the other strategy values (or `@SealedCopy.Via`).
     *
     * This is the default because silent fallbacks for non-data classes are usually a
     * design mistake the author should see early.
     *
     * ## Generated code
     *
     * Nothing — the build fails at KSP time with a message like:
     *
     * ```text
     * Cannot generate copy() for sealed type 'MyState' because it contains object
     * subtype(s): MyState.Empty. Objects are singletons and have no .copy() to
     * delegate to.
     *
     * Choose one of the following strategies on @SealedCopy:
     *   • @SealedCopy(nonCopyableStrategy = RETURN_AS_IS)
     *   • @SealedCopy(nonCopyableStrategy = RETURN_NULL)
     *   • Make the subtype a 'data class', add a 'copy(...)' member, or
     *     annotate its copy-shaped function with @SealedCopy.Via
     * ```
     */
    ERROR,

    /**
     * Emit `is X -> this` for each non-copyable branch. The original instance is
     * returned unchanged; the parameter updates do not apply to that subtype.
     *
     * Pick this when "no-op for these branches" is the intended semantics — typically
     * because the non-copyable subtype has no per-instance state worth updating
     * (e.g. a `data object` representing an "empty" state).
     *
     * ## Generated code
     *
     * ```kt
     * public fun MyState.copy(
     *   name: String = this.name,
     * ): MyState = when (this) {
     *   is MyState.Loading -> this.copy(name = name)
     *   MyState.Empty -> this
     *   is MyState.Frozen -> this
     * }
     * ```
     */
    RETURN_AS_IS,

    /**
     * Widen the return type to nullable and emit `is X -> null` for each non-copyable
     * branch. Callers must handle the nullable result.
     *
     * Pick this when downstream code should treat the non-copyable branches as a
     * negative outcome (e.g. "I tried to update, but this state can't be updated;
     * decide what to do") rather than silently no-op'ing.
     *
     * ## Generated code
     *
     * ```kt
     * public fun MyState.copy(
     *   name: String = this.name,
     * ): MyState? = when (this) {
     *   is MyState.Loading -> this.copy(name = name)
     *   MyState.Empty -> null
     *   is MyState.Frozen -> null
     * }
     * ```
     */
    RETURN_NULL,
}
