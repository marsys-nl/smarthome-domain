package network.marsys.smarthome.domain.capability

import de.infix.testBalloon.framework.core.testSuite
import dev.nmarsman.expect.api.expectThat
import dev.nmarsman.expect.assertions.isA
import dev.nmarsman.expect.assertions.isEqualTo
import network.marsys.smarthome.domain.unit.percent

val MeasureLoadTest by testSuite(
    name = "Measure load capability tests",
) {
    test(name = "Updating measure load should only change its current value") {
        val capability = MeasureLoad(
            current = 50.percent,
            context = Example,
        )

        val updated = capability.updateWith(
            capability = MeasureLoad(
                current = 25.percent,
                context = Example,
            ),
        )

        expectThat(subject = updated)
            .with(MeasureLoad::current) { isEqualTo(25.percent) }
            .with(MeasureLoad::context) { isEqualTo(Example) }
    }

    test(name = "Measure load capability can be created with default context") {
        expectThat(MeasureLoad(current = 50.percent))
            .get(MeasureLoad::context)
            .isA<Capability.Context.Empty>()
    }

    test(name = "Measure load capability can be associated with a context") {
        expectThat(MeasureLoad(current = 50.percent) with Example)
            .get(MeasureLoad::context)
            .isA<Example>()
    }

    test(name = "Measure load capability is of the correct type") {
        expectThat(MeasureLoad(current = 50.percent))
            .get(MeasureLoad::type)
            .isEqualTo(MeasureLoad)
    }

    test(name = "Measure load capability is always read-only") {
        expectThat(MeasureLoad(current = 50.percent))
            .get(MeasureLoad::control)
            .isEqualTo(Capability.Control.ReadOnly)
    }
}
