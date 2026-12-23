package me.tbsten.cream.test.copyTo

import io.kotest.core.spec.style.FreeSpec
import io.kotest.matchers.shouldBe

class ValueClassMappingTest :
    FreeSpec({
        "コピー先が value class のとき、コピー元の値を包んだ値がデフォルトになる" {
            val source =
                ValueClassWrapSource(
                    id = "id-1",
                    name = "wrap",
                )

            val target = source.copyToValueClassWrapTarget()

            target shouldBe
                ValueClassWrapTarget(
                    id = AutoMappedId("id-1"),
                    name = "wrap",
                )
        }

        "包んだ値のデフォルトより、引数で渡した値が優先される" {
            val source =
                ValueClassWrapSource(
                    id = "id-1",
                    name = "wrap",
                )

            val target = source.copyToValueClassWrapTarget(id = AutoMappedId("overridden"))

            target shouldBe
                ValueClassWrapTarget(
                    id = AutoMappedId("overridden"),
                    name = "wrap",
                )
        }

        "コピー元が value class のとき、中から取り出した値がデフォルトになる" {
            val source =
                ValueClassUnwrapSource(
                    id = AutoMappedId("id-2"),
                    name = "unwrap",
                )

            val target = source.copyToValueClassUnwrapTarget()

            target shouldBe
                ValueClassUnwrapTarget(
                    id = "id-2",
                    name = "unwrap",
                )
        }
    })
