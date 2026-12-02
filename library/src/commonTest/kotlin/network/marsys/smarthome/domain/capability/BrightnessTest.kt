package network.marsys.smarthome.domain.capability

import de.infix.testBalloon.framework.core.testSuite
import dev.nmarsman.expect.api.expectThat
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

        test(name = "Matching brightness should not implicitly round values") {
            expectThat(
                subject = Brightness(current = 75.percent)
                    .matches(other = Brightness(current = 75.197.percent)),
            ).isFalse()
        }
    }

    testSuite(name = "Brightness actions") {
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
}
