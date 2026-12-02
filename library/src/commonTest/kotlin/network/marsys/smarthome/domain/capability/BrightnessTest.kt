package network.marsys.smarthome.domain.capability

import de.infix.testBalloon.framework.core.testSuite
import dev.nmarsman.expect.api.expectThat
import dev.nmarsman.expect.api.expectThrows
import dev.nmarsman.expect.assertions.isA
import dev.nmarsman.expect.assertions.isEqualTo
import dev.nmarsman.expect.assertions.isFalse
import dev.nmarsman.expect.assertions.isTrue
import network.marsys.smarthome.domain.entity.EntityIdentifier
import network.marsys.smarthome.domain.unit.fraction
import network.marsys.smarthome.domain.unit.percent

val BrightnessTest by testSuite(
    name = "Brightness capability tests",
) {
    test(name = "Updating the brightness capability preserves the context") {
        val capability = Brightness(current = 50.percent, context = Example)

        expectThat(capability.updateWith(value = 25.percent))
            .get(Brightness::context)
            .isA<Example>()
    }

    test(name = "Updating the brightness capability mutates the value") {
        val capability = Brightness(current = 50.percent, context = Example)
        val updated = capability.updateWith(value = 25.percent)

        expectThat(updated)
            .get(Brightness::current)
            .isEqualTo(25.percent)
    }

    test(name = "Updating the brightness capability does not mutate the original capability") {
        val capability = Brightness(current = 50.percent, context = Example)
        capability.updateWith(value = 25.percent)

        expectThat(capability)
            .get(Brightness::current)
            .isEqualTo(50.percent)
    }

    test(name = "Brightness capability can be created with default context") {
        expectThat(Brightness(current = 50.percent))
            .get(Brightness::context)
            .isA<Capability.Context.Empty>()
    }

    test(name = "Brightness capability can be associated with a context") {
        expectThat(Brightness(current = 50.percent) with Example)
            .get(Brightness::context)
            .isA<Example>()
    }

    test(name = "Brightness capability is of the correct type") {
        expectThat(Brightness(current = 50.percent))
            .get(Brightness::type)
            .isEqualTo(Brightness)
    }

    test(name = "Set brightness entity action is able to be created") {
        val action = Brightness.SetBrightness(
            entity = EntityIdentifier("light.test"),
            brightness = 50.percent,
        )

        expectThat(action)
            .isA<Brightness.SetBrightness>()
    }

    testSuite(
        name = "Matching brightness values",
    ) {
        test(name = "Brightness with identical percentages should match") {
            expectThat(
                subject = Brightness(current = 75.percent)
                    .matches(other = Brightness(current = 75.percent)),
            ).isTrue()
        }

        test(name = "Brightness expressed in equivalent units should match") {
            val first = Brightness(current = 75.percent)
            val second = Brightness(current = 0.75.fraction)

            expectThat(first.matches(other = second))
                .isTrue()

            expectThat(second.matches(other = first))
                .isTrue()
        }

        test(name = "Brightness expressed in different values should not match") {
            expectThat(
                subject = Brightness(current = 75.percent)
                    .matches(other = Brightness(current = 80.percent)),
            ).isFalse()
        }
    }

    testSuite(
        name = "Brightness actions",
    ) {
        test(name = "set brightness should expose the requested brightness value") {
            val identifier = EntityIdentifier("light.living-room")
            val action = Brightness.SetBrightness(
                entity = identifier,
                brightness = 50.percent,
            )

            expectThat(action)
                .with(Capability.Action.SetValue<*, *>::type) { isEqualTo(Brightness) }
                .with(Capability.Action.SetValue<*, *>::value) { isEqualTo(50.percent) }
        }
    }

    testSuite(
        name = "Brightness normalization",
    ) {
        test(name = "Brightness should normalize a fractional percentage") {
            val brightness = Brightness(current = 76.378.percent)

            expectThat(brightness.current)
                .isEqualTo(76.percent)
        }

        test(name = "Brightness should round a percentage upwards") {
            val brightness = Brightness(current = 76.7.percent)

            expectThat(brightness.current)
                .isEqualTo(77.percent)
        }

        test(name = "Brightness should round a half percentage upwards") {
            val brightness = Brightness(current = 76.5.percent)

            expectThat(brightness.current)
                .isEqualTo(77.percent)
        }

        test(name = "Brightness should convert a fraction into a percentage") {
            val brightness = Brightness(current = 0.76.fraction)

            expectThat(brightness.current)
                .isEqualTo(76.percent)
        }

        test(name = "Brightness should normalize floating point inaccuracies") {
            val brightness = Brightness(current = 0.29.fraction)

            expectThat(brightness.current)
                .isEqualTo(29.percent)
        }

        test(name = "Brightness should accept the minimum percentage") {
            val brightness = Brightness(current = 1.percent)

            expectThat(brightness.current)
                .isEqualTo(1.percent)
        }

        test(name = "Brightness should accept the maximum percentage") {
            val brightness = Brightness(current = 100.percent)

            expectThat(brightness.current)
                .isEqualTo(100.percent)
        }

        test(name = "Equivalent brightness quantities should produce equal capabilities") {
            val first = Brightness(current = 76.378.percent)
            val second = Brightness(current = 0.76.fraction)

            expectThat(first)
                .isEqualTo(second)
        }
    }

    testSuite(
        name = "Brightness validation",
    ) {
        test(name = "Brightness should reject a value below the minimum") {
            expectThrows<IllegalArgumentException> {
                Brightness(current = 0.percent)
            }
        }

        test(name = "Brightness should reject a value above the maximum") {
            expectThrows<IllegalArgumentException> {
                Brightness(current = 101.percent)
            }
        }

        test(name = "Brightness should reject a negative value") {
            expectThrows<IllegalArgumentException> {
                Brightness(current = (-1).percent)
            }
        }

        test(name = "Brightness should reject NaN") {
            expectThrows<IllegalArgumentException> {
                Brightness(current = Double.NaN.percent)
            }
        }

        test(name = "Brightness should reject positive infinity") {
            expectThrows<IllegalArgumentException> {
                Brightness(current = Double.POSITIVE_INFINITY.percent)
            }
        }

        test(name = "Brightness should reject negative infinity") {
            expectThrows<IllegalArgumentException> {
                Brightness(current = Double.NEGATIVE_INFINITY.percent)
            }
        }
    }

    testSuite(
        name = "Set brightness normalization",
    ) {
        val identifier = EntityIdentifier("light.living-room")

        test(name = "Set brightness should normalize the brightness value") {
            val action = Brightness.SetBrightness(
                entity = identifier,
                brightness = 76.378.percent,
            )

            expectThat(action)
                .get(Brightness.SetBrightness::brightness)
                .isEqualTo(76.percent)
                .isEqualTo(action.value)
        }

        test(name = "Set brightness should convert a fraction into a percentage") {
            val action = Brightness.SetBrightness(
                entity = identifier,
                brightness = 0.76.fraction,
            )

            expectThat(action.value)
                .isEqualTo(76.percent)
        }

        test(name = "Set brightness should reject an invalid brightness value") {
            expectThrows<IllegalArgumentException> {
                Brightness.SetBrightness(
                    entity = identifier,
                    brightness = 101.percent,
                )
            }
        }

        test(name = "Set brightness actions with equivalent values should be equal") {
            val first = Brightness.SetBrightness(
                entity = identifier,
                brightness = 76.378.percent,
            )

            val second = Brightness.SetBrightness(
                entity = identifier,
                brightness = 0.76.fraction,
            )

            expectThat(first)
                .isEqualTo(second)
        }
    }
}
