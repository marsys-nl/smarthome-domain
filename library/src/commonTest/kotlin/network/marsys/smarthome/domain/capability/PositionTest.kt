package network.marsys.smarthome.domain.capability

import de.infix.testBalloon.framework.core.testSuite
import dev.nmarsman.expect.api.expectThat
import dev.nmarsman.expect.assertions.isA
import dev.nmarsman.expect.assertions.isEqualTo
import network.marsys.smarthome.domain.unit.percent

val PositionTest by testSuite(
    name = "Position capability tests",
) {
    test(name = "Updating position should only change its current value") {
        val capability = Position(
            current = 50.percent,
            context = Example,
        )

        val updated = capability.updateWith(
            capability = Position(
                current = 25.percent,
                context = Example,
            ),
        )

        expectThat(subject = updated)
            .with(Position::current) { isEqualTo(25.percent) }
            .with(Position::context) { isEqualTo(Example) }
    }

    test(name = "Position capability can be created with default context") {
        expectThat(Position(current = 50.percent))
            .get(Position::context)
            .isA<Capability.Context.Empty>()
    }

    test(name = "Position capability can be associated with a context") {
        expectThat(Position(current = 50.percent) with Example)
            .get(Position::context)
            .isA<Example>()
    }

    test(name = "Position capability is of the correct type") {
        expectThat(Position(current = 50.percent))
            .get(Position::type)
            .isEqualTo(Position)
    }

    test(name = "Position capability is always read-only") {
        expectThat(Position(current = 50.percent))
            .get(Position::control)
            .isEqualTo(Capability.Control.ReadOnly)
    }
}
