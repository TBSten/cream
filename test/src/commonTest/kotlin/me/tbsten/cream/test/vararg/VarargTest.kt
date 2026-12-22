package me.tbsten.cream.test.vararg

import io.kotest.core.spec.style.FreeSpec
import io.kotest.matchers.shouldBe

class VarargTest :
    FreeSpec({
        "vararg のプロパティの値が、コピー先の vararg にそのまま引き継がれる" {
            val source =
                VarargSource(
                    id = 1,
                    "a",
                    "b",
                    "c",
                )

            val target = source.copyToVarargTarget()

            target.id shouldBe 1
            target.tags.toList() shouldBe
                listOf(
                    "a",
                    "b",
                    "c",
                )
        }

        "vararg の引数を渡すと、vararg だけがその値になり、他のプロパティは引き継がれる" {
            val source =
                VarargSource(
                    id = 7,
                    "a",
                    "b",
                    "c",
                )

            val target =
                source.copyToVarargTarget(
                    tags =
                        arrayOf(
                            "x",
                            "y",
                        ),
                )

            target.id shouldBe 7
            target.tags.toList() shouldBe
                listOf(
                    "x",
                    "y",
                )
        }

        "プリミティブ型の vararg の値も、そのまま引き継がれる" {
            val source =
                PrimitiveVarargSource(
                    id = 2,
                    10,
                    20,
                    30,
                )

            val target = source.copyToPrimitiveVarargTarget()

            target.id shouldBe 2
            target.nums.toList() shouldBe
                listOf(
                    10,
                    20,
                    30,
                )
        }

        "コピー元の Array のプロパティの値が、コピー先の vararg に引き継がれる" {
            val source =
                ArrayToVarargSource(
                    id = 3,
                    tags =
                        arrayOf(
                            "a",
                            "b",
                        ),
                )

            val target = source.copyToArrayToVarargTarget()

            target.id shouldBe 3
            target.tags.toList() shouldBe
                listOf(
                    "a",
                    "b",
                )
        }
    })
