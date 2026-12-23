package me.tbsten.cream.ksp.testing.generator.clazz

import com.squareup.kotlinpoet.ANY
import com.squareup.kotlinpoet.ARRAY
import com.squareup.kotlinpoet.BOOLEAN
import com.squareup.kotlinpoet.BOOLEAN_ARRAY
import com.squareup.kotlinpoet.BYTE
import com.squareup.kotlinpoet.BYTE_ARRAY
import com.squareup.kotlinpoet.CHAR
import com.squareup.kotlinpoet.CHAR_ARRAY
import com.squareup.kotlinpoet.CHAR_SEQUENCE
import com.squareup.kotlinpoet.COLLECTION
import com.squareup.kotlinpoet.COMPARABLE
import com.squareup.kotlinpoet.ClassName
import com.squareup.kotlinpoet.DOUBLE
import com.squareup.kotlinpoet.DOUBLE_ARRAY
import com.squareup.kotlinpoet.FLOAT
import com.squareup.kotlinpoet.INT
import com.squareup.kotlinpoet.INT_ARRAY
import com.squareup.kotlinpoet.ITERABLE
import com.squareup.kotlinpoet.LIST
import com.squareup.kotlinpoet.LONG
import com.squareup.kotlinpoet.LONG_ARRAY
import com.squareup.kotlinpoet.LambdaTypeName
import com.squareup.kotlinpoet.MAP
import com.squareup.kotlinpoet.MUTABLE_LIST
import com.squareup.kotlinpoet.MUTABLE_MAP
import com.squareup.kotlinpoet.NUMBER
import com.squareup.kotlinpoet.ParameterSpec
import com.squareup.kotlinpoet.ParameterizedTypeName.Companion.parameterizedBy
import com.squareup.kotlinpoet.PropertySpec
import com.squareup.kotlinpoet.SET
import com.squareup.kotlinpoet.SHORT
import com.squareup.kotlinpoet.SHORT_ARRAY
import com.squareup.kotlinpoet.STAR
import com.squareup.kotlinpoet.STRING
import com.squareup.kotlinpoet.TypeName
import com.squareup.kotlinpoet.UNIT
import com.squareup.kotlinpoet.U_BYTE
import com.squareup.kotlinpoet.U_INT
import com.squareup.kotlinpoet.U_LONG
import com.squareup.kotlinpoet.U_SHORT
import com.squareup.kotlinpoet.WildcardTypeName
import io.kotest.property.Arb
import io.kotest.property.arbitrary.list
import io.kotest.property.arbitrary.map
import me.tbsten.cream.ksp.testing.generator.Generator
import me.tbsten.cream.ksp.testing.generator.GeneratorBuilder
import me.tbsten.cream.ksp.testing.generator.generator

// 参考: https://kotlinlang.org/docs/types-overview.html 周辺。
// TODO(#127): エスケープが要る名前（backtick / 非 ASCII）や source↔target の関係（マッチ/リネーム等）は別途。

/**
 * A generator of common property lists (analogous to the class-name generators), used as the default
 * for the `properties` argument of the builders.
 *
 * Representative values are deterministic property sets grouped by type category covering the main
 * shapes of the Kotlin type system (primitives, unsigned, special, collections incl. arrays, generics
 * incl. variance / star projections / nesting, nullables, function types). The [Arb] yields
 * random-length lists with index-based names. Extra cases can be contributed via [builder].
 */
internal fun Generator.Companion.properties(
    builder: GeneratorBuilder<List<PropertySpec>>.() -> Unit = { /* The categories below are enough for most callers. */ },
): Generator<List<PropertySpec>> =
    generator {
        builder()
        "Primitive and basic types" case
            propertiesOf(
                mapOf(
                    "int" to INT,
                    "long" to LONG,
                    "float" to FLOAT,
                    "double" to DOUBLE,
                    "boolean" to BOOLEAN,
                    "str" to STRING,
                    "byte" to BYTE,
                    "short" to SHORT,
                    "char" to CHAR,
                ),
            )
        "Unsigned and special types" case
            propertiesOf(
                mapOf(
                    "uint" to U_INT,
                    "ulong" to U_LONG,
                    "ubyte" to U_BYTE,
                    "ushort" to U_SHORT,
                    "any" to ANY,
                    "anyNullable" to ANY.copy(nullable = true),
                    "unit" to UNIT,
                    "number" to NUMBER,
                    "charSeq" to CHAR_SEQUENCE,
                ),
            )
        "Collection types" case
            propertiesOf(
                mapOf(
                    "list" to LIST.parameterizedBy(STRING),
                    "ids" to SET.parameterizedBy(INT),
                    "map" to
                        MAP.parameterizedBy(
                            STRING,
                            INT,
                        ),
                    "collection" to COLLECTION.parameterizedBy(STRING),
                    "iterable" to ITERABLE.parameterizedBy(INT),
                    "mutableList" to MUTABLE_LIST.parameterizedBy(STRING),
                    "mutableMap" to
                        MUTABLE_MAP.parameterizedBy(
                            STRING,
                            INT,
                        ),
                    "stringArray" to ARRAY.parameterizedBy(STRING),
                    "intArray" to INT_ARRAY,
                    "longArray" to LONG_ARRAY,
                    "byteArray" to BYTE_ARRAY,
                    "shortArray" to SHORT_ARRAY,
                    "charArray" to CHAR_ARRAY,
                    "booleanArray" to BOOLEAN_ARRAY,
                    "doubleArray" to DOUBLE_ARRAY,
                ),
            )
        "Generic types" case
            propertiesOf(
                mapOf(
                    "pair" to
                        ClassName(
                            "kotlin",
                            "Pair",
                        ).parameterizedBy(
                            STRING,
                            INT,
                        ),
                    "outList" to LIST.parameterizedBy(WildcardTypeName.producerOf(CHAR_SEQUENCE)),
                    "outArray" to ARRAY.parameterizedBy(WildcardTypeName.producerOf(ANY)),
                    "inArray" to ARRAY.parameterizedBy(WildcardTypeName.consumerOf(STRING)),
                    "inComparable" to COMPARABLE.parameterizedBy(WildcardTypeName.consumerOf(INT)),
                    "starList" to LIST.parameterizedBy(STAR),
                    "starMap" to
                        MAP.parameterizedBy(
                            STAR,
                            STAR,
                        ),
                    "nestedList" to LIST.parameterizedBy(LIST.parameterizedBy(STRING)),
                    "mapToList" to
                        MAP.parameterizedBy(
                            STRING,
                            LIST.parameterizedBy(INT),
                        ),
                ),
            )
        "Nullable types" case
            propertiesOf(
                mapOf(
                    "nullableInt" to INT.copy(nullable = true),
                    "nullableStr" to STRING.copy(nullable = true),
                    "nullableStringList" to LIST.parameterizedBy(STRING).copy(nullable = true),
                    "nullableElemList" to LIST.parameterizedBy(STRING.copy(nullable = true)),
                    "nullableValueMap" to
                        MAP.parameterizedBy(
                            STRING,
                            INT.copy(nullable = true),
                        ),
                ),
            )
        "Function types" case
            propertiesOf(
                mapOf(
                    "action" to LambdaTypeName.get(returnType = UNIT),
                    "mapper" to
                        LambdaTypeName.get(
                            parameters = listOf(ParameterSpec.unnamed(INT)),
                            returnType = STRING,
                        ),
                    "biPredicate" to
                        LambdaTypeName.get(
                            parameters =
                                listOf(
                                    ParameterSpec.unnamed(INT),
                                    ParameterSpec.unnamed(STRING),
                                ),
                            returnType = BOOLEAN,
                        ),
                    "receiverFn" to
                        LambdaTypeName.get(
                            receiver = STRING,
                            returnType = INT,
                        ),
                    "suspendFn" to LambdaTypeName.get(returnType = UNIT).copy(suspending = true),
                    "nullableFn" to
                        LambdaTypeName
                            .get(
                                parameters = listOf(ParameterSpec.unnamed(INT)),
                                returnType = STRING,
                            ).copy(nullable = true),
                ),
            )

        Arb
            .list(
                gen = basicType().arb(),
                range = 0..3,
            ).map { types -> propertiesOf(types.withIndex().associate { (index, type) -> "prop$index" to type }) }
    }

/** Builds one property per entry, in the order [typesByName] lists them. */
internal fun propertiesOf(typesByName: Map<String, TypeName>): List<PropertySpec> =
    typesByName.map { (name, type) ->
        PropertySpec
            .builder(
                name = name,
                type = type,
            ).build()
    }
