package network.marsys.smarthome.domain.capability

import de.infix.testBalloon.framework.core.testSuite
import dev.nmarsman.expect.api.expectThat
import dev.nmarsman.expect.api.expectThrows
import dev.nmarsman.expect.assertions.isTrue
import network.marsys.smarthome.domain.unit.celsius
import network.marsys.smarthome.domain.unit.percent

val CapabilityUpdateTest by testSuite(
    name = "Capability update tests",
) {
    test(name = "Updating a required capability should only change its current value") {
        val capability = Capability.required(
            value = TargetTemperature(
                current = 18.celsius,
                control = Capability.Control.ReadOnly,
                configuration = TargetTemperature.Configuration(
                    range = 4.celsius..35.celsius,
                ),
            ),
            origin = Capability.Origin.Computed,
        )

        val updated = capability.updateWith(
            capability = TargetTemperature(
                current = 21.celsius,
                control = Capability.Control.Controllable,
                configuration = TargetTemperature.Configuration(
                    range = 5.celsius..30.celsius,
                ),
            ),
        )

        expectThat(
            subject = updated == capability.copy(
                value = capability.value.copy(
                    current = 21.celsius,
                ),
            ),
        ).isTrue()
    }

    test(name = "Updating an available capability should only change its current value") {
        val capability = Capability.Available(
            value = TargetTemperature(
                current = 18.celsius,
                control = Capability.Control.ReadOnly,
                configuration = TargetTemperature.Configuration(
                    range = 4.celsius..35.celsius,
                ),
            ),
            origin = Capability.Origin.Computed,
        )

        val updated = capability.updateWith(
            capability = TargetTemperature(
                current = 21.celsius,
                control = Capability.Control.Controllable,
                configuration = TargetTemperature.Configuration(
                    range = 5.celsius..30.celsius,
                ),
            ),
        )

        expectThat(
            subject = updated == capability.copy(
                value = capability.value.copy(
                    current = 21.celsius,
                ),
            ),
        ).isTrue()
    }

    test(name = "Updating an unsupported capability should leave it unsupported") {
        val capability: Capability.Optional<OnOff> =
            Capability.Unsupported

        val updated = capability.updateWith(
            capability = OnOff(current = true),
        )

        expectThat(
            subject = updated == Capability.Unsupported,
        ).isTrue()
    }

    test(name = "Updating a capability with a different type should throw an exception") {
        val capability = OnOff(current = true)

        expectThrows<IllegalArgumentException> {
            capability.updateWith(
                capability = Brightness(current = 75.percent),
            )
        }
    }

    test(name = "Updating a capability with a different context should throw an exception") {
        val capability = OnOff(
            current = true,
            context = Channel(1),
        )

        expectThrows<IllegalArgumentException> {
            capability.updateWith(
                capability = OnOff(
                    current = false,
                    context = Channel(2),
                ),
            )
        }
    }

    test(name = "Updating a capability with a value outside its configured range should throw an exception") {
        val capability = TargetTemperature(
            current = 20.celsius,
            configuration = TargetTemperature.Configuration(
                range = 5.celsius..30.celsius,
            ),
        )

        expectThrows<IllegalArgumentException> {
            capability.updateWith(
                capability = TargetTemperature(
                    current = 35.celsius,
                    configuration = TargetTemperature.Configuration(
                        range = 5.celsius..35.celsius,
                    ),
                ),
            )
        }
    }

    test(name = "Updating a capability with a different configuration should preserve its configuration") {
        val capability = TargetTemperature(
            current = 20.celsius,
            configuration = TargetTemperature.Configuration(
                range = 5.celsius..35.celsius,
            ),
        )

        val updated = capability.updateWith(
            capability = TargetTemperature(
                current = 21.celsius,
                configuration = TargetTemperature.Configuration(
                    range = 5.celsius..30.celsius,
                ),
            ),
        )

        expectThat(
            subject = updated == capability.copy(
                current = 21.celsius,
            ),
        ).isTrue()
    }

    test(name = "Updating a read-only capability should be allowed") {
        val capability = MeasureLoad(
            current = 25.percent,
        )

        val updated = capability.updateWith(
            capability = MeasureLoad(current = 50.percent),
        )

        expectThat(
            subject = updated == capability.copy(
                current = 50.percent,
            ),
        ).isTrue()

        expectThat(
            subject = updated.control == Capability.Control.ReadOnly,
        ).isTrue()
    }

    test(name = "Updating a capability with a different control should preserve its control") {
        val capability = OnOff(
            current = false,
            control = Capability.Control.ReadOnly,
        )

        val updated = capability.updateWith(
            capability = OnOff(
                current = true,
                control = Capability.Control.Controllable,
            ),
        )

        expectThat(
            subject = updated == capability.copy(
                current = true,
            ),
        ).isTrue()
    }
}
