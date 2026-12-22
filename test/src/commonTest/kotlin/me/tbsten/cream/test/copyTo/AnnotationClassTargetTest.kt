package me.tbsten.cream.test.copyTo

import io.kotest.core.spec.style.FreeSpec
import io.kotest.matchers.shouldBe

class AnnotationClassTargetTest :
    FreeSpec({
        "コピー先が annotation class のとき、同名プロパティの値が引き継がれる" {
            val source =
                AnnotationClassSource(
                    name = "hello",
                    count = 3,
                )

            val target: AnnotationClassTarget = source.copyToAnnotationClassTarget()

            target.name shouldBe "hello"
            target.count shouldBe 3
        }

        "コピー先が annotation class のとき、引数で渡した値がコピー元の値より優先される" {
            val source =
                AnnotationClassSource(
                    name = "hello",
                    count = 3,
                )

            val target = source.copyToAnnotationClassTarget(count = 99)

            target.name shouldBe "hello"
            target.count shouldBe 99
        }
    })
