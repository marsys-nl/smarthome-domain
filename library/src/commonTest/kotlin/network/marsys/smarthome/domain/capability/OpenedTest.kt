package network.marsys.smarthome.domain.capability

import de.infix.testBalloon.framework.core.testSuite
import dev.nmarsman.expect.api.expectThat
import dev.nmarsman.expect.assertions.isA
import dev.nmarsman.expect.assertions.isEqualTo

val OpenedTest by testSuite(
    name = "Opened capability tests",
) {
    test(name = "Updating opened should only change its current value") {
        val capability = Opened(
            current = true,
            context = Example,
        )

        val updated = capability.updateWith(
            capability = Opened(
                current = false,
                context = Example,
            ),
        )

        expectThat(subject = updated)
            .with(Opened::current) { isEqualTo(false) }
            .with(Opened::context) { isEqualTo(Example) }
    }

    test(name = "Opened capability can be created with default context") {
        expectThat(Opened(current = true))
            .get(Opened::context)
            .isA<Capability.Context.Empty>()
    }

    test(name = "Opened capability can be associated with a context") {
        expectThat(Opened(current = true) with Example)
            .get(Opened::context)
            .isA<Example>()
    }

    test(name = "Opened capability is of the correct type") {
        expectThat(Opened(current = true))
            .get(Opened::type)
            .isEqualTo(Opened)
    }

    test(name = "Opened capability is always read-only") {
        expectThat(Opened(current = true))
            .get(Opened::control)
            .isEqualTo(Capability.Control.ReadOnly)
    }
}
