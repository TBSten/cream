package me.tbsten.cream.ksp.core.common

import com.google.devtools.ksp.getVisibility
import com.google.devtools.ksp.isAbstract
import com.google.devtools.ksp.symbol.KSClassDeclaration
import com.google.devtools.ksp.symbol.Modifier
import com.google.devtools.ksp.symbol.Visibility
import me.tbsten.cream.ksp.core.error.InvalidCreamUsageException

/**
 * Why a class declaration cannot be used as the *target* of a generated copy / combine function.
 *
 * cream generates `Target(prop = ...)` to build the target, so a valid target must be a concrete
 * class, annotation class, or object whose primary constructor the generated code can call. `@CopyTo` / `@CopyFrom`
 * additionally accept a sealed type (interface or class), which is not rejected but fans out to its
 * concrete subclasses. The dispatcher ([me.tbsten.cream.ksp.core.copyFun.appendCopyFunction]) decides
 * which rejection applies per [com.google.devtools.ksp.symbol.ClassKind]; this enum is the single
 * source of truth for the reason text so it can be snapshot-tested in isolation.
 *
 * Each constant carries the human-facing [message] / [solution] (`%s` is replaced with the target
 * name); [asException] wraps them in the standard [InvalidCreamUsageException] envelope so the
 * text matches every other cream usage error.
 */
internal enum class CopyTargetRejection(
    val message: String,
    val solution: String,
) {
    ABSTRACT_CLASS(
        message = "Unsupported target abstract class (%s). An abstract class cannot be instantiated.",
        solution = "Specify a concrete (non-abstract) class as the target.",
    ),
    INNER_CLASS(
        message = "Unsupported target inner class (%s). An inner class requires an enclosing instance and cannot be a target.",
        solution = "Make %s a top-level or nested (non-inner) class.",
    ),
    NON_SEALED_INTERFACE(
        message = "Unsupported target interface (%s). It must be a sealed interface.",
        solution = "Please make %s a sealed interface.",
    ),
    ENUM_CLASS(
        message = "Unsupported target enum class (%s). An enum entry cannot be constructed as a target.",
        solution = "Specify a class, object, annotation class, or sealed interface as the target.",
    ),
    PRIVATE_CONSTRUCTOR(
        message = "Unsupported target %s: its primary constructor is private and cannot be called from generated code.",
        solution = "Make the primary constructor of %s public or internal.",
    ),
    PROTECTED_CONSTRUCTOR(
        message = "Unsupported target %s: its primary constructor is protected and cannot be called from generated code.",
        solution = "Make the primary constructor of %s public or internal.",
    ),
    ;

    fun asException(targetFullName: String): InvalidCreamUsageException =
        InvalidCreamUsageException(
            message =
                message.replace(
                    oldValue = "%s",
                    newValue = targetFullName,
                ),
            solution =
                solution.replace(
                    oldValue = "%s",
                    newValue = targetFullName,
                ),
        )
}

/**
 * Returns the [CopyTargetRejection] explaining why this *non-sealed* `class` declaration cannot be
 * a copy / combine target, or `null` when it is usable (a concrete class whose primary constructor
 * is reachable from generated code).
 *
 * A *sealed* class is handled earlier by the dispatcher
 * ([me.tbsten.cream.ksp.core.copyFun.appendCopyFunction]), which fans it out to its concrete
 * subclasses instead of rejecting it, so this function is only reached for non-sealed classes.
 * (A sealed class would otherwise be caught by the `abstract` case below, since `sealed` implies
 * `abstract`.) Checks `abstract`, then `inner`, and finally the primary constructor visibility for
 * an otherwise concrete class. Applies to `ClassKind.CLASS` and `ClassKind.ANNOTATION_CLASS` (an
 * annotation class is never abstract / inner and its primary constructor is public, so it is always
 * accepted as a target); other kinds (interface / enum / object) are routed by the dispatcher.
 */
internal fun KSClassDeclaration.concreteClassRejection(): CopyTargetRejection? =
    when {
        isAbstract() -> CopyTargetRejection.ABSTRACT_CLASS
        modifiers.contains(Modifier.INNER) -> CopyTargetRejection.INNER_CLASS
        else -> constructorRejection()
    }

/** Reject classes whose primary constructor cannot be invoked from generated (external) code. */
private fun KSClassDeclaration.constructorRejection(): CopyTargetRejection? =
    when (primaryConstructor?.getVisibility()) {
        Visibility.PRIVATE -> CopyTargetRejection.PRIVATE_CONSTRUCTOR
        Visibility.PROTECTED -> CopyTargetRejection.PROTECTED_CONSTRUCTOR
        Visibility.PUBLIC,
        Visibility.INTERNAL,
        Visibility.JAVA_PACKAGE,
        Visibility.LOCAL,
        null,
        -> null
    }
