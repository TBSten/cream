package me.tbsten.cream.ksp.feature.copyToChildren.scenario

import com.squareup.kotlinpoet.AnnotationSpec
import com.squareup.kotlinpoet.ClassName
import com.squareup.kotlinpoet.FunSpec
import com.squareup.kotlinpoet.KModifier.DATA
import com.squareup.kotlinpoet.KModifier.OVERRIDE
import com.squareup.kotlinpoet.KModifier.SEALED
import com.squareup.kotlinpoet.ParameterSpec
import com.squareup.kotlinpoet.PropertySpec
import com.squareup.kotlinpoet.STRING
import com.squareup.kotlinpoet.TypeSpec
import me.tbsten.cream.CopyToChildren
import me.tbsten.cream.ksp.testing.generator.Generator
import me.tbsten.cream.ksp.testing.poet.Prop
import me.tbsten.cream.ksp.testing.poet.SnapshotScenario
import me.tbsten.cream.ksp.testing.poet.classNameOf
import me.tbsten.cream.ksp.testing.poet.labels
import me.tbsten.cream.ksp.testing.poet.snapshotScenarios

private fun mapAnno(vararg targetPropertyNames: String): AnnotationSpec =
    AnnotationSpec
        .builder(CopyToChildren.Map::class)
        .apply {
            targetPropertyNames.forEach {
                addMember(
                    format = "%S",
                    it,
                )
            }
        }.build()

/** 親の abstract プロパティ [parentProperty] を、子の constructor のプロパティ [constructorProperty] を返す getter で override する。 */
private data class GetterOverride(
    val parentProperty: String,
    val constructorProperty: String,
)

/**
 * `@CopyToChildren.Map` 用の data class child。ctor は子固有の命名 [ownProps] + override の [overrideProps] を持ち、
 * [getterOverrides] で残りの親プロパティを getter override する。
 */
private fun mappedChild(
    name: String,
    parent: ClassName,
    ownProps: List<Prop> = emptyList(),
    overrideProps: List<Prop> = emptyList(),
    getterOverrides: List<GetterOverride>,
): TypeSpec =
    TypeSpec
        .classBuilder(name)
        .addModifiers(DATA)
        .addSuperinterface(parent)
        .primaryConstructor(
            FunSpec
                .constructorBuilder()
                .addParameters(
                    (ownProps + overrideProps).map {
                        ParameterSpec
                            .builder(
                                name = it.name,
                                type = it.type,
                            ).build()
                    },
                ).build(),
        ).addProperties(
            ownProps.map {
                PropertySpec
                    .builder(
                        name = it.name,
                        type = it.type,
                    ).initializer(it.name)
                    .build()
            },
        ).addProperties(
            overrideProps.map {
                PropertySpec
                    .builder(
                        name = it.name,
                        type = it.type,
                    ).addModifiers(OVERRIDE)
                    .initializer(it.name)
                    .build()
            },
        ).addProperties(getterOverrides.map { it.toPropertySpec() })
        .build()

private fun GetterOverride.toPropertySpec(): PropertySpec =
    PropertySpec
        .builder(
            name = parentProperty,
            type = STRING,
        ).addModifiers(OVERRIDE)
        .getter(
            FunSpec
                .getterBuilder()
                .addStatement(
                    format = "return %N",
                    constructorProperty,
                ).build(),
        ).build()

private fun mapAndExcludeParent(): TypeSpec =
    TypeSpec
        .interfaceBuilder("Source")
        .addModifiers(SEALED)
        .addProperty(
            PropertySpec
                .builder(
                    name = "sourceName",
                    type = STRING,
                ).addAnnotation(mapAnno("targetName"))
                .addAnnotation(EXCLUDE)
                .build(),
        ).addProperty(
            PropertySpec
                .builder(
                    name = "shared",
                    type = STRING,
                ).build(),
        ).addType(
            mappedChild(
                name = "Child",
                parent = classNameOf("Source"),
                ownProps = listOf(Prop("targetName")),
                overrideProps = listOf(Prop("shared")),
                getterOverrides =
                    listOf(
                        GetterOverride(
                            parentProperty = "sourceName",
                            constructorProperty = "targetName",
                        ),
                    ),
            ),
        ).build()

internal fun mapScenarios(): Generator<SnapshotScenario> =
    Generator.snapshotScenarios(
        "propertyMapping" labels
            copyToChildren(
                sealedInterfaceParent(
                    name = "Source",
                    abstractProps =
                        listOf(
                            Prop(
                                name = "sourceName",
                                paramAnnotation = mapAnno("targetName"),
                            ),
                            Prop("shared"),
                        ),
                    children =
                        listOf(
                            mappedChild(
                                name = "Child",
                                parent = classNameOf("Source"),
                                ownProps = listOf(Prop("targetName")),
                                overrideProps = listOf(Prop("shared")),
                                getterOverrides =
                                    listOf(
                                        GetterOverride(
                                            parentProperty = "sourceName",
                                            constructorProperty = "targetName",
                                        ),
                                    ),
                            ),
                        ),
                ),
            ),
        "mapToNonexistentProperty" labels
            copyToChildren(
                sealedInterfaceParent(
                    name = "Source",
                    abstractProps =
                        listOf(
                            Prop(
                                name = "sourceName",
                                paramAnnotation = mapAnno("missingTarget"),
                            ),
                            Prop("shared"),
                        ),
                    children =
                        listOf(
                            mappedChild(
                                name = "Child",
                                parent = classNameOf("Source"),
                                ownProps = listOf(Prop("targetName")),
                                overrideProps = listOf(Prop("shared")),
                                getterOverrides =
                                    listOf(
                                        GetterOverride(
                                            parentProperty = "sourceName",
                                            constructorProperty = "targetName",
                                        ),
                                    ),
                            ),
                        ),
                ),
            ),
        "mapOverridesNameMatch" labels
            copyToChildren(
                sealedInterfaceParent(
                    name = "Source",
                    abstractProps =
                        listOf(
                            Prop("alpha"),
                            Prop(
                                name = "beta",
                                paramAnnotation = mapAnno("alpha"),
                            ),
                        ),
                    children =
                        listOf(
                            mappedChild(
                                name = "Child",
                                parent = classNameOf("Source"),
                                overrideProps = listOf(Prop("alpha")),
                                getterOverrides =
                                    listOf(
                                        GetterOverride(
                                            parentProperty = "beta",
                                            constructorProperty = "alpha",
                                        ),
                                    ),
                            ),
                        ),
                ),
            ),
        "mapToDifferentNamePerChild" labels
            copyToChildren(
                sealedInterfaceParent(
                    name = "Source",
                    abstractProps =
                        listOf(
                            Prop(
                                name = "sourceId",
                                paramAnnotation =
                                    mapAnno(
                                        "idA",
                                        "idB",
                                    ),
                            ),
                        ),
                    children =
                        listOf(
                            mappedChild(
                                name = "ChildA",
                                parent = classNameOf("Source"),
                                ownProps = listOf(Prop("idA")),
                                getterOverrides =
                                    listOf(
                                        GetterOverride(
                                            parentProperty = "sourceId",
                                            constructorProperty = "idA",
                                        ),
                                    ),
                            ),
                            mappedChild(
                                name = "ChildB",
                                parent = classNameOf("Source"),
                                ownProps = listOf(Prop("idB")),
                                getterOverrides =
                                    listOf(
                                        GetterOverride(
                                            parentProperty = "sourceId",
                                            constructorProperty = "idB",
                                        ),
                                    ),
                            ),
                        ),
                ),
            ),
        "mapAndExclude" labels copyToChildren(mapAndExcludeParent()),
    )
