package network.marsys.smarthome.domain.capability

import de.infix.testBalloon.framework.core.testSuite
import dev.nmarsman.expect.api.expectThat
import dev.nmarsman.expect.assertions.isA
import dev.nmarsman.expect.assertions.isEqualTo
import network.marsys.smarthome.domain.unit.wattHours

val MeasureEnergyTest by testSuite(
    name = "Measure energy capability tests",
) {
    test(name = "Updating measure energy should only change its current value") {
        val capability = MeasureEnergy(
            current = 100.wattHours,
            context = Example,
        )

        val updated = capability.updateWith(
            capability = MeasureEnergy(
                current = 250.wattHours,
                context = Example,
            ),
        )

        expectThat(subject = updated)
            .with(MeasureEnergy::current) { isEqualTo(250.wattHours) }
            .with(MeasureEnergy::context) { isEqualTo(Example) }
    }

    test(name = "Measure energy capability can be created with default context") {
        expectThat(MeasureEnergy(current = 100.wattHours))
            .get(MeasureEnergy::context)
            .isA<Capability.Context.Empty>()
    }

    test(name = "Measure energy capability can be associated with a context") {
        expectThat(MeasureEnergy(current = 100.wattHours) with Example)
            .get(MeasureEnergy::context)
            .isA<Example>()
    }

    test(name = "Measure energy capability is of the correct type") {
        expectThat(MeasureEnergy(current = 100.wattHours))
            .get(MeasureEnergy::type)
            .isEqualTo(MeasureEnergy)
    }

    test(name = "Measure energy capability is always read-only") {
        expectThat(MeasureEnergy(current = 100.wattHours))
            .get(MeasureEnergy::control)
            .isEqualTo(Capability.Control.ReadOnly)
    }

    test(name = "Measure energy capability supports zero energy") {
        expectThat(MeasureEnergy(current = 0.wattHours))
            .get(MeasureEnergy::current)
            .isEqualTo(0.wattHours)
    }

    test(name = "Measure energy capability can be updated to a lower value") {
        val capability = MeasureEnergy(
            current = 250.wattHours,
        )

        val updated = capability.updateWith(
            capability = MeasureEnergy(
                current = 100.wattHours,
            ),
        )

        expectThat(subject = updated)
            .get(MeasureEnergy::current)
            .isEqualTo(100.wattHours)
    }
}
