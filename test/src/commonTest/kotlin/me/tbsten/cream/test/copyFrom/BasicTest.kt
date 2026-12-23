package me.tbsten.cream.test.copyFrom

import io.kotest.core.spec.style.FreeSpec
import io.kotest.matchers.shouldBe

class BasicTest :
    FreeSpec({
        "DataLayerModel から DomainLayerModel へ、同名プロパティの値が引き継がれる" {
            val dataLayerModel: DataLayerModel =
                DataLayerModel(
                    prop1 = "prop1",
                    prop2 = 42,
                )

            mapOf(
                dataLayerModel.copyToDomainLayerModel() to
                    DomainLayerModel(
                        prop1 = "prop1",
                        prop2 = 42,
                    ),
            ).forEach { (actual, expected) ->
                actual shouldBe expected
            }
        }

        "DomainLayerModel から DataLayerModel へ、同名プロパティの値が引き継がれる" {
            val domainLayerModel: DomainLayerModel =
                DomainLayerModel(
                    prop1 = "prop1",
                    prop2 = 42,
                )

            mapOf(
                domainLayerModel.copyToDataLayerModel() to
                    DataLayerModel(
                        prop1 = "prop1",
                        prop2 = 42,
                    ),
            ).forEach { (actual, expected) ->
                actual shouldBe expected
            }
        }
    })
