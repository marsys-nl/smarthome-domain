package network.marsys.smarthome.domain.capability

import de.infix.testBalloon.framework.core.testSuite
import dev.nmarsman.expect.api.expectThat
import dev.nmarsman.expect.assertions.isA
import dev.nmarsman.expect.assertions.isEqualTo
import network.marsys.smarthome.domain.unit.gigabytes

val MeasureDataSizeTest by testSuite(
    name = "Measure data size capability tests",
) {
    test(name = "Updating measure data size should only change its current value") {
        val capability = MeasureDataSize(
            current = 50.gigabytes,
            context = Example,
        )

        val updated = capability.updateWith(
            capability = MeasureDataSize(
                current = 25.gigabytes,
                context = Example,
            ),
        )

        expectThat(subject = updated)
            .with(MeasureDataSize::current) { isEqualTo(25.gigabytes) }
            .with(MeasureDataSize::context) { isEqualTo(Example) }
    }

    test(name = "Measure data size capability can be created with default context") {
        expectThat(MeasureDataSize(current = 50.gigabytes))
            .get(MeasureDataSize::context)
            .isA<Capability.Context.Empty>()
    }

    test(name = "Measure data size capability can be associated with a context") {
        expectThat(MeasureDataSize(current = 50.gigabytes) with Example)
            .get(MeasureDataSize::context)
            .isA<Example>()
    }

    test(name = "Measure data size capability is of the correct type") {
        expectThat(MeasureDataSize(current = 50.gigabytes))
            .get(MeasureDataSize::type)
            .isEqualTo(MeasureDataSize)
    }

    test(name = "Measure data size capability is always read-only") {
        expectThat(MeasureDataSize(current = 50.gigabytes))
            .get(MeasureDataSize::control)
            .isEqualTo(Capability.Control.ReadOnly)
    }
}
