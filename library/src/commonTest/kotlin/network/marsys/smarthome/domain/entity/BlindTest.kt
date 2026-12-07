package network.marsys.smarthome.domain.entity

import de.infix.testBalloon.framework.core.testSuite
import dev.nmarsman.expect.api.expectThat
import dev.nmarsman.expect.api.expectThrows
import dev.nmarsman.expect.assertions.hasMessage
import dev.nmarsman.expect.assertions.isA
import dev.nmarsman.expect.assertions.isEqualTo
import dev.nmarsman.expect.assertions.isNull
import network.marsys.smarthome.domain.TranslationKey
import network.marsys.smarthome.domain.capability.Capability.Companion.optional
import network.marsys.smarthome.domain.capability.Capability.Companion.required
import network.marsys.smarthome.domain.capability.MeasureLoad
import network.marsys.smarthome.domain.capability.Movement
import network.marsys.smarthome.domain.capability.Movement.Direction
import network.marsys.smarthome.domain.capability.Opened
import network.marsys.smarthome.domain.capability.Position
import network.marsys.smarthome.domain.entity.Cover.Control
import network.marsys.smarthome.domain.unit.percent
import network.marsys.smarthome.domain.zone.ZoneIdentifier

val BlindTest by testSuite(
    name = "Blind tests",
) {
    test(name = "Constructing a blind with no zone identifier succeeds") {
        val blind = Blind(identifier = EntityIdentifier("test.blind"))

        expectThat(blind)
            .get(Blind::zone)
            .isNull()
    }

    test(name = "Constructing a blind with a zone identifier succeeds") {
        val zone = ZoneIdentifier("zone.test")

        val blind = Blind(
            identifier = EntityIdentifier("test.blind"),
            zone = zone,
        )

        expectThat(blind)
            .get(Blind::zone)
            .isEqualTo(zone)
    }

    test(name = "Constructing a blind with no naming key uses the default naming key") {
        val blind = Blind(identifier = EntityIdentifier("test.blind"))

        expectThat(blind)
            .get(Entity::naming)
            .get(EntityNaming::key)
            .get(TranslationKey::value)
            .isEqualTo(Blind.defaultNamingKey)
    }

    test(name = "Constructing a blind with no explicit state uses the unknown state") {
        val blind = Blind(identifier = EntityIdentifier("test.blind"))

        expectThat(blind)
            .get(Entity::state)
            .isA<Entity.State.Unknown>()
    }

    test(name = "Blind has a vertical orientation") {
        val blind = Blind(identifier = EntityIdentifier("test.blind"))

        expectThat(blind)
            .get(Cover::orientation)
            .isEqualTo(Cover.Orientation.Vertical)
    }

    testSuite(
        name = "Updating state",
    ) {
        test(name = "Updating the position capability succeeds") {
            val update = Position(current = 75.percent)

            val state = Blind.State.Known(
                control = Control(
                    opened = required(Opened(current = true)),
                    position = optional(Position(current = 50.percent)),
                ),
            )

            val updated = state.updateWith(capability = update)

            expectThat(updated)
                .isEqualTo(
                    state.copy(
                        control = state.control.copy(
                            position = optional(update),
                        ),
                    ),
                )
        }

        test(name = "Updating the position capability keeps the state unchanged when position is unsupported") {
            val update = Position(current = 75.percent)

            val state = Blind.State.Known(
                control = Control(
                    opened = required(Opened(current = true)),
                    movement = optional(Movement(current = Direction.Idle)),
                ),
            )

            val updated = state.updateWith(capability = update)

            expectThat(updated)
                .isEqualTo(state)
        }

        test(name = "Updating the movement capability succeeds") {
            val update = Movement(current = Direction.Opening)

            val state = Blind.State.Known(
                control = Control(
                    opened = required(Opened(current = true)),
                    movement = optional(Movement(current = Direction.Idle)),
                    position = optional(Position(current = 50.percent)),
                ),
            )

            val updated = state.updateWith(capability = update)

            expectThat(updated)
                .isEqualTo(
                    state.copy(
                        control = state.control.copy(
                            movement = optional(update),
                        ),
                    ),
                )
        }

        test(name = "Updating the movement capability keeps the state unchanged when movement is unsupported") {
            val update = Movement(current = Direction.Opening)

            val state = Blind.State.Known(
                control = Control(
                    opened = required(Opened(current = true)),
                    position = optional(Position(current = 50.percent)),
                ),
            )

            val updated = state.updateWith(capability = update)

            expectThat(updated)
                .isEqualTo(state)
        }

        test(name = "Updating the opened capability succeeds") {
            val update = Opened(current = false)

            val state = Blind.State.Known(
                control = Control(
                    opened = required(Opened(current = true)),
                    movement = optional(Movement(current = Direction.Idle)),
                    position = optional(Position(current = 50.percent)),
                ),
            )

            val updated = state.updateWith(capability = update)

            expectThat(updated)
                .isEqualTo(
                    state.copy(
                        control = state.control.copy(
                            opened = required(update),
                        ),
                    ),
                )
        }

        test(name = "Updating an unsupported capability throws an exception") {
            val update = MeasureLoad(current = 50.percent)

            val state = Blind.State.Known(
                control = Control(
                    opened = required(Opened(current = true)),
                ),
            )

            expectThrows<IllegalStateException> {
                state.updateWith(capability = update)
            }.hasMessage(
                "Unsupported 'MeasureLoad' capability provided for 'Blind.State.Known'",
            )
        }
    }
}
