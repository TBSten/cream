package me.tbsten.cream.ksp.core.parentOptional

import com.google.devtools.ksp.processing.KSPLogger
import com.google.devtools.ksp.symbol.KSClassDeclaration
import me.tbsten.cream.ksp.core.common.fullName
import me.tbsten.cream.ksp.core.common.reportCreamError
import me.tbsten.cream.ksp.core.error.InvalidCreamUsageException

context(logger: KSPLogger)
internal fun ParentOptionalAccessorSpec.reportDuplicatedChild(
    annotationName: String,
    duplicatedChildEntries: List<ParentOptionalEntry>,
) {
    val lastDuplicate = duplicatedChildEntries.lastOrNull() ?: return
    val propertyNames = duplicatedChildEntries.joinToString(", ") { it.property.simpleName.asString() }
    logger.reportCreamError(
        exception =
            InvalidCreamUsageException(
                message =
                    "@$annotationName accessor \"${parent.fullName}.$accessorName\" merges " +
                        "multiple properties of the same child ${lastDuplicate.child.fullName} " +
                        "($propertyNames).",
                solution = "Give each property a distinct accessor name via @ParentOptional(propertyName = ...).",
            ),
        ksNode = lastDuplicate.property,
    )
}

context(logger: KSPLogger)
internal fun ParentOptionalAccessorSpec.reportMismatchedTypes(
    annotationName: String,
    canonicalTypeTexts: List<String>,
    mismatchedEntry: ParentOptionalEntry,
) {
    val propertyTypes =
        entries.zip(canonicalTypeTexts).joinToString(", ") { (entry, typeText) ->
            "${entry.child.fullName}.${entry.property.simpleName.asString()}: $typeText"
        }
    logger.reportCreamError(
        exception =
            InvalidCreamUsageException(
                message =
                    "@$annotationName accessor \"${parent.fullName}.$accessorName\" merges properties " +
                        "with mismatched types: $propertyTypes.",
                solution =
                    "Align the property types, or give each property a distinct accessor name " +
                        "via @ParentOptional(propertyName = ...).",
            ),
        ksNode = mismatchedEntry.property,
    )
}

context(logger: KSPLogger)
internal fun ParentOptionalAccessorSpec.reportParentMemberConflict(
    annotationName: String,
    representative: ParentOptionalEntry,
) {
    logger.reportCreamError(
        exception =
            InvalidCreamUsageException(
                message =
                    "@$annotationName cannot generate accessor \"$accessorName\" on ${parent.fullName}: " +
                        "a member property with the same name is already visible on ${parent.fullName}, " +
                        "and a member always wins over the generated extension.",
                solution =
                    "Rename the generated accessor via @ParentOptional(propertyName = ...), " +
                        "or remove/rename the member property on ${parent.fullName}.",
            ),
        ksNode = representative.property,
    )
}

context(logger: KSPLogger)
internal fun ParentOptionalEntry.reportUnpinnedTypeParameters(
    parent: KSClassDeclaration,
    unpinnedNames: List<String>,
    annotationName: String,
) {
    logger.reportCreamError(
        exception =
            InvalidCreamUsageException(
                message =
                    "@$annotationName property ${child.fullName}.${property.simpleName.asString()} references " +
                        "type parameter(s) ${unpinnedNames.joinToString(", ")} that are not pinned " +
                        "by the sealed parent ${parent.fullName}, so its type cannot be expressed on the " +
                        "parent receiver.",
                solution =
                    "Remove the annotation from this property, or pin the type parameter on " +
                        "${parent.fullName} (e.g. `Child<T> : Parent<T>`).",
            ),
        ksNode = property,
    )
}
