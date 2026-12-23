package me.tbsten.cream.ksp.testing.compile

/** Thrown when the jar or directory that contains [className] cannot be located. */
internal class ClasspathRootNotFoundException(
    val className: String,
) : IllegalStateException(
        "The JVM does not tell where $className was loaded from (its codeSource is null). " +
            "The test compilation needs that location as its classpath. " +
            "Run the tests with $className on the class path as a jar or a class directory.",
    )
