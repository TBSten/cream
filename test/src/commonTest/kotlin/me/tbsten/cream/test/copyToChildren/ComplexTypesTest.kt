package me.tbsten.cream.test.copyToChildren

import io.kotest.core.spec.style.FreeSpec
import io.kotest.matchers.nulls.shouldNotBeNull
import io.kotest.matchers.shouldBe

class ComplexTypesTest :
    FreeSpec({
        "List・Map のプロパティの値が、別の子へそのまま引き継がれる" {
            val source =
                ComplexTypeChild1(
                    stringList =
                        listOf(
                            "a",
                            "b",
                            "c",
                        ),
                    intMap =
                        mapOf(
                            "one" to 1,
                            "two" to 2,
                        ),
                )

            val target: ComplexTypeChild2 = source.copyToComplexTypeChild2()

            target shouldBe
                ComplexTypeChild2(
                    stringList =
                        listOf(
                            "a",
                            "b",
                            "c",
                        ),
                    intMap =
                        mapOf(
                            "one" to 1,
                            "two" to 2,
                        ),
                )
        }

        "空の List・Map も、null にならず空のまま引き継がれる" {
            val source =
                ComplexTypeChild1(
                    stringList = emptyList(),
                    intMap = emptyMap(),
                )

            val target: ComplexTypeChild2 = source.copyToComplexTypeChild2()

            target shouldBe
                ComplexTypeChild2(
                    stringList = emptyList(),
                    intMap = emptyMap(),
                )
        }

        "別の子へコピーしてから元の子へ戻すと、最初と同じ値になる" {
            val source =
                ComplexTypeChild1(
                    stringList =
                        listOf(
                            "a",
                            "b",
                        ),
                    intMap = mapOf("x" to 1),
                )

            val intermediate: ComplexTypeChild2 = source.copyToComplexTypeChild2()
            val final =
                intermediate.copyToComplexTypeChild1(
                    stringList = intermediate.stringList.shouldNotBeNull(),
                    intMap = intermediate.intMap.shouldNotBeNull(),
                )

            final shouldBe
                ComplexTypeChild1(
                    stringList =
                        listOf(
                            "a",
                            "b",
                        ),
                    intMap = mapOf("x" to 1),
                )
        }
    })
