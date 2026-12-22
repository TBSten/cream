package me.tbsten.cream.ksp.util.ksp

import com.google.devtools.ksp.symbol.KSDeclaration
import com.google.devtools.ksp.symbol.KSFile
import com.google.devtools.ksp.symbol.KSTypeArgument
import com.google.devtools.ksp.symbol.KSTypeReference
import com.google.devtools.ksp.symbol.KSValueParameter

/**
 * The file this declaration is written in.
 *
 * @throws KspSymbolInformationMissingException when it comes from a compiled library, which has no source file.
 */
internal fun KSDeclaration.containingFileOrThrow(): KSFile =
    containingFile
        ?: throw KspSymbolInformationMissingException(
            symbol = this,
            missingInformation = "containing file",
        )

/**
 * The fully qualified name of this declaration.
 *
 * @throws KspSymbolInformationMissingException when it has none, as a local declaration does.
 */
internal fun KSDeclaration.qualifiedNameTextOrThrow(): String =
    qualifiedName?.asString()
        ?: throw KspSymbolInformationMissingException(
            symbol = this,
            missingInformation = "qualified name",
        )

/**
 * The name of this parameter.
 *
 * @throws KspSymbolInformationMissingException when it has none. Only the parameters of a function type can be unnamed.
 */
internal fun KSValueParameter.nameTextOrThrow(): String =
    name?.asString()
        ?: throw KspSymbolInformationMissingException(
            symbol = this,
            missingInformation = "name",
        )

/**
 * The type passed as this type argument.
 *
 * @throws KspSymbolInformationMissingException when it has none, as a star projection does.
 */
internal fun KSTypeArgument.typeOrThrow(): KSTypeReference =
    type
        ?: throw KspSymbolInformationMissingException(
            symbol = this,
            missingInformation = "type",
        )
