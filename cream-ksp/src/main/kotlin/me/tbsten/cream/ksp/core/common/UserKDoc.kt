package me.tbsten.cream.ksp.core.common

/** The KDoc the user asked cream to put on a generated function (the `kdoc` annotation argument). */
internal data class UserKDoc(
    val description: String,
    val examples: List<String>,
)
