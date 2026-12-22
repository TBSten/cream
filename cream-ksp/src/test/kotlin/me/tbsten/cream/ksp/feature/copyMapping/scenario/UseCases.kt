package me.tbsten.cream.ksp.feature.copyMapping.scenario

import com.squareup.kotlinpoet.AnnotationSpec
import com.squareup.kotlinpoet.ClassName
import com.squareup.kotlinpoet.INT
import com.squareup.kotlinpoet.KModifier.PRIVATE
import com.squareup.kotlinpoet.KModifier.VALUE
import com.squareup.kotlinpoet.STRING
import com.squareup.kotlinpoet.TypeSpec
import me.tbsten.cream.ksp.testing.poet.Prop
import me.tbsten.cream.ksp.testing.poet.SnapshotScenario
import me.tbsten.cream.ksp.testing.poet.classNameOf
import me.tbsten.cream.ksp.testing.poet.clazz
import me.tbsten.cream.ksp.testing.poet.containing
import me.tbsten.cream.ksp.testing.poet.dataClass

private val NULLABLE_STRING = STRING.copy(nullable = true)
private val NULLABLE_INT = INT.copy(nullable = true)
private val JVM_INLINE =
    AnnotationSpec
        .builder(
            ClassName(
                "kotlin.jvm",
                "JvmInline",
            ),
        ).build()

internal fun layerModelMappingUseCase(): SnapshotScenario {
    val holder =
        TypeSpec
            .objectBuilder("ItemMapping")
            .addModifiers(PRIVATE)
            .build()
            .withCopyMapping(
                source =
                    classNameOf(
                        "GetItemApiResponse",
                        "Item",
                    ),
                target = classNameOf("Item"),
                properties = listOf("imageUrl" to "thumbnailUrl"),
            )
    val apiResponse =
        dataClass(
            name = "GetItemApiResponse",
            Prop(
                name = "item",
                type =
                    classNameOf(
                        "GetItemApiResponse",
                        "Item",
                    ),
            ),
        ).containing(
            dataClass(
                name = "Item",
                Prop("itemId"),
                Prop("name"),
                Prop(
                    name = "price",
                    type = NULLABLE_INT,
                ),
                Prop("description"),
                Prop(
                    name = "imageUrl",
                    type = NULLABLE_STRING,
                ),
                Prop(
                    name = "stock",
                    type = INT,
                ),
                Prop("updatedAt"),
            ),
        )
    val domainItem =
        dataClass(
            name = "Item",
            Prop(
                name = "itemId",
                type = classNameOf("ItemId"),
            ),
            Prop("name"),
            Prop(
                name = "price",
                type = NULLABLE_INT,
            ),
            Prop("description"),
            Prop(
                name = "thumbnailUrl",
                type = NULLABLE_STRING,
            ),
            Prop(
                name = "stock",
                type = INT,
            ),
            Prop(
                name = "updatedAt",
                type =
                    ClassName(
                        "java.time",
                        "Instant",
                    ),
            ),
        )
    val itemId =
        clazz(
            name = "ItemId",
            Prop("value"),
            modifiers = listOf(VALUE),
            annotations = listOf(JVM_INLINE),
        )
    return SnapshotScenario(
        holder,
        apiResponse,
        domainItem,
        itemId,
    )
}
