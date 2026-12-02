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
internal fun classNameOf(vararg simpleNames: String): ClassName = ClassName(GeneratedPackage, *simpleNames)

/** [GeneratedPackage] 配下で、この top-level 型を指す [ClassName]。 */
internal val TypeSpec.generatedClassName: ClassName
    get() = classNameOf(name ?: throw AnonymousTypeSpecException(typeSpec = this))

/** 名前で参照したい型に、名前の無い (anonymous) [TypeSpec] が渡された。 */
internal class AnonymousTypeSpecException(
    val typeSpec: TypeSpec,
) : IllegalArgumentException(
        "An anonymous TypeSpec cannot be referred to by name: $typeSpec. " +
            "Build the type with a name (e.g. TypeSpec.classBuilder(\"Foo\")).",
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
    val builder = TypeSpec.classBuilder(name).addModifiers(modifiers).addTypeVariables(typeVariables)
    builder.addAnnotations(annotations)
    if (props.isNotEmpty()) {
        val constructor = FunSpec.constructorBuilder()
        if (constructorVisibility != null) constructor.addModifiers(constructorVisibility)
        props.forEach { p ->
            constructor.addParameter(
                ParameterSpec.builder(p.name, p.type).apply { if (p.paramAnnotation != null) addAnnotation(p.paramAnnotation) }.build(),
            )
        }
        builder.primaryConstructor(constructor.build())
        props.forEach { p ->
            builder.addProperty(
                PropertySpec
                    .builder(p.name, p.type)
                    .apply { if (p.visibility != null) addModifiers(p.visibility) }
                    .initializer(p.name)
                    .build(),
            )
        }
    }
    builder.addFunctions(secondaryConstructors)
    return builder.build()
}

/** [clazz] の data class ショートハンド。 */
internal fun dataClass(
    name: String,
    vararg props: Prop,
    typeVariables: List<TypeVariableName> = emptyList(),
    secondaryConstructors: List<FunSpec> = emptyList(),
): TypeSpec = clazz(name, *props, modifiers = listOf(DATA), typeVariables = typeVariables, secondaryConstructors = secondaryConstructors)

/** sealed interface（abstract な val のみ）。 */
internal fun sealedInterface(
    name: String,
    vararg abstractProperties: String,
): TypeSpec =
    TypeSpec
        .interfaceBuilder(name)
        .addModifiers(SEALED)
        .apply { abstractProperties.forEach { addProperty(PropertySpec.builder(it, STRING).build()) } }
        .build()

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
                .apply { if (constructorVisibility != null) addModifiers(constructorVisibility) }
                .addParameter(underlyingName, underlyingType)
                .build(),
        ).addProperty(
            PropertySpec
                .builder(underlyingName, underlyingType)
                .apply { if (propertyVisibility != null) addModifiers(propertyVisibility) }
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
