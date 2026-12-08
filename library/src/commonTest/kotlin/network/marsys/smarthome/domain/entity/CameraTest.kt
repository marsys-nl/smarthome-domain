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
import network.marsys.smarthome.domain.capability.MeasureLoad
import network.marsys.smarthome.domain.capability.OnOff
import network.marsys.smarthome.domain.unit.percent
import network.marsys.smarthome.domain.zone.ZoneIdentifier

val CameraTest by testSuite(
    name = "Camera tests",
) {
    test(name = "Constructing a camera with no zone identifier succeeds") {
        val camera = Camera(identifier = EntityIdentifier("test.camera"))

        expectThat(camera)
            .get(Camera::zone)
            .isNull()
    }

    test(name = "Constructing a camera with a zone identifier succeeds") {
        val camera = Camera(
            identifier = EntityIdentifier("test.camera"),
            zone = ZoneIdentifier("zone.test"),
        )

        expectThat(camera)
            .get(Camera::zone)
            .isA<ZoneIdentifier>()
    }

    test(name = "Constructing a camera with no naming key uses the default naming key") {
        val entity = Camera(
            identifier = EntityIdentifier("test.camera"),
        )

        expectThat(entity)
            .get(Entity::naming)
            .get(EntityNaming::key)
            .get(TranslationKey::value)
            .isEqualTo(Camera.defaultNamingKey)
    }

    test(name = "Constructing a camera with no explicit state uses the unknown state") {
        val entity = Camera(
            identifier = EntityIdentifier("test.camera"),
        )

        expectThat(entity)
            .get(Entity::state)
            .isA<Entity.State.Unknown>()
    }

    testSuite(
        name = "Camera implements activatable",
    ) {
        test(name = "Camera is active when state is known and on-off capability is on") {
            val camera = Camera(
                identifier = EntityIdentifier("test.camera"),
                state = Camera.State.Known(
                    onOff = required(OnOff(current = true)),
                ),
            )

            expectThat(camera)
                .get(Camera::active)
                .isTrue()
        }

        test(name = "Camera is inactive when state is unknown") {
            val camera = Camera(
                identifier = EntityIdentifier("test.camera"),
                state = Camera.State.Unknown,
            )

            expectThat(camera)
                .get(Camera::active)
                .isFalse()
        }

        test(name = "Camera is inactive when state is known and on-off capability is off") {
            val camera = Camera(
                identifier = EntityIdentifier("test.camera"),
                state = Camera.State.Known(
                    onOff = required(OnOff(current = false)),
                ),
            )

            expectThat(camera)
                .get(Camera::active)
                .isFalse()
        }
    }

    testSuite(
        name = "Getting capability from state",
    ) {
        test(name = "Getting on-off capability from known state succeeds") {
            val state = Camera.State.Known(
                onOff = required(OnOff(current = true)),
            )

            expectThat(state)
                .get { get(OnOff) }
                .isA<Capability.Present<OnOff>>()
        }

        test(name = "Getting an unknown capability from known state returns null") {
            val state = Camera.State.Known(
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
            val state = Camera.State.Known(
                onOff = required(OnOff(current = true)),
            )

            val updated = state.updateWith(capability = update)

            expectThat(updated)
                .isEqualTo(state.copy(onOff = state.onOff.updateWith(capability = update)))
        }

        test(name = "Updating an unsupported capability throws an exception") {
            val update = MeasureLoad(current = 50.percent)
            val state = Camera.State.Known(
                onOff = required(OnOff(current = true)),
            )

            expectThrows<IllegalStateException> { state.updateWith(capability = update) }
                .hasMessage("Unsupported 'MeasureLoad' capability provided for 'Camera.State.Known'")
        }

        test(name = "Updating an on-off capability with an invalid context fails") {
            val state = Camera.State.Known(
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
        test(name = "Creating a camera with a contextual on off capability should fail") {
            expectThrows<IllegalArgumentException> {
                Camera.State.Known(
                    onOff = required(OnOff(current = true) with Channel(1)),
                )
            }
        }

        test(name = "Copying a camera with an invalid capability context should fail") {
            val state = Camera.State.Known(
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
