package me.tbsten.cream.ksp.feature.parentOptional.scenario

import com.squareup.kotlinpoet.AnnotationSpec
import com.squareup.kotlinpoet.ClassName
import com.squareup.kotlinpoet.CodeBlock
import com.squareup.kotlinpoet.FunSpec
import com.squareup.kotlinpoet.KModifier
import com.squareup.kotlinpoet.KModifier.DATA
import com.squareup.kotlinpoet.KModifier.SEALED
import com.squareup.kotlinpoet.MemberName
import com.squareup.kotlinpoet.ParameterSpec
import com.squareup.kotlinpoet.PropertySpec
import com.squareup.kotlinpoet.STRING
import com.squareup.kotlinpoet.TypeName
import com.squareup.kotlinpoet.TypeSpec
import com.squareup.kotlinpoet.TypeVariableName
import me.tbsten.cream.CopyVisibility
import me.tbsten.cream.ParentOptional
import me.tbsten.cream.ksp.testing.poet.Prop

/** `@ParentOptional`（任意で `propertyName` / `visibility` / `kdoc`）の [AnnotationSpec]。 */
internal fun parentOptional(
    propertyName: CodeBlock? = null,
    visibility: CopyVisibility? = null,
    kdoc: CodeBlock? = null,
): AnnotationSpec =
    AnnotationSpec
        .builder(ParentOptional::class)
        .apply {
            if (propertyName != null) {
                addMember(
                    format = "%L = %L",
                    ParentOptional::propertyName.name,
                    propertyName,
                )
            }
            if (visibility != null) {
                addMember(
                    format = "%L = %T.%L",
                    ParentOptional::visibility.name,
                    CopyVisibility::class,
                    visibility.name,
                )
            }
            if (kdoc != null) {
                addMember(
                    format = "%L = %L",
                    ParentOptional::kdoc.name,
                    kdoc,
                )
            }
        }.build()

/** `@ParentOptional` 付き primary-constructor `val` の [Prop]。 */
internal fun parentOptionalProp(
    name: String,
    type: TypeName = STRING,
    propertyName: CodeBlock? = null,
    visibility: CopyVisibility? = null,
    kdoc: CodeBlock? = null,
): Prop =
    Prop(
        name = name,
        type = type,
        paramAnnotation =
            parentOptional(
                propertyName = propertyName,
                visibility = visibility,
                kdoc = kdoc,
            ),
    )

/** `propertyName = "<[name]>"` を描画する式。 */
internal fun literalPropertyName(name: String): CodeBlock =
    CodeBlock.of(
        format = "%S",
        name,
    )

/** `propertyName = DefaultAccessorPropertyName + "<[suffix]>"` を描画する式。 */
internal fun defaultAccessorPropertyNamePlus(suffix: String): CodeBlock =
    CodeBlock.of(
        format = "%M + %S",
        MemberName(
            packageName = "me.tbsten.cream",
            simpleName = "DefaultAccessorPropertyName",
        ),
        suffix,
    )

/** [children] を入れ子にした sealed interface。 */
internal fun sealedInterfaceParent(
    name: String,
    children: List<TypeSpec> = emptyList(),
    typeVariables: List<TypeVariableName> = emptyList(),
): TypeSpec =
    TypeSpec
        .interfaceBuilder(name)
        .addModifiers(SEALED)
        .addTypeVariables(typeVariables)
        .addTypes(children)
        .build()

/** [parent] を実装する data class child。[props] の `paramAnnotation` / `visibility` を宣言に反映する。 */
internal fun childClass(
    name: String,
    parent: TypeName,
    props: List<Prop> = emptyList(),
    modifiers: List<KModifier> = listOf(DATA),
    typeVariables: List<TypeVariableName> = emptyList(),
): TypeSpec =
    TypeSpec
        .classBuilder(name)
        .addModifiers(modifiers)
        .addTypeVariables(typeVariables)
        .addSuperinterface(parent)
        .primaryConstructor(
            FunSpec
                .constructorBuilder()
                .addParameters(
                    props.map {
                        ParameterSpec
                            .builder(
                                name = it.name,
                                type = it.type,
                            ).addAnnotations(listOfNotNull(it.paramAnnotation))
                            .build()
                    },
                ).build(),
        ).addProperties(
            props.map {
                PropertySpec
                    .builder(
                        name = it.name,
                        type = it.type,
                    ).addModifiers(listOfNotNull(it.visibility))
                    .initializer(it.name)
                    .build()
            },
        ).build()

/** [parent] を実装する（プロパティを持たない）object child。 */
internal fun objectChild(
    name: String,
    parent: ClassName,
): TypeSpec =
    TypeSpec
        .objectBuilder(name)
        .addSuperinterface(parent)
        .build()

/** [parent] を実装し [leaves] を入れ子にする中間 sealed interface。 */
internal fun nestedSealed(
    name: String,
    parent: ClassName,
    vararg leaves: TypeSpec,
): TypeSpec =
    TypeSpec
        .interfaceBuilder(name)
        .addModifiers(SEALED)
        .addSuperinterface(parent)
        .addTypes(leaves.asList())
        .build()
