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
// TODO(#127): エスケープが要る名前（backtick / 非ASCII）や source↔target の関係（マッチ/リネーム等）は別途。

/**
 * A generator of common property lists (analogous to the class-name generators), used as the default
 * for the `properties` argument of the builders.
 *
 * Representative values are deterministic property sets grouped by type category covering the main
 * shapes of the Kotlin type system (primitives, unsigned, special, collections incl. arrays, generics
 * incl. variance / star projections / nesting, nullables, function types). The [Arb] yields
 * random-length lists with index-based names. Extra cases can be contributed via [builder].
 */
internal fun Generator.Companion.properties(builder: GeneratorBuilder<List<PropertySpec>>.() -> Unit = {}): Generator<List<PropertySpec>> =
    generator {
        builder()
        "Primitive and basic types" case
            listOf(
                propertyOf(
                    name = "int",
                    type = INT,
                ),
                propertyOf(
                    name = "long",
                    type = LONG,
                ),
                propertyOf(
                    name = "float",
                    type = FLOAT,
                ),
                propertyOf(
                    name = "double",
                    type = DOUBLE,
                ),
                propertyOf(
                    name = "boolean",
                    type = BOOLEAN,
                ),
                propertyOf(
                    name = "str",
                    type = STRING,
                ),
                propertyOf(
                    name = "byte",
                    type = BYTE,
                ),
                propertyOf(
                    name = "short",
                    type = SHORT,
                ),
                propertyOf(
                    name = "char",
                    type = CHAR,
                ),
            )
        "Unsigned and special types" case
            listOf(
                propertyOf(
                    name = "uint",
                    type = U_INT,
                ),
                propertyOf(
                    name = "ulong",
                    type = U_LONG,
                ),
                propertyOf(
                    name = "ubyte",
                    type = U_BYTE,
                ),
                propertyOf(
                    name = "ushort",
                    type = U_SHORT,
                ),
                propertyOf(
                    name = "any",
                    type = ANY,
                ),
                propertyOf(
                    name = "anyNullable",
                    type = ANY.copy(nullable = true),
                ),
                propertyOf(
                    name = "unit",
                    type = UNIT,
                ),
                propertyOf(
                    name = "number",
                    type = NUMBER,
                ),
                propertyOf(
                    name = "charSeq",
                    type = CHAR_SEQUENCE,
                ),
            )
        "Collection types" case
            listOf(
                propertyOf(
                    name = "list",
                    type = LIST.parameterizedBy(STRING),
                ),
                propertyOf(
                    name = "ids",
                    type = SET.parameterizedBy(INT),
                ),
                propertyOf(
                    name = "map",
                    type =
                        MAP.parameterizedBy(
                            STRING,
                            INT,
                        ),
                ),
                propertyOf(
                    name = "collection",
                    type = COLLECTION.parameterizedBy(STRING),
                ),
                propertyOf(
                    name = "iterable",
                    type = ITERABLE.parameterizedBy(INT),
                ),
                propertyOf(
                    name = "mutableList",
                    type = MUTABLE_LIST.parameterizedBy(STRING),
                ),
                propertyOf(
                    name = "mutableMap",
                    type =
                        MUTABLE_MAP.parameterizedBy(
                            STRING,
                            INT,
                        ),
                ),
                propertyOf(
                    name = "stringArray",
                    type = ARRAY.parameterizedBy(STRING),
                ),
                propertyOf(
                    name = "intArray",
                    type = INT_ARRAY,
                ),
                propertyOf(
                    name = "longArray",
                    type = LONG_ARRAY,
                ),
                propertyOf(
                    name = "byteArray",
                    type = BYTE_ARRAY,
                ),
                propertyOf(
                    name = "shortArray",
                    type = SHORT_ARRAY,
                ),
                propertyOf(
                    name = "charArray",
                    type = CHAR_ARRAY,
                ),
                propertyOf(
                    name = "booleanArray",
                    type = BOOLEAN_ARRAY,
                ),
                propertyOf(
                    name = "doubleArray",
                    type = DOUBLE_ARRAY,
                ),
            )
        "Generic types" case
            listOf(
                propertyOf(
                    name = "pair",
                    type =
                        ClassName(
                            "kotlin",
                            "Pair",
                        ).parameterizedBy(
                            STRING,
                            INT,
                        ),
                ),
                propertyOf(
                    name = "outList",
                    type = LIST.parameterizedBy(WildcardTypeName.producerOf(CHAR_SEQUENCE)),
                ),
                propertyOf(
                    name = "outArray",
                    type = ARRAY.parameterizedBy(WildcardTypeName.producerOf(ANY)),
                ),
                propertyOf(
                    name = "inArray",
                    type = ARRAY.parameterizedBy(WildcardTypeName.consumerOf(STRING)),
                ),
                propertyOf(
                    name = "inComparable",
                    type = COMPARABLE.parameterizedBy(WildcardTypeName.consumerOf(INT)),
                ),
                propertyOf(
                    name = "starList",
                    type = LIST.parameterizedBy(STAR),
                ),
                propertyOf(
                    name = "starMap",
                    type =
                        MAP.parameterizedBy(
                            STAR,
                            STAR,
                        ),
                ),
                propertyOf(
                    name = "nestedList",
                    type = LIST.parameterizedBy(LIST.parameterizedBy(STRING)),
                ),
                propertyOf(
                    name = "mapToList",
                    type =
                        MAP.parameterizedBy(
                            STRING,
                            LIST.parameterizedBy(INT),
                        ),
                ),
            )
        "Nullable types" case
            listOf(
                propertyOf(
                    name = "nullableInt",
                    type = INT.copy(nullable = true),
                ),
                propertyOf(
                    name = "nullableStr",
                    type = STRING.copy(nullable = true),
                ),
                propertyOf(
                    name = "nullableStringList",
                    type = LIST.parameterizedBy(STRING).copy(nullable = true),
                ),
                propertyOf(
                    name = "nullableElemList",
                    type = LIST.parameterizedBy(STRING.copy(nullable = true)),
                ),
                propertyOf(
                    name = "nullableValueMap",
                    type =
                        MAP.parameterizedBy(
                            STRING,
                            INT.copy(nullable = true),
                        ),
                ),
            )
        "Function types" case
            listOf(
                propertyOf(
                    name = "action",
                    type = LambdaTypeName.get(returnType = UNIT),
                ),
                propertyOf(
                    name = "mapper",
                    type =
                        LambdaTypeName.get(
                            parameters = listOf(ParameterSpec.unnamed(INT)),
                            returnType = STRING,
                        ),
                ),
                propertyOf(
                    name = "biPredicate",
                    type =
                        LambdaTypeName.get(
                            parameters =
                                listOf(
                                    ParameterSpec.unnamed(INT),
                                    ParameterSpec.unnamed(STRING),
                                ),
                            returnType = BOOLEAN,
                        ),
                ),
                propertyOf(
                    name = "receiverFn",
                    type =
                        LambdaTypeName.get(
                            receiver = STRING,
                            returnType = INT,
                        ),
                ),
                propertyOf(
                    name = "suspendFn",
                    type = LambdaTypeName.get(returnType = UNIT).copy(suspending = true),
                ),
                propertyOf(
                    name = "nullableFn",
                    type =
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
            ).map { types ->
                types.mapIndexed { index, type ->
                    propertyOf(
                        name = "prop$index",
                        type = type,
                    )
                }
            }
    }

private fun propertyOf(
    name: String,
    type: TypeName,
): PropertySpec =
    PropertySpec
        .builder(
            name,
            type,
        ).build()
