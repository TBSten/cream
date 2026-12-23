package me.tbsten.cream.ksp.testing.generator.util

/** Thrown when [union] is asked to union nothing. */
internal class UnionWithoutGeneratorException :
    IllegalArgumentException(
        "union received no generator. " +
            "There is no value it could yield, so the test using it would check nothing. " +
            "Pass at least one generator (for typeSpec, at least one TypeKind).",
    )
