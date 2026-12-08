package network.marsys.smarthome.domain.capability

import de.infix.testBalloon.framework.core.testSuite
import dev.nmarsman.expect.api.expectThat
import dev.nmarsman.expect.api.expectThrows
import dev.nmarsman.expect.assertions.hasMessage
import dev.nmarsman.expect.assertions.isA
import dev.nmarsman.expect.assertions.isEqualTo
import dev.nmarsman.expect.assertions.isTrue
import network.marsys.smarthome.domain.capability.ThermostatMode.Mode
import network.marsys.smarthome.domain.capability.ThermostatStatus.Status
import network.marsys.smarthome.domain.unit.celsius

val ThermostatStatusTest by testSuite(
    name = "Thermostat status capability tests",
) {
    test(name = "Updating scheduled mode should only change its current value") {
        val capability = ThermostatStatus(
            current = Status.Idle,
            context = Example,
            control = Capability.Control.ReadOnly,
        )

        val updated = capability.updateWith(
            capability = ThermostatStatus(
                current = Status.Off,
                context = Example,
                control = Capability.Control.Controllable,
            ),
        )

        expectThat(subject = updated)
            .with(ThermostatStatus::current) { isEqualTo(Status.Off) }
            .with(ThermostatStatus::context) { isEqualTo(Example) }
            .with(ThermostatStatus::control) { isEqualTo(Capability.Control.ReadOnly) }
    }

    test(name = "Thermostat status capability can be created with default context") {
        expectThat(ThermostatStatus(current = Status.Idle))
            .get(ThermostatStatus::context)
            .isA<Capability.Context.Empty>()
    }

    test(name = "Thermostat status capability can be associated with a context") {
        expectThat(ThermostatStatus(current = Status.Idle) with Example)
            .get(ThermostatStatus::context)
            .isA<Example>()
    }

    test(name = "Thermostat status capability is of the correct type") {
        expectThat(ThermostatStatus(current = Status.Idle))
            .get(ThermostatStatus::type)
            .isEqualTo(ThermostatStatus)
    }
}
