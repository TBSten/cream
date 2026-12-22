package me.tbsten.cream.ksp.testing.smoke

import com.squareup.kotlinpoet.CHAR_SEQUENCE
import com.squareup.kotlinpoet.COMPARABLE
import com.squareup.kotlinpoet.FunSpec
import com.squareup.kotlinpoet.KModifier
import com.squareup.kotlinpoet.ParameterizedTypeName.Companion.parameterizedBy
import com.squareup.kotlinpoet.STRING
import com.squareup.kotlinpoet.TypeName
import com.squareup.kotlinpoet.TypeVariableName
import io.kotest.core.spec.style.FreeSpec
import io.kotest.matchers.shouldBe
import io.kotest.matchers.string.shouldContain
import io.kotest.property.arbitrary.take
import me.tbsten.cream.ksp.testing.generator.Generator
import me.tbsten.cream.ksp.testing.generator.clazz.TypeKind
import me.tbsten.cream.ksp.testing.generator.clazz.asPrimaryConstructor
import me.tbsten.cream.ksp.testing.generator.clazz.basicType
import me.tbsten.cream.ksp.testing.generator.clazz.classSpec
import me.tbsten.cream.ksp.testing.generator.clazz.dataClassSpec
import me.tbsten.cream.ksp.testing.generator.clazz.enumSpec
import me.tbsten.cream.ksp.testing.generator.clazz.function
import me.tbsten.cream.ksp.testing.generator.clazz.objectSpec
import me.tbsten.cream.ksp.testing.generator.clazz.properties
import me.tbsten.cream.ksp.testing.generator.clazz.property
import me.tbsten.cream.ksp.testing.generator.clazz.toKotlinSource
import me.tbsten.cream.ksp.testing.generator.clazz.toSource
import me.tbsten.cream.ksp.testing.generator.clazz.typeSpec
import me.tbsten.cream.ksp.testing.generator.util.combineToList
import me.tbsten.cream.ksp.testing.generator.util.constant
import me.tbsten.cream.ksp.testing.generator.util.joinLabels

/**
 * Smoke test for the KotlinPoet-backed code generators in `testing/generator/clazz/`. Verifies the
 * deterministic [Generator.representativeValues] side renders compilable-looking Kotlin and that the
 * [Generator.arb] side is usable.
 */
internal class ClazzGeneratorSmokeTest :
    FreeSpec(
        {
            "basicType の代表値は、単体でコンパイルできる組み込みの型だけになる" {
                val labels =
                    Generator
                        .basicType()
                        .representativeValues()
                        .map { it.label }
                        .toList()
                labels shouldBe
                    listOf(
                        "String",
                        "Int",
                        "Boolean",
                        "String?",
                        "List<String>",
                    )
            }

            "properties の代表値は、型の分類ごとのプロパティ一覧になる" {
                val labels =
                    Generator
                        .properties()
                        .representativeValues()
                        .map { it.label }
                        .toList()
                labels shouldBe
                    listOf(
                        "Primitive and basic types",
                        "Unsigned and special types",
                        "Collection types",
                        "Generic types",
                        "Nullable types",
                        "Function types",
                    )
                Generator
                    .properties()
                    .representativeValues()
                    .first()
                    .value
                    .map { it.name } shouldBe
                    listOf(
                        "int",
                        "long",
                        "float",
                        "double",
                        "boolean",
                        "str",
                        "byte",
                        "short",
                        "char",
                    )
            }

            "dataClassSpec に name だけを渡したとき、既定のプロパティ一覧ごとに data class が作られる" {
                val sources =
                    Generator
                        .dataClassSpec(name = Generator.constant("Sample"))
                        .toSource()
                        .representativeValues()
                        .map { it.value }
                        .toList()

                sources.size shouldBe 6 // properties() representative count
                val first = sources.first()
                first shouldContain "data class Sample"
                first shouldContain "int: Int"
                first shouldContain "str: String"
            }

            "classSpec に constructor を 2 つ渡したとき、2 つ目は primary に委譲する secondary constructor になる" {
                val source =
                    Generator
                        .classSpec(
                            name = Generator.constant("Sample"),
                            constructors =
                                Generator.constant(
                                    listOf(
                                        FunSpec
                                            .constructorBuilder()
                                            .addParameter(
                                                name = "a",
                                                type = STRING,
                                            ).build(), // primary (a)
                                        FunSpec
                                            .constructorBuilder()
                                            .addParameter(
                                                name = "a",
                                                type = STRING,
                                            ).addParameter(
                                                name = "b",
                                                type = STRING,
                                            ).build(), // secondary (a, b)
                                    ),
                                ),
                        ).representativeValues()
                        .first()
                        .value
                        .toKotlinSource()
                source shouldContain "class Sample"
                source shouldContain "constructor("
                source shouldContain ": this(TODO())"
            }

            "classSpec の properties は、constructor の引数ではなくクラス本体の val になる" {
                val source =
                    Generator
                        .classSpec(
                            name = Generator.constant("Sample"),
                            constructors = listOf(Generator.property("a")).combineToList(::joinLabels).asPrimaryConstructor(),
                            properties = listOf(Generator.property("b")).combineToList(::joinLabels),
                        ).representativeValues()
                        .first()
                        .value
                        .toKotlinSource()
                source shouldContain "val a: String" // primary constructor val
                source shouldContain "val b: String = TODO()" // body property
            }

            "enumSpec でも constructors は constructor の val に、properties は本体の val になり、各定数は引数を渡す" {
                val source =
                    Generator
                        .enumSpec(
                            name = Generator.constant("Color"),
                            constructors = listOf(Generator.property("rgb")).combineToList(::joinLabels).asPrimaryConstructor(),
                            properties = listOf(Generator.property("label")).combineToList(::joinLabels),
                        ).representativeValues()
                        .first()
                        .value
                        .toKotlinSource()
                source shouldContain "enum class Color"
                source shouldContain "val rgb: String" // primary constructor val
                source shouldContain "val label: String = TODO()" // body property
                source shouldContain "A(TODO())" // constant passes a ctor arg
            }

            "objectSpec に functions を渡したとき、その関数を持つ object が作られる" {
                val source =
                    Generator
                        .objectSpec(
                            name = Generator.constant("Singleton"),
                            properties = listOf(Generator.property("prop")).combineToList(::joinLabels),
                            functions = listOf(Generator.function(name = "method")),
                        ).representativeValues()
                        .first()
                        .value
                        .toKotlinSource()
                source shouldContain "object Singleton"
                source shouldContain "fun method"
            }

            "classSpec が返す TypeSpec は、toBuilder で修飾子や関数を後から足せる" {
                val type =
                    Generator
                        .classSpec(name = Generator.constant("Foo"))
                        .representativeValues()
                        .first()
                        .value

                val source =
                    type
                        .toBuilder()
                        .addModifiers(KModifier.DATA)
                        .addFunction(FunSpec.builder("extra").addStatement("TODO()").build())
                        .build()
                        .toKotlinSource()
                source shouldContain "data class Foo"
                source shouldContain "fun extra"
            }

            "typeSpec の代表値は種類とプロパティ一覧の組み合わせになり、型変数を使う一覧は class と interface だけに現れる" {
                val reps =
                    Generator
                        .typeSpec(name = Generator.constant("Sample"))
                        .representativeValues()
                        .toList()

                reps.size shouldBe 30
                reps.any { it.label == "class, Primitive and basic types" } shouldBe true
                reps.any { it.label == "object, Function types" } shouldBe true
                reps.any { it.label == "class, Single type parameter" } shouldBe true
                reps.any { it.label == "interface, Two type parameters" } shouldBe true
                reps.any { it.label == "class, Multiple bounds" } shouldBe true
                reps.count { it.label.orEmpty().startsWith("class, ") } shouldBe 9
                reps.count { it.label.orEmpty().startsWith("interface, ") } shouldBe 9
                reps.count { it.label.orEmpty().startsWith("enum, ") } shouldBe 6
                reps.count { it.label.orEmpty().startsWith("object, ") } shouldBe 6
            }

            "typeSpec のプロパティが型変数を使うとき、型パラメータを持つ class になる" {
                val sources =
                    Generator
                        .typeSpec(
                            name = Generator.constant("Sample"),
                            kinds = listOf(TypeKind.Class),
                        ).toSource()
                        .representativeValues()
                        .map { it.value }
                        .toList()
                sources.any { it.contains("public class Sample<T>") } shouldBe true
                sources.any { it.contains("public class Sample<K, V>") } shouldBe true
            }

            "classSpec のプロパティの型変数に上限が複数あるとき、where 句になる" {
                val t =
                    TypeVariableName(
                        name = "T",
                        COMPARABLE.parameterizedBy(TypeVariableName("T")),
                        CHAR_SEQUENCE,
                    )
                val source =
                    Generator
                        .classSpec(
                            name = Generator.constant("Sample"),
                            constructors =
                                listOf(
                                    Generator.property(
                                        name = "current",
                                        type = Generator.constant<TypeName>(t),
                                    ),
                                ).combineToList(::joinLabels)
                                    .asPrimaryConstructor(),
                        ).representativeValues()
                        .first()
                        .value
                        .toKotlinSource()
                source shouldContain "class Sample<T>"
                source shouldContain "val current: T"
                source shouldContain "where T : Comparable<T>, T : CharSequence"
            }

            "classSpec の arb からは、値を続けて取り出せる" {
                val gen = Generator.classSpec(name = Generator.constant("Sample"))
                gen.arb().take(5).count() shouldBe 5
            }
        },
    )
