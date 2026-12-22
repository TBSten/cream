package me.tbsten.cream.ksp.testing.poet

import com.squareup.kotlinpoet.AnnotationSpec
import com.squareup.kotlinpoet.ClassName
import com.squareup.kotlinpoet.FunSpec
import com.squareup.kotlinpoet.KModifier
import com.squareup.kotlinpoet.KModifier.DATA
import com.squareup.kotlinpoet.KModifier.SEALED
import com.squareup.kotlinpoet.ParameterSpec
import com.squareup.kotlinpoet.PropertySpec
import com.squareup.kotlinpoet.STRING
import com.squareup.kotlinpoet.TypeName
import com.squareup.kotlinpoet.TypeSpec
import com.squareup.kotlinpoet.TypeVariableName
import me.tbsten.cream.ksp.testing.generator.clazz.GeneratedPackage

/** [GeneratedPackage] 配下の [ClassName] を作る（`classNameOf("Foo", "Bar")` -> `…generated.Foo.Bar`）。 */
internal fun classNameOf(vararg simpleNames: String): ClassName =
    ClassName(
        packageName = GeneratedPackage,
        *simpleNames,
    )

/** primary-constructor の `val` プロパティ。型（型変数も可）・可視性・param 注釈（@Map / @Exclude 等）を持てる。 */
internal class Prop(
    val name: String,
    val type: TypeName = STRING,
    val visibility: KModifier? = null,
    val paramAnnotation: AnnotationSpec? = null,
)

/**
 * [modifiers] / [annotations] / [typeVariables] / primary-ctor val [props] / [secondaryConstructors]
 * からクラスを組む。[typeVariables] を渡すと generic クラス（`class Foo<T>(...)`）になる。
 */
internal fun clazz(
    name: String,
    vararg props: Prop,
    modifiers: List<KModifier> = emptyList(),
    annotations: List<AnnotationSpec> = emptyList(),
    typeVariables: List<TypeVariableName> = emptyList(),
    secondaryConstructors: List<FunSpec> = emptyList(),
    constructorVisibility: KModifier? = null,
): TypeSpec {
    val builder =
        TypeSpec
            .classBuilder(name)
            .addModifiers(modifiers)
            .addTypeVariables(typeVariables)
            .addAnnotations(annotations)
            .addFunctions(secondaryConstructors)
    if (props.isNotEmpty()) {
        builder
            .primaryConstructor(
                FunSpec
                    .constructorBuilder()
                    .addModifiers(listOfNotNull(constructorVisibility))
                    .addParameters(props.map(Prop::toParameterSpec))
                    .build(),
            ).addProperties(props.map(Prop::toPropertySpec))
    }
    return builder.build()
}

private fun Prop.toParameterSpec(): ParameterSpec =
    ParameterSpec
        .builder(
            name = name,
            type = type,
        ).addAnnotations(listOfNotNull(paramAnnotation))
        .build()

private fun Prop.toPropertySpec(): PropertySpec =
    PropertySpec
        .builder(
            name = name,
            type = type,
        ).addModifiers(listOfNotNull(visibility))
        .initializer(name)
        .build()

/** [clazz] の data class ショートハンド。 */
internal fun dataClass(
    name: String,
    vararg props: Prop,
    typeVariables: List<TypeVariableName> = emptyList(),
    secondaryConstructors: List<FunSpec> = emptyList(),
): TypeSpec =
    clazz(
        name = name,
        *props,
        modifiers = listOf(DATA),
        typeVariables = typeVariables,
        secondaryConstructors = secondaryConstructors,
    )

/** sealed interface（abstract な val のみ）。 */
internal fun sealedInterface(
    name: String,
    vararg abstractProperties: String,
): TypeSpec =
    TypeSpec
        .interfaceBuilder(name)
        .addModifiers(SEALED)
        .addProperties(
            abstractProperties.map { propertyName ->
                PropertySpec
                    .builder(
                        name = propertyName,
                        type = STRING,
                    ).build()
            },
        ).build()

/**
 * `@JvmInline value class <name>(val <underlyingName>: <underlyingType>)`。kctfork は JVM コンパイル
 * なので `@JvmInline` 必須。[constructorVisibility] / [propertyVisibility] で `private constructor` や
 * `private val` の可視性シナリオを、[underlyingName] / [underlyingType] でチェーン
 * （`V2(val v1: V1)`）や nullable underlying を組める。
 */
internal fun valueClass(
    name: String,
    underlyingType: TypeName = STRING,
    underlyingName: String = "value",
    constructorVisibility: KModifier? = null,
    propertyVisibility: KModifier? = null,
): TypeSpec =
    TypeSpec
        .classBuilder(name)
        .addModifiers(KModifier.VALUE)
        .addAnnotation(JvmInline::class)
        .primaryConstructor(
            FunSpec
                .constructorBuilder()
                .addModifiers(listOfNotNull(constructorVisibility))
                .addParameter(
                    name = underlyingName,
                    type = underlyingType,
                ).build(),
        ).addProperty(
            PropertySpec
                .builder(
                    name = underlyingName,
                    type = underlyingType,
                ).addModifiers(listOfNotNull(propertyVisibility))
                .initializer(underlyingName)
                .build(),
        ).build()

/** [this] を `inner` 修飾子付きにコピーする。 */
internal fun TypeSpec.asInner(): TypeSpec = toBuilder().addModifiers(KModifier.INNER).build()

/** [this] に [nested] を入れ子として加えたコピーを返す。 */
internal fun TypeSpec.containing(vararg nested: TypeSpec): TypeSpec = toBuilder().addTypes(nested.asList()).build()

/** [name] という空クラスに [nested] を入れた TypeSpec（Outer / Middle / Parent のような容器用）。 */
internal fun classWithNested(
    name: String,
    vararg nested: TypeSpec,
): TypeSpec = TypeSpec.classBuilder(name).addTypes(nested.asList()).build()
