package me.tbsten.cream.ksp.testing.generator.clazz

import com.squareup.kotlinpoet.CHAR_SEQUENCE
import com.squareup.kotlinpoet.COMPARABLE
import com.squareup.kotlinpoet.LIST
import com.squareup.kotlinpoet.LambdaTypeName
import com.squareup.kotlinpoet.MAP
import com.squareup.kotlinpoet.ParameterSpec
import com.squareup.kotlinpoet.ParameterizedTypeName.Companion.parameterizedBy
import com.squareup.kotlinpoet.PropertySpec
import com.squareup.kotlinpoet.TypeVariableName
import io.kotest.property.Arb
import io.kotest.property.arbitrary.constant
import me.tbsten.cream.ksp.testing.generator.Generator
import me.tbsten.cream.ksp.testing.generator.GeneratorBuilder
import me.tbsten.cream.ksp.testing.generator.generator

/**
 * A generator of property lists that reference type variables (`T`, `K`/`V`, …), so a class or
 * interface built from them becomes generic (its type parameters are derived from the member types
 * via [addDerivedTypeVariables]). Extra cases can be contributed via [builder], mirroring
 * [Generator.properties].
 */
internal fun Generator.Companion.typeParameters(
    builder: GeneratorBuilder<List<PropertySpec>>.() -> Unit = { /* The cases below are enough for most callers. */ },
): Generator<List<PropertySpec>> =
    generator {
        builder()
        val t = TypeVariableName("T")
        "Single type parameter" case
            propertiesOf(
                mapOf(
                    "single" to t,
                    "items" to LIST.parameterizedBy(t),
                    "produce" to LambdaTypeName.get(returnType = t),
                ),
            )
        val k = TypeVariableName("K")
        val v = TypeVariableName("V")
        "Two type parameters" case
            propertiesOf(
                mapOf(
                    "key" to k,
                    "mapped" to v,
                    "pairs" to
                        MAP.parameterizedBy(
                            k,
                            v,
                        ),
                    "convert" to
                        LambdaTypeName.get(
                            parameters = listOf(ParameterSpec.unnamed(k)),
                            returnType = v,
                        ),
                ),
            )
        val boundedT =
            TypeVariableName(
                name = "T",
                COMPARABLE.parameterizedBy(TypeVariableName("T")),
                CHAR_SEQUENCE,
            )
        "Multiple bounds" case
            propertiesOf(
                mapOf(
                    "current" to boundedT,
                    "currentItems" to LIST.parameterizedBy(boundedT),
                ),
            )

        Arb.constant(
            propertiesOf(
                mapOf(
                    "single" to t,
                    "items" to LIST.parameterizedBy(t),
                ),
            ),
        )
    }
