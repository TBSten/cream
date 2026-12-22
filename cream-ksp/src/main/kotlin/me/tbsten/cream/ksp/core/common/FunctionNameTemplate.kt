package me.tbsten.cream.ksp.core.common

import me.tbsten.cream.CopyTargetFullName
import me.tbsten.cream.CopyTargetInnerName
import me.tbsten.cream.CopyTargetSimpleName
import me.tbsten.cream.CopyTargetUnderPackage
import me.tbsten.cream.DefaultCopyFunctionName
import me.tbsten.cream.copy_target_full_name
import me.tbsten.cream.copy_target_inner_name
import me.tbsten.cream.copy_target_simple_name
import me.tbsten.cream.copy_target_under_package
import me.tbsten.cream.ksp.options.ClassDeclarationInfo
import me.tbsten.cream.ksp.options.CopyFunNamingStrategy
import me.tbsten.cream.ksp.options.CreamOptions

/**
 * Expand every cream naming token (see `CopyFunctionNameToken.kt`) embedded in [template]
 * for a single generated function, producing its final name.
 *
 * [DefaultCopyFunctionName] expands to [defaultName] — by default cream's derived name (via
 * [copyFunctionName], project-option aware). Callers whose default is not the derived name
 * (e.g. `@SealedCopy`, whose default is `"copy"`) pass [defaultName] explicitly. The
 * `CopyTarget*` tokens render [target] with a fixed Pascal/snake strategy, independent of
 * `copyFunNamingStrategy` / `escapeDot`. A [template] with no token is returned verbatim.
 *
 * cream does not validate that the result is a legal Kotlin function name: an invalid name
 * (a keyword, illegal characters, …) simply fails to compile at the use site, and encoding
 * Kotlin's identifier rules here would only become a maintenance burden as they change.
 */
internal fun resolveFunNameTemplate(
    template: String,
    source: ClassDeclarationInfo,
    target: ClassDeclarationInfo,
    options: CreamOptions,
    defaultName: String =
        copyFunctionName(
            source = source,
            target = target,
            options = options,
        ).toString(),
): String {
    val withDefaultName =
        template.replace(
            oldValue = DefaultCopyFunctionName,
            newValue = defaultName,
        )
    return copyTargetTokenExpanders.entries.fold(withDefaultName) { result, (placeholder, expand) ->
        result.replace(
            oldValue = placeholder,
            newValue =
                expand(
                    source,
                    target,
                ),
        )
    }
}

/**
 * Whether [template] embeds at least one cream naming token. Used to guard against a
 * plain-literal `funName` on an annotation that generates more than one function (which
 * would emit duplicate names).
 */
internal fun containsAnyCopyFunNameToken(template: String): Boolean = (copyTargetTokenExpanders.keys + DefaultCopyFunctionName).any { token -> token in template }

private typealias CopyTargetTokenExpander = (source: ClassDeclarationInfo, target: ClassDeclarationInfo) -> String

/** Renders the name [strategy] gives as `UiStateSuccess`. */
private fun pascalCase(strategy: CopyFunNamingStrategy): CopyTargetTokenExpander =
    { source, target ->
        strategy
            .funName(
                source,
                target,
            ).split(".")
            .joinToString("") { segment -> segment.replaceFirstChar { it.uppercase() } }
    }

/** Renders the name [strategy] gives as `uistate_success`. */
private fun snakeCase(strategy: CopyFunNamingStrategy): CopyTargetTokenExpander =
    { source, target ->
        strategy
            .funName(
                source,
                target,
            ).split(".")
            .joinToString("_") { it.lowercase() }
    }

/**
 * `CopyTarget*` placeholder -> expansion. Each reuses a fixed [CopyFunNamingStrategy] for the
 * raw name and renders it Pascal/snake here, deliberately ignoring the project's
 * strategy/escape options. [DefaultCopyFunctionName] is handled separately in
 * [resolveFunNameTemplate] because its expansion is supplied by the caller.
 */
private val copyTargetTokenExpanders: Map<String, CopyTargetTokenExpander> =
    mapOf(
        CopyTargetSimpleName to pascalCase(CopyFunNamingStrategy.`simple-name`),
        copy_target_simple_name to snakeCase(CopyFunNamingStrategy.`simple-name`),
        CopyTargetUnderPackage to pascalCase(CopyFunNamingStrategy.`under-package`),
        copy_target_under_package to snakeCase(CopyFunNamingStrategy.`under-package`),
        CopyTargetInnerName to pascalCase(CopyFunNamingStrategy.`inner-name`),
        copy_target_inner_name to snakeCase(CopyFunNamingStrategy.`inner-name`),
        CopyTargetFullName to pascalCase(CopyFunNamingStrategy.`full-name`),
        copy_target_full_name to snakeCase(CopyFunNamingStrategy.`full-name`),
    )
