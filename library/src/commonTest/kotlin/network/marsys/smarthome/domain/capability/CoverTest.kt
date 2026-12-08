package network.marsys.smarthome.domain.capability

import de.infix.testBalloon.framework.core.testSuite
import dev.nmarsman.expect.api.expectThat
import dev.nmarsman.expect.api.expectThrows
import dev.nmarsman.expect.assertions.hasMessage
import dev.nmarsman.expect.assertions.isA
import dev.nmarsman.expect.assertions.isEqualTo
import dev.nmarsman.expect.assertions.isFalse
import dev.nmarsman.expect.assertions.isNull
import dev.nmarsman.expect.assertions.isTrue
import network.marsys.smarthome.domain.capability.Capability.Companion.optional
import network.marsys.smarthome.domain.capability.Capability.Companion.required
import network.marsys.smarthome.domain.capability.Movement.Direction
import network.marsys.smarthome.domain.entity.Blind
import network.marsys.smarthome.domain.entity.Cover.Control
import network.marsys.smarthome.domain.entity.Curtain
import network.marsys.smarthome.domain.entity.Light
import network.marsys.smarthome.domain.entity.Shutter
import network.marsys.smarthome.domain.helper.available
import network.marsys.smarthome.domain.unit.percent

val CoverTest by testSuite(
    name = "Cover tests",
) {
    testSuite(
        name = "Creating control",
    ) {
        test(name = "Creating control with all capabilities succeeds") {
            val opened = Opened(current = true)
            val movement = Movement(current = Direction.Idle)
            val position = Position(current = 50.percent)

            val control = Control(
                opened = required(opened),
                movement = optional(movement),
                position = optional(position),
            )

            expectThat(control.capabilities.toSet())
                .isEqualTo(
                    expected = setOf(
                        required(opened),
                        available(movement),
                        available(position),
                    ),
                )
        }

        test(name = "Creating control with only required capabilities succeeds") {
            val opened = Opened(current = false)

            val control = Control(
                opened = required(opened),
            )

            expectThat(control.movement)
                .isA<Capability.Unsupported>()

            expectThat(control.position)
                .isA<Capability.Unsupported>()

            expectThat(control.capabilities.toSet())
                .isEqualTo(setOf(required(opened)))
        }

        test(name = "Creating control without position succeeds") {
            val opened = Opened(current = true)
            val movement = Movement(current = Direction.Idle)

            val control = Control(
                opened = required(opened),
                movement = optional(movement),
            )

            expectThat(control.position)
                .isA<Capability.Unsupported>()

            expectThat(control.capabilities.toSet())
                .isEqualTo(
                    expected = setOf(
                        required(opened),
                        available(movement),
                    ),
                )
        }

        test(name = "Creating control without movement succeeds") {
            val opened = Opened(current = false)
            val position = Position(current = 50.percent)

            val control = Control(
                opened = required(opened),
                position = optional(position),
            )

            expectThat(control.movement)
                .isA<Capability.Unsupported>()

            expectThat(control.opened)
                .isEqualTo(required(opened))

            expectThat(control.capabilities.toSet())
                .isEqualTo(
                    expected = setOf(
                        required(opened),
                        available(position),
                    ),
                )
        }

        test(name = "Creating control with an invalid opened context fails") {
            expectThrows<IllegalArgumentException> {
                Control(
                    opened = required(
                        Opened(
                            current = true,
                            context = Channel(1),
                        ),
                    ),
                )
            }
        }

        test(name = "Creating control with an invalid movement context fails") {
            expectThrows<IllegalArgumentException> {
                Control(
                    opened = required(Opened(current = true)),
                    movement = optional(
                        Movement(
                            current = Direction.Idle,
                            context = Channel(1),
                        ),
                    ),
                )
            }
        }

        test(name = "Creating control with an invalid position context fails") {
            expectThrows<IllegalArgumentException> {
                Control(
                    opened = required(Opened(current = true)),
                    position = optional(
                        Position(
                            current = 50.percent,
                            context = Channel(1),
                        ),
                    ),
                )
            }
        }
    }

    testSuite(
        name = "Getting capabilities from state",
    ) {
        test(name = "Getting position capability from known state succeeds") {
            val position = Position(current = 50.percent)

            val state = Blind.State.Known(
                control = Control(
                    opened = required(Opened(current = true)),
                    position = optional(position),
                ),
            )

            expectThat(state)
                .get { find(Position) }
                .isEqualTo(available(position))
        }

        test(name = "Getting position capability from known state returns null when it is not provided") {
            val state = Curtain.State.Known(
                control = Control(
                    opened = required(Opened(current = true)),
                ),
            )

            expectThat(state)
                .get { get(Position) }
                .isNull()
        }

        test(name = "Getting opened capability from known state succeeds") {
            val opened = Opened(current = true)

            val state = Shutter.State.Known(
                control = Control(
                    opened = required(opened),
                    position = optional(Position(current = 50.percent)),
                ),
            )

            expectThat(state)
                .get { get(Opened) }
                .isEqualTo(required(opened))
        }

        test(name = "Getting movement capability from known state succeeds") {
            val movement = Movement(current = Direction.Opening)

            val state = Blind.State.Known(
                control = Control(
                    opened = required(Opened(current = true)),
                    movement = optional(movement),
                ),
            )

            expectThat(state)
                .get { get(Movement) }
                .isEqualTo(available(movement))
        }

        test(name = "Getting movement capability from known state returns null when it is not provided") {
            val state = Curtain.State.Known(
                control = Control(
                    opened = required(Opened(current = true)),
                    position = optional(Position(current = 50.percent)),
                ),
            )

            expectThat(state)
                .get { get(Movement) }
                .isNull()
        }
    }

    testSuite(
        name = "Updating control",
    ) {
        test(name = "Updating the opened capability succeeds without changing position") {
            val update = Opened(current = false)

            val control = Control(
                opened = required(Opened(current = true)),
                movement = optional(Movement(current = Direction.Idle)),
                position = optional(Position(current = 50.percent)),
            )

            val updated = control.updateWith(capability = update)

            expectThat(updated)
                .isEqualTo(control.copy(opened = required(update)))
        }

        test(name = "Updating the movement capability succeeds when it is available") {
            val update = Movement(current = Direction.Opening)

            val control = Control(
                opened = required(Opened(current = true)),
                movement = optional(Movement(current = Direction.Idle)),
                position = optional(Position(current = 50.percent)),
            )

            val updated = control.updateWith(capability = update)

            expectThat(updated)
                .isEqualTo(control.copy(movement = optional(update)))
        }

        test(name = "Updating the movement capability keeps the movement capability as unsupported") {
            val update = Movement(current = Direction.Opening)

            val control = Control(
                opened = required(Opened(current = true)),
                position = optional(Position(current = 50.percent)),
            )

            val updated = control.updateWith(capability = update)

            expectThat(updated)
                .isEqualTo(control)

            expectThat(updated.movement)
                .isA<Capability.Unsupported>()
        }

        test(name = "Updating the position capability succeeds without changing opened") {
            val update = Position(current = 0.percent)

            val control = Control(
                opened = required(Opened(current = true)),
                movement = optional(Movement(current = Direction.Idle)),
                position = optional(Position(current = 50.percent)),
            )

            val updated = control.updateWith(capability = update)

            expectThat(updated)
                .isEqualTo(control.copy(position = optional(update)))
        }

        test(name = "Updating the position capability keeps the position capability as unsupported") {
            val update = Position(current = 80.percent)

            val control = Control(
                opened = required(Opened(current = true)),
                movement = optional(Movement(current = Direction.Idle)),
            )

            val updated = control.updateWith(capability = update)

            expectThat(updated)
                .isEqualTo(control)

            expectThat(updated.position)
                .isA<Capability.Unsupported>()
        }

        test(name = "Updating an unsupported capability throws an exception") {
            val update = MeasureLoad(current = 50.percent)

            val control = Control(
                opened = required(Opened(current = true)),
            )

            expectThrows<IllegalStateException> {
                control.updateWith(capability = update)
            }.hasMessage(
                "Unsupported 'MeasureLoad' capability provided for 'Cover.Control'",
            )
        }

        test(name = "Updating an opened capability with an invalid context fails") {
            val control = Control(
                opened = required(Opened(current = true)),
            )

            val update = Opened(
                current = false,
                context = Channel(1),
            )

            expectThrows<IllegalStateException> {
                control.updateWith(capability = update)
            }
        }

        test(name = "Updating a movement capability with an invalid context fails") {
            val control = Control(
                opened = required(Opened(current = true)),
            )

            val update = Movement(
                current = Direction.Opening,
                context = Channel(1),
            )

            expectThrows<IllegalStateException> {
                control.updateWith(capability = update)
            }
        }

        test(name = "Updating a position capability with an invalid context fails") {
            val control = Control(
                opened = required(Opened(current = true)),
                position = optional(Position(current = 50.percent)),
            )

            val update = Position(
                current = 25.percent,
                context = Channel(1),
            )

            expectThrows<IllegalStateException> {
                control.updateWith(capability = update)
            }
        }
    }
}
