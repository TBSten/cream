package me.tbsten.cream.test.copyFrom

import io.kotest.core.spec.style.FreeSpec
import io.kotest.matchers.shouldBe

class NullableTest :
    FreeSpec({
        "non-null のプロパティの値が、コピー先の nullable なプロパティに引き継がれる" {
            val source =
                NonNullableSource(
                    str = "test string",
                    num = 42,
                    bool = true,
                    list =
                        listOf(
                            "item1",
                            "item2",
                            "item3",
                        ),
                )

            val target: NullableTarget = source.copyToNullableTarget(newProperty = "new")

            target shouldBe
                NullableTarget(
                    str = "test string",
                    num = 42,
                    bool = true,
                    list =
                        listOf(
                            "item1",
                            "item2",
                            "item3",
                        ),
                    newProperty = "new",
                )
        }

        "空文字・0・false・空の List も、null にならずそのまま引き継がれる" {
            val source =
                NonNullableSource(
                    str = "",
                    num = 0,
                    bool = false,
                    list = emptyList(),
                )

            val target: NullableTarget = source.copyToNullableTarget(newProperty = "new")

            target shouldBe
                NullableTarget(
                    str = "",
                    num = 0,
                    bool = false,
                    list = emptyList(),
                    newProperty = "new",
                )
        }
    })
