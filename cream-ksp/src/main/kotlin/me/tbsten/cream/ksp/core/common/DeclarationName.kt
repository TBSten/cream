package me.tbsten.cream.ksp.core.common

import com.google.devtools.ksp.symbol.KSDeclaration
import com.google.devtools.ksp.symbol.KSValueParameter
import me.tbsten.cream.ksp.core.error.UnknownCreamException
import kotlin.reflect.KClass

internal val KSDeclaration.fullName: String
    get() =
        qualifiedName?.asString()
            ?: throw UnknownCreamException("qualifiedName is null")

internal val KSDeclaration.underPackageName: String
    get() = fullName.replace("${packageName.asString()}.", "")

internal val KClass<*>.fullName: String
    get() =
        qualifiedName
            ?: throw UnknownCreamException("qualifiedName is null")

/**
 * Simple name of this class. Only anonymous / local classes lack one, which cream never passes in,
 * so a missing name is a cream bug rather than a user mistake.
 */
internal val KClass<*>.simpleNameOrThrow: String
    get() =
        simpleName
            ?: throw UnknownCreamException("simpleName of $this is null")

/**
 * Name of this constructor parameter. KSP leaves it null only for parameters that cannot appear in
 * a primary constructor (e.g. a setter's implicit `value`), so a missing name is a cream bug.
 */
internal val KSValueParameter.nameOrThrow: String
    get() =
        name?.asString()
            ?: throw UnknownCreamException("name of the constructor parameter $this is null")
