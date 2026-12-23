package me.tbsten.cream.ksp.testing.kotlincodelikestring

import kotlin.reflect.jvm.jvmName

internal val Any.underPackageClassName: String
    get() =
        this::class
            .qualifiedName
            ?.replace(
                oldValue = "${this.javaClass.`package`?.name}.",
                newValue = "",
            )
            ?: this::class.simpleName
            ?: this::class.jvmName
