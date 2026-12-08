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
import network.marsys.smarthome.domain.capability.Capability.Companion.required
import network.marsys.smarthome.domain.capability.Channel
import network.marsys.smarthome.domain.capability.MeasureLoad
import network.marsys.smarthome.domain.capability.OnOff
import network.marsys.smarthome.domain.unit.percent
import network.marsys.smarthome.domain.zone.ZoneIdentifier

val SmartLockTest by testSuite(
    name = "SmartLock tests",
) {
    test(name = "Constructing a smart lock with no zone identifier succeeds") {
        val lock = SmartLock(identifier = EntityIdentifier("test.lock"))

        expectThat(lock)
            .get(SmartLock::zone)
            .isNull()
    }

    test(name = "Constructing a smart lock with a zone identifier succeeds") {
        val lock = SmartLock(
            identifier = EntityIdentifier("test.lock"),
            zone = ZoneIdentifier("zone.test"),
        )

        expectThat(lock)
            .get(SmartLock::zone)
            .isA<ZoneIdentifier>()
    }

    test(name = "Constructing a smart-lock with no naming key uses the default naming key") {
        val entity = SmartLock(
            identifier = EntityIdentifier("test.smart-lock"),
        )

        expectThat(entity)
            .get(Entity::naming)
            .get(EntityNaming::key)
            .get(TranslationKey::value)
            .isEqualTo(SmartLock.defaultNamingKey)
    }

    test(name = "Constructing a smart-lock with no explicit state uses the unknown state") {
        val entity = SmartLock(
            identifier = EntityIdentifier("test.smart-lock"),
        )

        expectThat(entity)
            .get(Entity::state)
            .isA<Entity.State.Unknown>()
    }

    testSuite(
        name = "SmartLock implements activatable",
    ) {
        test(name = "SmartLock is active when state is known and on-off capability is on") {
            val lock = SmartLock(
                identifier = EntityIdentifier("test.smart-lock"),
                state = SmartLock.State.Known(
                    onOff = required(OnOff(current = true)),
                ),
            )

            expectThat(lock)
                .get(SmartLock::active)
                .isTrue()
        }

        test(name = "SmartLock is inactive when state is unknown") {
            val lock = SmartLock(
                identifier = EntityIdentifier("test.smart-lock"),
                state = SmartLock.State.Unknown,
            )

            expectThat(lock)
                .get(SmartLock::active)
                .isFalse()
        }

        test(name = "SmartLock is inactive when state is known and on-off capability is off") {
            val lock = SmartLock(
                identifier = EntityIdentifier("test.smart-lock"),
                state = SmartLock.State.Known(
                    onOff = required(OnOff(current = false)),
                ),
            )

            expectThat(lock)
                .get(SmartLock::active)
                .isFalse()
        }
    }

    testSuite(
        name = "Getting capability from state",
    ) {
        test(name = "Getting on-off capability from known state succeeds") {
            val state = SmartLock.State.Known(
                onOff = required(OnOff(current = true)),
            )

            expectThat(state)
                .get { get(OnOff) }
                .isA<Capability.Present<OnOff>>()
        }

        test(name = "Getting an unknown capability from known state returns null") {
            val state = SmartLock.State.Known(
                onOff = required(OnOff(current = true)),
            )

            expectThat(state)
                .get { get(Brightness) }
                .isNull()
        }
    }

    testSuite(
        name = "Updating state",
    ) {
        test(name = "Updating the on-off capability succeeds") {
            val update = OnOff(current = false)
            val state = SmartLock.State.Known(
                onOff = required(OnOff(current = true)),
            )

            val updated = state.updateWith(capability = update)

            expectThat(updated)
                .isEqualTo(state.copy(onOff = state.onOff.updateWith(capability = update)))
        }

        test(name = "Updating an unsupported capability throws an exception") {
            val update = MeasureLoad(current = 50.percent)
            val state = SmartLock.State.Known(
                onOff = required(OnOff(current = true)),
            )

            expectThrows<IllegalStateException> { state.updateWith(capability = update) }
                .hasMessage("Unsupported 'MeasureLoad' capability provided for 'SmartLock.State.Known'")
        }

        test(name = "Updating an on-off capability with an invalid context fails") {
            val state = SmartLock.State.Known(
                onOff = required(OnOff(current = true)),
            )

            val update = OnOff(
                current = false,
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
        test(name = "Creating a smart lock with a contextual on off capability should fail") {
            expectThrows<IllegalArgumentException> {
                SmartLock.State.Known(
                    onOff = required(OnOff(current = true) with Channel(1)),
                )
            }
        }

        test(name = "Copying a smart lock with an invalid capability context should fail") {
            val state = SmartLock.State.Known(
                onOff = required(OnOff(current = true)),
            )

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
