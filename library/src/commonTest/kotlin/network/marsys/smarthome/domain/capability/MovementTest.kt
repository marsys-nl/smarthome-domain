package network.marsys.smarthome.domain.capability

import de.infix.testBalloon.framework.core.testSuite
import dev.nmarsman.expect.api.expectThat
import dev.nmarsman.expect.assertions.isA
import dev.nmarsman.expect.assertions.isEqualTo
import network.marsys.smarthome.domain.capability.Movement.Direction
import network.marsys.smarthome.domain.entity.EntityIdentifier

val MovementTest by testSuite(
    name = "Movement capability tests",
) {
    test(name = "Updating the movement capability preserves the context") {
        val capability = Movement(current = Direction.Idle, context = Example)

        expectThat(capability.updateWith(value = Direction.Closing))
            .get(Movement::context)
            .isA<Example>()
    }

    test(name = "Updating the movement capability mutates the value") {
        val capability = Movement(current = Direction.Idle, context = Example)
        val updated = capability.updateWith(value = Direction.Opening)

        expectThat(updated)
            .get(Movement::current)
            .isEqualTo(Direction.Opening)
    }

    test(name = "Updating the movement capability does not mutate the original capability") {
        val capability = Movement(current = Direction.Idle, context = Example)
        capability.updateWith(value = Direction.Closing)

        expectThat(capability)
            .get(Movement::current)
            .isEqualTo(Direction.Idle)
    }

    test(name = "Movement capability can be created with default context") {
        expectThat(Movement(current = Direction.Idle))
            .get(Movement::context)
            .isA<Capability.Context.Empty>()
    }

    test(name = "Movement capability can be associated with a context") {
        expectThat(Movement(current = Direction.Idle) with Example)
            .get(Movement::context)
            .isA<Example>()
    }

    test(name = "Movement capability is of the correct type") {
        expectThat(Movement(current = Direction.Opening))
            .get(Movement::type)
            .isEqualTo(Movement)
    }

    test(name = "Movement capability open entity action is able to be created") {
        val action = Movement.Move.Open(
            entity = EntityIdentifier("thermostat.test"),
        )

        expectThat(action)
            .isA<Movement.Move>()
    }

    test(name = "Movement capability close entity action is able to be created") {
        val action = Movement.Move.Close(
            entity = EntityIdentifier("blind.test"),
        )

        expectThat(action)
            .isA<Movement.Move>()
    }

    test(name = "Movement capability stop entity action is able to be created") {
        val action = Movement.Move.Stop(
            entity = EntityIdentifier("blind.test"),
        )

        expectThat(action)
            .isA<Movement.Move>()
    }

    testSuite(name = "Movement actions") {
        val identifier = EntityIdentifier("curtain.living-room")

        test(name = "Opening should set the movement direction to opening") {
            val action = Movement.Move.Open(
                entity = identifier,
            )

            expectThat(action)
                .with(Capability.Action.SetValue<*, *>::type) { isEqualTo(Movement) }
                .with(Capability.Action.SetValue<*, *>::value) { isEqualTo(Direction.Opening) }
        }

        test(name = "Closing should set the movement direction to closing") {
            val action = Movement.Move.Close(
                entity = identifier,
            )

            expectThat(action)
                .with(Capability.Action.SetValue<*, *>::type) { isEqualTo(Movement) }
                .with(Capability.Action.SetValue<*, *>::value) { isEqualTo(Direction.Closing) }
        }

        test(name = "Stoping should set the movement direction to idle") {
            val action = Movement.Move.Stop(
                entity = identifier,
            )

            expectThat(action)
                .with(Capability.Action.SetValue<*, *>::type) { isEqualTo(Movement) }
                .with(Capability.Action.SetValue<*, *>::value) { isEqualTo(Direction.Idle) }
        }
    }
}
