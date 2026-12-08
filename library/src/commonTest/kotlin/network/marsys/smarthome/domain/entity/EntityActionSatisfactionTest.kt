package network.marsys.smarthome.domain.entity

import de.infix.testBalloon.framework.core.testSuite
import dev.nmarsman.expect.api.expectThat
import dev.nmarsman.expect.assertions.isFalse
import dev.nmarsman.expect.assertions.isTrue
import network.marsys.smarthome.domain.capability.Brightness
import network.marsys.smarthome.domain.capability.Capability
import network.marsys.smarthome.domain.capability.Capability.Companion.optional
import network.marsys.smarthome.domain.capability.Capability.Companion.required
import network.marsys.smarthome.domain.capability.Movement
import network.marsys.smarthome.domain.capability.OnOff
import network.marsys.smarthome.domain.unit.percent

val EntityActionSatisfactionTest by testSuite(
    name = "Entity action satisfaction tests",
) {
    val identifier = EntityIdentifier("light.living-room")

    testSuite(
        name = "Satisfaction by capability",
    ) {
        test(name = "Matching capability should satisfy the action") {
            val action = OnOff.Toggle.On(
                entity = identifier,
            )

            val observed = OnOff(current = true)

            expectThat(action.satisfiedBy(observed = observed))
                .isTrue()
        }

        test(name = "Capability with a different value should not satisfy the action") {
            val action = OnOff.Toggle.On(
                entity = identifier,
            )

            val observed = OnOff(current = false)

            expectThat(action.satisfiedBy(observed = observed))
                .isFalse()
        }

        test(name = "Capability with a different type should not satisfy the action") {
            val action = OnOff.Toggle.On(
                entity = identifier,
            )

            val observed = Brightness(current = 76.percent)

            expectThat(action.satisfiedBy(observed = observed))
                .isFalse()
        }

        test(name = "Capability with a different context should not satisfy the action") {
            val action = OnOff.Toggle.On(
                entity = identifier,
            )

            val observed = OnOff(
                current = true,
                context = System.MemoryType.Total,
            )

            expectThat(action.satisfiedBy(observed = observed))
                .isFalse()
        }

        test(name = "Capability with a matching non-empty context should satisfy the action") {
            val action = OnOff.Toggle.On(
                entity = identifier,
                context = System.MemoryType.Total,
            )

            val observed = OnOff(
                current = true,
                context = System.MemoryType.Total,
            )

            expectThat(action.satisfiedBy(observed = observed))
                .isTrue()
        }

        test(name = "Action without a desired value should not be satisfied by a capability") {
            val action = Movement.Move.Stop(
                entity = identifier,
            )

            val observed = OnOff(current = true)

            expectThat(action.satisfiedBy(observed = observed))
                .isFalse()
        }

        test(name = "Action that doesn't set a value should not be satisfied by a capability") {
            val action = Restart(
                entity = identifier,
            )

            val observed = OnOff(current = true)

            expectThat(action.satisfiedBy(observed = observed))
                .isFalse()
        }
    }

    testSuite(
        name = "Satisfaction by entity state",
    ) {
        test(name = "State containing a matching capability should satisfy the action") {
            val action = Brightness.SetBrightness(
                entity = identifier,
                brightness = 76.percent,
            )

            val state = Light.State.Known(
                onOff = required(OnOff(current = true)),
                brightness = optional(Brightness(current = 76.percent)),
            )

            expectThat(action.satisfiedBy(state = state))
                .isTrue()
        }

        test(name = "State containing a different capability value should not satisfy the action") {
            val action = Brightness.SetBrightness(
                entity = identifier,
                brightness = 76.percent,
            )

            val state = Light.State.Known(
                onOff = required(OnOff(current = true)),
                brightness = optional(Brightness(current = 77.percent)),
            )
            expectThat(action.satisfiedBy(state = state))
                .isFalse()
        }

        test(name = "State without the required capability should not satisfy the action") {
            val action = Brightness.SetBrightness(
                entity = identifier,
                brightness = 76.percent,
            )

            val state = Light.State.Known(
                onOff = required(OnOff(current = true)),
                brightness = optional(null),
            )

            expectThat(action.satisfiedBy(state = state))
                .isFalse()
        }

        test(name = "State without a capability in the requested context should not satisfy the action") {
            val action = Brightness.SetBrightness(
                entity = identifier,
                brightness = 76.percent,
                context = System.MemoryType.Total,
            )

            val state = Light.State.Known(
                onOff = required(OnOff(current = true)),
                brightness = optional(Brightness(current = 76.percent)),
            )

            expectThat(action.satisfiedBy(state = state))
                .isFalse()
        }

        test(name = "Unknown state should not satisfy the action") {
            val action = OnOff.Toggle.On(
                entity = identifier,
            )

            val state = Light.State.Unknown

            expectThat(action.satisfiedBy(state = state))
                .isFalse()
        }

        test(name = "Action without a desired value should not be satisfied by an entity state") {
            val action = Movement.Move.Stop(
                entity = identifier,
            )

            val state = Light.State.Known(
                onOff = required(OnOff(current = true)),
                brightness = optional(null),
            )

            expectThat(action.satisfiedBy(state = state))
                .isFalse()
        }

        test(name = "Action that doesn't set a value should not be satisfied by a capability") {
            val action = Restart(
                entity = identifier,
            )

            val state = Light.State.Known(
                onOff = required(OnOff(current = true)),
                brightness = optional(Brightness(current = 76.percent)),
            )

            expectThat(action.satisfiedBy(state = state))
                .isFalse()
        }
    }

    test(name = "Normalized brightness should satisfy an equivalent action") {
        val action = Brightness.SetBrightness(
            entity = identifier,
            brightness = 76.percent,
        )

        val observed = Brightness(
            current = 76.378.percent,
        )

        expectThat(action.satisfiedBy(observed = observed))
            .isTrue()
    }

    test(name = "Normalized brightness should not satisfy an action with a different value") {
        val action = Brightness.SetBrightness(
            entity = identifier,
            brightness = 77.percent,
        )

        val observed = Brightness(
            current = 76.378.percent,
        )

        expectThat(action.satisfiedBy(observed = observed))
            .isFalse()
    }

    test(name = "Action should be satisfied when the capability matches the requested value") {
        val action = Brightness.SetBrightness(
            entity = EntityIdentifier("light.test"),
            brightness = 75.percent,
        )

        val state = Light.State.Known(
            onOff = required(OnOff(current = true)),
            brightness = optional(Brightness(current = 75.percent)),
        )

        expectThat(action.satisfiedBy(state = state))
            .isTrue()
    }

    test(name = "Action should not be satisfied when the capability does not match the requested value") {
        val action = Brightness.SetBrightness(
            entity = EntityIdentifier("light.test"),
            brightness = 75.percent,
        )

        val state = Light.State.Known(
            onOff = required(OnOff(current = true)),
            brightness = optional(Brightness(current = 50.percent)),
        )

        expectThat(action.satisfiedBy(state = state))
            .isFalse()
    }

    test(name = "Action should not be satisfied when the capability is unsupported") {
        val action = Brightness.SetBrightness(
            entity = EntityIdentifier("light.test"),
            brightness = 75.percent,
        )

        val state = Light.State.Known(
            onOff = required(OnOff(current = true)),
            brightness = Capability.Unsupported,
        )

        expectThat(action.satisfiedBy(state = state))
            .isFalse()
    }
}

private data class Restart(
    override val entity: EntityIdentifier,
) : Entity.Action
