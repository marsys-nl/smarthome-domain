package network.marsys.smarthome.domain.capability

import de.infix.testBalloon.framework.core.testSuite
import dev.nmarsman.expect.api.expectThat
import dev.nmarsman.expect.assertions.isA
import dev.nmarsman.expect.assertions.isEqualTo
import network.marsys.smarthome.domain.unit.watts

val MeasurePowerTest by testSuite(
    name = "Measure power capability tests",
) {
    test(name = "Updating measure power should only change its current value") {
        val capability = MeasurePower(
            current = 100.watts,
            context = Example,
        )

        val updated = capability.updateWith(
            capability = MeasurePower(
                current = 250.watts,
                context = Example,
            ),
        )

        expectThat(subject = updated)
            .with(MeasurePower::current) { isEqualTo(250.watts) }
            .with(MeasurePower::context) { isEqualTo(Example) }
    }

    test(name = "Measure power capability can be created with default context") {
        expectThat(MeasurePower(current = 100.watts))
            .get(MeasurePower::context)
            .isA<Capability.Context.Empty>()
    }

    test(name = "Measure power capability can be associated with a context") {
        expectThat(MeasurePower(current = 100.watts) with Example)
            .get(MeasurePower::context)
            .isA<Example>()
    }

    test(name = "Measure power capability is of the correct type") {
        expectThat(MeasurePower(current = 100.watts))
            .get(MeasurePower::type)
            .isEqualTo(MeasurePower)
    }

    test(name = "Measure power capability is always read-only") {
        expectThat(MeasurePower(current = 100.watts))
            .get(MeasurePower::control)
            .isEqualTo(Capability.Control.ReadOnly)
    }

    test(name = "Measure power capability supports zero power") {
        expectThat(MeasurePower(current = 0.watts))
            .get(MeasurePower::current)
            .isEqualTo(0.watts)
    }

    test(name = "Measure power capability supports negative power") {
        expectThat(MeasurePower(current = (-100).watts))
            .get(MeasurePower::current)
            .isEqualTo((-100).watts)
    }
}
