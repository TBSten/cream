package me.tbsten.cream.ksp.feature.combineMapping.scenario

import com.squareup.kotlinpoet.AnnotationSpec
import com.squareup.kotlinpoet.ClassName
import com.squareup.kotlinpoet.CodeBlock
import com.squareup.kotlinpoet.INT
import com.squareup.kotlinpoet.TypeSpec
import com.squareup.kotlinpoet.joinToCode
import me.tbsten.cream.CombineMapping
import me.tbsten.cream.CopyVisibility
import me.tbsten.cream.ksp.testing.poet.Prop
import me.tbsten.cream.ksp.testing.poet.SnapshotScenario
import me.tbsten.cream.ksp.testing.poet.dataClass
import me.tbsten.cream.ksp.testing.poet.topLevelClassNameOrThrow

/** `@CombineMapping` を載せる holder。生成関数の可視性は visibility 引数（無ければ target）に従う。 */
internal fun mappingHolder(): TypeSpec = TypeSpec.objectBuilder("Mapping").build()

/** [this] を holder として `@CombineMapping(sources = […], target = …, …)` を付与する。sources は最低 2 件。 */
internal fun TypeSpec.withCombineMapping(
    sources: List<ClassName>,
    target: ClassName,
    properties: List<CombineMapping.Map> = emptyList(),
    excludes: List<String> = emptyList(),
    visibility: CopyVisibility? = null,
    kdoc: CodeBlock? = null,
    funName: CodeBlock? = null,
): TypeSpec =
    toBuilder()
        .addAnnotation(
            AnnotationSpec
                .builder(CombineMapping::class)
                .addMember(
                    format = "%L = %L",
                    CombineMapping::sources.name,
                    sourcesBlock(sources),
                ).addMember(
                    format = "%L = %T::class",
                    CombineMapping::target.name,
                    target,
                ).apply {
                    if (properties.isNotEmpty()) {
                        addMember(
                            format = "%L = %L",
                            CombineMapping::properties.name,
                            propertiesBlock(properties),
                        )
                    }
                    if (excludes.isNotEmpty()) {
                        addMember(
                            format = "%L = %L",
                            CombineMapping::excludes.name,
                            excludesBlock(excludes),
                        )
                    }
                    if (visibility != null) {
                        addMember(
                            format = "%L = %T.%L",
                            CombineMapping::visibility.name,
                            CopyVisibility::class,
                            visibility.name,
                        )
                    }
                    if (kdoc != null) {
                        addMember(
                            format = "%L = %L",
                            CombineMapping::kdoc.name,
                            kdoc,
                        )
                    }
                    if (funName != null) {
                        addMember(
                            format = "%L = %L",
                            CombineMapping::funName.name,
                            funName,
                        )
                    }
                }.build(),
        ).build()

/**
 * holder（第 1 引数 = 注釈の付く宣言）と参照される sources / target から scenario を作る。holder を先頭に置くので
 * ファイル先頭に出る。`@CombineMapping` の sources / target 参照は top-level の単純名。
 */
internal fun combineMapping(
    holder: TypeSpec,
    sources: List<TypeSpec>,
    target: TypeSpec,
    properties: List<CombineMapping.Map> = emptyList(),
    excludes: List<String> = emptyList(),
    visibility: CopyVisibility? = null,
    kdoc: CodeBlock? = null,
    funName: CodeBlock? = null,
): SnapshotScenario =
    SnapshotScenario(
        listOf(
            holder.withCombineMapping(
                sources = sources.map { it.topLevelClassNameOrThrow() },
                target = target.topLevelClassNameOrThrow(),
                properties = properties,
                excludes = excludes,
                visibility = visibility,
                kdoc = kdoc,
                funName = funName,
            ),
        ) + sources + target,
    )

private fun sourcesBlock(sources: List<ClassName>): CodeBlock =
    arrayBlock(
        sources.map {
            CodeBlock.of(
                format = "%T::class",
                it,
            )
        },
    )

private fun propertiesBlock(properties: List<CombineMapping.Map>): CodeBlock =
    arrayBlock(
        properties.map {
            CodeBlock.of(
                format = "%T(source = %S, target = %S)",
                CombineMapping.Map::class,
                it.source,
                it.target,
            )
        },
    )

private fun excludesBlock(excludes: List<String>): CodeBlock =
    arrayBlock(
        excludes.map {
            CodeBlock.of(
                format = "%S",
                it,
            )
        },
    )

/** アノテーションの配列引数 `[a, b]`。 */
private fun arrayBlock(elements: List<CodeBlock>): CodeBlock =
    elements.joinToCode(
        prefix = "[",
        suffix = "]",
    )

/** `SourceA` と組み合わせる 2 つ目の source。どの case でも同じ形で、case の観点には関わらない。 */
internal val partnerSource =
    dataClass(
        name = "SourceB",
        Prop(
            name = "extra",
            type = INT,
        ),
    )
