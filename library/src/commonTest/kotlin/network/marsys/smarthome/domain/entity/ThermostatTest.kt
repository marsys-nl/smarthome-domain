package network.marsys.smarthome.domain.entity

import de.infix.testBalloon.framework.core.testSuite
import dev.nmarsman.expect.api.expectThat
import dev.nmarsman.expect.api.expectThrows
import dev.nmarsman.expect.assertions.hasMessage
import dev.nmarsman.expect.assertions.isA
import dev.nmarsman.expect.assertions.isEqualTo
import dev.nmarsman.expect.assertions.isFalse
import dev.nmarsman.expect.assertions.isNull
import dev.nmarsman.expect.assertions.isTrue
import network.marsys.smarthome.domain.TranslationKey
import network.marsys.smarthome.domain.capability.Brightness
import network.marsys.smarthome.domain.capability.Capability
import network.marsys.smarthome.domain.capability.Capability.Companion.optional
import network.marsys.smarthome.domain.capability.Capability.Companion.required
import network.marsys.smarthome.domain.capability.Channel
import network.marsys.smarthome.domain.capability.ChildLock
import network.marsys.smarthome.domain.capability.MeasureDataSize
import network.marsys.smarthome.domain.capability.MeasureLoad
import network.marsys.smarthome.domain.capability.MeasureTemperature
import network.marsys.smarthome.domain.capability.OnOff
import network.marsys.smarthome.domain.capability.ScheduledMode
import network.marsys.smarthome.domain.capability.TargetTemperature
import network.marsys.smarthome.domain.capability.ThermostatMode
import network.marsys.smarthome.domain.capability.ThermostatMode.Mode
import network.marsys.smarthome.domain.capability.ThermostatStatus
import network.marsys.smarthome.domain.capability.WindowDetection
import network.marsys.smarthome.domain.capability.with
import network.marsys.smarthome.domain.entity.Thermostat.TemperatureType
import network.marsys.smarthome.domain.helper.available
import network.marsys.smarthome.domain.unit.celsius
import network.marsys.smarthome.domain.unit.gigabytes
import network.marsys.smarthome.domain.unit.percent
import network.marsys.smarthome.domain.zone.ZoneIdentifier
import kotlin.collections.copy
import kotlin.collections.get
import kotlin.collections.getValue
import kotlin.text.get

val ThermostatTest by testSuite(
    name = "Thermostat tests",
) {
    test(name = "Constructing a thermostat with no zone identifier succeeds") {
        val thermostat = Thermostat(identifier = EntityIdentifier("test.thermostat"))

        expectThat(thermostat)
            .get(Thermostat::zone)
            .isNull()
    }

    test(name = "Constructing a thermostat with a zone identifier succeeds") {
        val zone = ZoneIdentifier("zone.test")

        val thermostat = Thermostat(
            identifier = EntityIdentifier("test.thermostat"),
            zone = zone,
        )

        expectThat(thermostat)
            .get(Thermostat::zone)
            .isEqualTo(zone)
    }

    test(name = "Constructing a thermostat with no naming key uses the default naming key") {
        val entity = Thermostat(
            identifier = EntityIdentifier("test.thermostat"),
        )

        expectThat(entity)
            .get(Entity::naming)
            .get(EntityNaming::key)
            .get(TranslationKey::value)
            .isEqualTo(Thermostat.defaultNamingKey)
    }

    test(name = "Constructing a thermostat with no explicit state uses the unknown state") {
        val entity = Thermostat(
            identifier = EntityIdentifier("test.thermostat"),
        )

        expectThat(entity)
            .get(Entity::state)
            .isA<Entity.State.Unknown>()
    }

    test(name = "Thermostat has the thermostat entity type") {
        val thermostat = Thermostat(identifier = EntityIdentifier("test.thermostat"))

        expectThat(thermostat)
            .get(Thermostat::type)
            .isEqualTo(Thermostat)
    }

    test(name = "Constructing a known state with only required capabilities succeeds") {
        val onOff = OnOff(current = true)
        val mode = ThermostatMode(current = Mode.Heat)
        val status = ThermostatStatus(current = ThermostatStatus.Status.Idle)
        val target = TargetTemperature(current = 20.celsius)
        val current = MeasureTemperature(current = 23.celsius) with TemperatureType.Current

        val state = Thermostat.State.Known(
            onOff = required(onOff),
            mode = required(mode),
            status = required(status),
            temperatures = Thermostat.Temperatures(
                target = required(target),
                current = required(current),
            ),
        )

        expectThat(state.childLock)
            .isA<Capability.Unsupported>()

        expectThat(state.scheduledMode)
            .isA<Capability.Unsupported>()

        expectThat(state.windowDetection)
            .isA<Capability.Unsupported>()

        expectThat(state.temperatures.outdoor)
            .isA<Capability.Unsupported>()

        expectThat(state.capabilities.toSet())
            .isEqualTo(
                expected = setOf(
                    required(onOff),
                    required(mode),
                    required(status),
                    required(target),
                    required(current),
                ),
            )
    }

    testSuite(
        name = "Thermostat implements activatable",
    ) {
        test(name = "Thermostat is active when it is on and heating") {
            val thermostat = Thermostat(
                identifier = EntityIdentifier("test.thermostat"),
                state = Thermostat.known(
                    onOff = required(OnOff(current = true)),
                    status = required(ThermostatStatus(current = ThermostatStatus.Status.Heating)),
                ),
            )

            expectThat(thermostat)
                .get(Thermostat::active)
                .isTrue()
        }

        test(name = "Thermostat is active when it is on and cooling") {
            val thermostat = Thermostat(
                identifier = EntityIdentifier("test.thermostat"),
                state = Thermostat.known(
                    onOff = required(OnOff(current = true)),
                    status = required(ThermostatStatus(current = ThermostatStatus.Status.Cooling)),
                ),
            )

            expectThat(thermostat)
                .get(Thermostat::active)
                .isTrue()
        }

        test(name = "Thermostat is inactive when it is off despite a heating status") {
            val thermostat = Thermostat(
                identifier = EntityIdentifier("test.thermostat"),
                state = Thermostat.known(
                    onOff = required(OnOff(current = false)),
                    status = required(ThermostatStatus(current = ThermostatStatus.Status.Heating)),
                ),
            )

            expectThat(thermostat)
                .get(Thermostat::active)
                .isFalse()
        }

        test(name = "Thermostat is inactive when it is off despite a cooling status") {
            val thermostat = Thermostat(
                identifier = EntityIdentifier("test.thermostat"),
                state = Thermostat.known(
                    onOff = required(OnOff(current = false)),
                    status = required(ThermostatStatus(current = ThermostatStatus.Status.Cooling)),
                ),
            )

            expectThat(thermostat)
                .get(Thermostat::active)
                .isFalse()
        }

        test(name = "Thermostat is inactive when it is on and idle") {
            val thermostat = Thermostat(
                identifier = EntityIdentifier("test.thermostat"),
                state = Thermostat.known(
                    onOff = required(OnOff(current = true)),
                    status = required(ThermostatStatus(current = ThermostatStatus.Status.Idle)),
                ),
            )

            expectThat(thermostat)
                .get(Thermostat::active)
                .isFalse()
        }

        test(name = "Thermostat is inactive when state is unknown") {
            val thermostat = Thermostat(
                identifier = EntityIdentifier("test.thermostat"),
                state = Thermostat.State.Unknown,
            )

            expectThat(thermostat)
                .get(Thermostat::active)
                .isFalse()
        }
    }

    testSuite(
        name = "Getting capability from state",
    ) {
        test(name = "Getting on-off capability from known state succeeds") {
            val state = Thermostat.known(
                onOff = required(OnOff(current = true)),
            )

            expectThat(state)
                .get { get(OnOff) }
                .isA<Capability.Present<OnOff>>()
        }

        test(name = "Getting thermostat mode capability from known state succeeds") {
            val state = Thermostat.known(
                mode = required(ThermostatMode(current = Mode.Auto)),
            )

            expectThat(state)
                .get { get(ThermostatMode) }
                .isA<Capability.Present<ThermostatMode>>()
        }

        test(name = "Getting thermostat status capability from known state succeeds") {
            val status = ThermostatStatus(current = ThermostatStatus.Status.Heating)
            val state = Thermostat.known(
                status = required(status),
            )

            expectThat(state)
                .get { get(ThermostatStatus) }
                .isEqualTo(required(status))
        }

        test(name = "Getting target temperature capability from known state succeeds") {
            val state = Thermostat.known(
                targetTemperature = required(TargetTemperature(current = 21.celsius)),
            )

            expectThat(state)
                .get { get(TargetTemperature) }
                .isA<Capability.Present<TargetTemperature>>()
        }

        test(name = "Getting current temperature capability from known state succeeds") {
            val current = MeasureTemperature(current = 21.celsius) with TemperatureType.Current
            val state = Thermostat.known(
                currentTemperature = required(current),
                outdoorTemperature = optional(MeasureTemperature(current = 10.celsius) with TemperatureType.Outdoor),
            )

            expectThat(state)
                .get { get(MeasureTemperature with TemperatureType.Current) }
                .isEqualTo(required(current))
        }

        test(name = "Getting outdoor temperature capability from known state succeeds") {
            val outdoor = MeasureTemperature(current = 10.celsius) with TemperatureType.Outdoor
            val state = Thermostat.known(
                outdoorTemperature = optional(outdoor),
            )

            expectThat(state)
                .get { get(MeasureTemperature with TemperatureType.Outdoor) }
                .isEqualTo(available(outdoor))
        }

        test(name = "Getting outdoor temperature capability from known state returns null if it is not available") {
            val state = Thermostat.known(
                outdoorTemperature = optional(null),
            )

            expectThat(state)
                .get { get(MeasureTemperature with TemperatureType.Outdoor) }
                .isNull()
        }

        test(name = "Getting child lock capability from known state succeeds") {
            val state = Thermostat.known(
                childLock = optional(ChildLock(current = true)),
            )

            expectThat(state)
                .get { get(ChildLock) }
                .isA<Capability.Present<ChildLock>>()
        }

        test(name = "Getting child lock capability from known state returns null if it is not available") {
            val state = Thermostat.known(
                childLock = optional(null),
            )

            expectThat(state)
                .get { get(ChildLock) }
                .isNull()
        }

        test(name = "Getting scheduled mode capability from known state succeeds") {
            val state = Thermostat.known(
                scheduledMode = optional(ScheduledMode(current = true)),
            )

            expectThat(state)
                .get { get(ScheduledMode) }
                .isA<Capability.Present<ScheduledMode>>()
        }

        test(name = "Getting scheduled mode capability from known state returns null if it is not available") {
            val state = Thermostat.known(
                scheduledMode = optional(null),
            )

            expectThat(state)
                .get { get(ScheduledMode) }
                .isNull()
        }

        test(name = "Getting window detection capability from known state succeeds") {
            val state = Thermostat.known(
                windowDetection = optional(WindowDetection(current = true)),
            )

            expectThat(state)
                .get { get(WindowDetection) }
                .isA<Capability.Present<WindowDetection>>()
        }

        test(name = "Getting window detection capability from known state returns null if it is not available") {
            val state = Thermostat.known(
                windowDetection = optional(null),
            )

            expectThat(state)
                .get { get(WindowDetection) }
                .isNull()
        }

        test(name = "Getting an unknown capability from known state returns null") {
            val state = Thermostat.known()

            expectThat(state)
                .get { get(MeasureLoad) }
                .isNull()
        }
    }

    testSuite(
        name = "Updating state",
    ) {
        test(name = "Updating the on-off capability succeeds without changing status") {
            val update = OnOff(current = false)
            val state = Thermostat.known(
                onOff = required(OnOff(current = true)),
                status = required(ThermostatStatus(current = ThermostatStatus.Status.Heating)),
            )

            val updated = state.updateWith(capability = update)
            val expected = state.copy(
                onOff = required(update),
            )

            expectThat(updated)
                .isEqualTo(expected)
        }

        test(name = "Updating the thermostat mode capability succeeds without changing status") {
            val update = ThermostatMode(current = Mode.Heat)
            val state = Thermostat.known(
                mode = required(ThermostatMode(current = Mode.Auto)),
                status = required(ThermostatStatus(current = ThermostatStatus.Status.Cooling)),
            )

            val updated = state.updateWith(capability = update)
            val expected = state.copy(
                mode = required(update),
            )

            expectThat(updated)
                .isEqualTo(expected)
        }

        test(name = "Updating the thermostat status capability succeeds without changing other capabilities") {
            val update = ThermostatStatus(current = ThermostatStatus.Status.Heating)
            val state = Thermostat.known(
                status = required(ThermostatStatus(current = ThermostatStatus.Status.Idle)),
            )

            val updated = state.updateWith(capability = update)

            expectThat(updated)
                .isEqualTo(state.copy(status = required(update)))
        }

        test(name = "Updating the target temperature capability succeeds without changing status") {
            val update = TargetTemperature(current = 20.celsius)
            val state = Thermostat.known(
                targetTemperature = required(TargetTemperature(current = 30.celsius)),
                status = required(ThermostatStatus(current = ThermostatStatus.Status.Heating)),
            )

            val updated = state.updateWith(capability = update)
            val expected = state.copy(
                temperatures = state.temperatures.copy(
                    target = required(update),
                ),
            )

            expectThat(updated)
                .isEqualTo(expected)
        }

        test(name = "Updating the current temperature capability succeeds without changing status") {
            val update = MeasureTemperature(current = 15.celsius) with TemperatureType.Current
            val state = Thermostat.known(
                currentTemperature = required(MeasureTemperature(current = 30.celsius) with TemperatureType.Current),
                status = required(ThermostatStatus(current = ThermostatStatus.Status.Idle)),
            )

            val updated = state.updateWith(capability = update)
            val expected = state.copy(
                temperatures = state.temperatures.copy(
                    current = required(update),
                ),
            )

            expectThat(updated)
                .isEqualTo(expected)
        }

        test(name = "Updating the outdoor temperature capability succeeds when it is available") {
            val update = MeasureTemperature(current = 25.celsius) with TemperatureType.Outdoor
            val state = Thermostat.known(
                outdoorTemperature = optional(MeasureTemperature(current = 30.celsius) with TemperatureType.Outdoor),
            )

            val updated = state.updateWith(capability = update)
            val expected = state.copy(
                temperatures = state.temperatures.copy(
                    outdoor = optional(update),
                ),
            )

            expectThat(updated)
                .isEqualTo(expected)
        }

        test(name = "Updating the outdoor temperature capability keeps the capability as unsupported") {
            val update = MeasureTemperature(current = 25.celsius) with TemperatureType.Outdoor
            val state = Thermostat.known(
                outdoorTemperature = optional(null),
            )

            val updated = state.updateWith(capability = update)

            expectThat(updated)
                .isEqualTo(state)
        }

        test(name = "Updating the measure temperature capability without context fails") {
            val update = MeasureTemperature(current = 35.celsius)
            val state = Thermostat.known()

            expectThrows<IllegalStateException> { state.updateWith(capability = update) }
                .hasMessage("Context is required for 'measure temperature' capability")
        }

        test(name = "Updating the child lock capability succeeds when it is available") {
            val update = ChildLock(current = false)
            val state = Thermostat.known(
                childLock = optional(ChildLock(current = true)),
            )

            val updated = state.updateWith(capability = update)
            val expected = state.copy(
                childLock = optional(update),
            )

            expectThat(updated)
                .isEqualTo(expected)
        }

        test(name = "Updating the child lock capability keeps the capability as unsupported") {
            val update = ChildLock(current = false)
            val state = Thermostat.known(
                childLock = optional(null),
            )

            val updated = state.updateWith(capability = update)

            expectThat(updated)
                .isEqualTo(state)
        }

        test(name = "Updating the scheduled mode capability succeeds when it is available") {
            val update = ScheduledMode(current = false)
            val state = Thermostat.known(
                scheduledMode = optional(ScheduledMode(current = true)),
            )

            val updated = state.updateWith(capability = update)
            val expected = state.copy(
                scheduledMode = optional(update),
            )

            expectThat(updated)
                .isEqualTo(expected)
        }

        test(name = "Updating the scheduled mode capability keeps the capability as unsupported") {
            val update = ScheduledMode(current = false)
            val state = Thermostat.known(
                scheduledMode = optional(null),
            )

            val updated = state.updateWith(capability = update)

            expectThat(updated)
                .isEqualTo(state)
        }

        test(name = "Updating the window detection capability succeeds when it is available") {
            val update = WindowDetection(current = false)
            val state = Thermostat.known(
                windowDetection = optional(WindowDetection(current = true)),
            )

            val updated = state.updateWith(capability = update)
            val expected = state.copy(
                windowDetection = optional(update),
            )

            expectThat(updated)
                .isEqualTo(expected)
        }

        test(name = "Updating the window detection capability keeps the capability as unsupported") {
            val update = WindowDetection(current = false)
            val state = Thermostat.known(
                windowDetection = optional(null),
            )

            val updated = state.updateWith(capability = update)

            expectThat(updated)
                .isEqualTo(state)
        }

        test(name = "Updating an unsupported capability throws an exception") {
            val update = MeasureLoad(current = 50.percent)
            val state = Thermostat.known()

            expectThrows<IllegalStateException> { state.updateWith(capability = update) }
                .hasMessage("Unsupported 'MeasureLoad' capability provided for 'Thermostat.State.Known'")
        }

        test(name = "Updating a child lock capability with an invalid context fails") {
            val state = Thermostat.known()

            val update = ChildLock(
                current = false,
                context = Channel(1),
            )

            expectThrows<IllegalStateException> {
                state.updateWith(capability = update)
            }
        }

        test(name = "Updating an on-off capability with an invalid context fails") {
            val state = Thermostat.known()

            val update = OnOff(
                current = false,
                context = Channel(1),
            )

            expectThrows<IllegalStateException> {
                state.updateWith(capability = update)
            }
        }

        test(name = "Updating a measure temperature capability with an invalid context fails") {
            val state = Thermostat.known()

            val update = MeasureTemperature(
                current = 21.celsius,
                context = Channel(1),
            )

            expectThrows<IllegalStateException> {
                state.updateWith(capability = update)
            }
        }

        test(name = "Updating a scheduled mode capability with an invalid context fails") {
            val state = Thermostat.known()

            val update = ScheduledMode(
                current = true,
                context = Channel(1),
            )

            expectThrows<IllegalStateException> {
                state.updateWith(capability = update)
            }
        }

        test(name = "Updating a target temperature capability with an invalid context fails") {
            val state = Thermostat.known()

            val update = TargetTemperature(
                current = 21.celsius,
                context = Channel(1),
            )

            expectThrows<IllegalStateException> {
                state.updateWith(capability = update)
            }
        }

        test(name = "Updating a thermostat mode capability with an invalid context fails") {
            val state = Thermostat.known()

            val update = ThermostatMode(
                current = Mode.Auto,
                context = Channel(1),
            )

            expectThrows<IllegalStateException> {
                state.updateWith(capability = update)
            }
        }

        test(name = "Updating a thermostat status capability with an invalid context fails") {
            val state = Thermostat.known()

            val update = ThermostatStatus(current = ThermostatStatus.Status.Heating) with Channel(1)

            expectThrows<IllegalStateException> {
                state.updateWith(capability = update)
            }
        }

        test(name = "Updating a window detection capability with an invalid context fails") {
            val state = Thermostat.known()

            val update = WindowDetection(
                current = true,
                context = Channel(1),
            )

            expectThrows<IllegalStateException> {
                state.updateWith(capability = update)
            }
        }
    }

    testSuite(
        name = "Capability context validation",
    ) {
        test(name = "Creating a thermostat with a contextual child lock capability should fail") {
            expectThrows<IllegalArgumentException> {
                Thermostat.known(
                    childLock = optional(ChildLock(current = true) with Channel(1)),
                )
            }
        }

        test(name = "Creating a thermostat with a contextual mode capability should fail") {
            expectThrows<IllegalArgumentException> {
                Thermostat.known(
                    mode = required(ThermostatMode(current = Mode.Heat) with Channel(1)),
                )
            }
        }

        test(name = "Creating a thermostat with a contextual on off capability should fail") {
            expectThrows<IllegalArgumentException> {
                Thermostat.known(
                    onOff = required(OnOff(current = true) with Channel(1)),
                )
            }
        }

        test(name = "Creating a thermostat with a contextual scheduled mode capability should fail") {
            expectThrows<IllegalArgumentException> {
                Thermostat.known(
                    scheduledMode = optional(ScheduledMode(current = true) with Channel(1)),
                )
            }
        }

        test(name = "Creating a thermostat with a contextual status capability should fail") {
            expectThrows<IllegalArgumentException> {
                Thermostat.known(
                    status = required(ThermostatStatus(current = ThermostatStatus.Status.Heating) with Channel(1)),
                )
            }
        }

        test(name = "Creating a thermostat with a contextual target temperature capability should fail") {
            expectThrows<IllegalArgumentException> {
                Thermostat.known(
                    targetTemperature = required(TargetTemperature(current = 20.celsius) with Channel(1)),
                )
            }
        }

        test(name = "Creating a thermostat with a contextual window detection capability should fail") {
            expectThrows<IllegalArgumentException> {
                Thermostat.known(
                    windowDetection = optional(WindowDetection(current = true) with Channel(1)),
                )
            }
        }

        test(name = "Creating a thermostat with a different contextual current temperature capability should fail") {
            expectThrows<IllegalArgumentException> {
                Thermostat.known(
                    currentTemperature = required(MeasureTemperature(current = 23.celsius) with Channel(1)),
                )
            }
        }

        test(name = "Creating a thermostat with a different contextual outdoor temperature capability should fail") {
            expectThrows<IllegalArgumentException> {
                Thermostat.known(
                    outdoorTemperature = optional(MeasureTemperature(current = 23.celsius) with Channel(1)),
                )
            }
        }

        test(name = "Copying a thermostat with an invalid capability context should fail") {
            val state = Thermostat.known()

            expectThrows<IllegalArgumentException> {
                state.copy(
                    onOff = required(
                        value = OnOff(current = false) with Channel(1),
                    ),
                )
            }
        }
    }
}

private fun Thermostat.Companion.known(
    onOff: Capability.Required<OnOff> = required(OnOff(current = true)),
    mode: Capability.Required<ThermostatMode> = required(ThermostatMode(current = Mode.Heat)),
    status: Capability.Required<ThermostatStatus> =
        required(ThermostatStatus(current = ThermostatStatus.Status.Idle)),
    targetTemperature: Capability.Required<TargetTemperature> = required(TargetTemperature(current = 20.celsius)),
    currentTemperature: Capability.Required<MeasureTemperature> =
        required(MeasureTemperature(current = 23.celsius) with TemperatureType.Current),
    outdoorTemperature: Capability.Optional<MeasureTemperature> = optional(null),
    childLock: Capability.Optional<ChildLock> = optional(ChildLock(current = true)),
    scheduledMode: Capability.Optional<ScheduledMode> = optional(ScheduledMode(current = true)),
    windowDetection: Capability.Optional<WindowDetection> = optional(WindowDetection(current = true)),
) = Thermostat.State.Known(
    onOff = onOff,
    mode = mode,
    status = status,
    temperatures = Thermostat.Temperatures(
        target = targetTemperature,
        current = currentTemperature,
        outdoor = outdoorTemperature,
    ),
    childLock = childLock,
    scheduledMode = scheduledMode,
    windowDetection = windowDetection,
)
