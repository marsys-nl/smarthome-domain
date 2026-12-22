package network.marsys.smarthome.domain.capability

import de.infix.testBalloon.framework.core.testSuite
import dev.nmarsman.expect.api.expectThat
import dev.nmarsman.expect.assertions.isA
import dev.nmarsman.expect.assertions.isEqualTo
import network.marsys.smarthome.domain.unit.celsius

val MeasureTemperatureTest by testSuite(
    name = "Measure temperature capability tests",
) {
    test(name = "Updating measure temperature should only change its current value") {
        val capability = MeasureTemperature(
            current = 50.celsius,
            context = Example,
        )

        val updated = capability.updateWith(
            capability = MeasureTemperature(
                current = 25.celsius,
                context = Example,
            ),
        )

        expectThat(subject = updated)
            .with(MeasureTemperature::current) { isEqualTo(25.celsius) }
            .with(MeasureTemperature::context) { isEqualTo(Example) }
    }

    test(name = "Measure temperature capability can be created with default context") {
        expectThat(MeasureTemperature(current = 50.celsius))
            .get(MeasureTemperature::context)
            .isA<Capability.Context.Empty>()
    }

    test(name = "Measure temperature capability can be associated with a context") {
        expectThat(MeasureTemperature(current = 50.celsius) with Example)
            .get(MeasureTemperature::context)
            .isA<Example>()
    }

    test(name = "Measure temperature capability is of the correct type") {
        expectThat(MeasureTemperature(current = 50.celsius))
            .get(MeasureTemperature::type)
            .isEqualTo(MeasureTemperature)
    }

    test(name = "Measure temperature capability is always read-only") {
        expectThat(MeasureTemperature(current = 50.celsius))
            .get(MeasureTemperature::control)
            .isEqualTo(Capability.Control.ReadOnly)
    }
}
