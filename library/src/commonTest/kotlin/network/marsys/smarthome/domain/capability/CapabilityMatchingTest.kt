package network.marsys.smarthome.domain.capability

import de.infix.testBalloon.framework.core.testSuite
import dev.nmarsman.expect.api.expectThat
import dev.nmarsman.expect.assertions.isFalse
import dev.nmarsman.expect.assertions.isTrue
import network.marsys.smarthome.domain.unit.percent

val CapabilityMatchingTest by testSuite(
    name = "Capability matching tests",
) {
    test(name = "Capabilities of the same type with equal values should match") {
        expectThat(
            subject = OnOff(current = true)
                .matches(other = OnOff(current = true)),
        ).isTrue()
    }

    test(name = "Capabilities of the same type with different values should not match") {
        expectThat(
            subject = OnOff(current = true)
                .matches(other = OnOff(current = false)),
        ).isFalse()
    }

    test(name = "Capabilities of different types should not match") {
        expectThat(
            subject = OnOff(current = true)
                .matches(other = Brightness(current = 75.percent)),
        ).isFalse()
    }

    test(name = "Capabilities with different contexts should not match") {
        expectThat(
            subject = OnOff(
                current = true,
                context = Channel(1),
            ).matches(
                other = OnOff(
                    current = true,
                    context = Channel(2),
                ),
            ),
        ).isFalse()
    }

    test(name = "Capabilities with equivalent combined contexts should match") {
        expectThat(
            subject = OnOff(
                current = true,
                context = Channel(1) + Endpoint("living-room"),
            ).matches(
                other = OnOff(
                    current = true,
                    context = Endpoint("living-room") + Channel(1),
                ),
            ),
        ).isTrue()
    }
}
