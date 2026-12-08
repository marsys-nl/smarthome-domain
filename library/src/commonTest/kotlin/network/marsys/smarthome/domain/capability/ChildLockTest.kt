package network.marsys.smarthome.domain.capability

import de.infix.testBalloon.framework.core.testSuite
import dev.nmarsman.expect.api.expectThat
import dev.nmarsman.expect.assertions.isA
import dev.nmarsman.expect.assertions.isEqualTo
import network.marsys.smarthome.domain.entity.EntityIdentifier

val ChildLockTest by testSuite(
    name = "Child lock capability tests",
) {
    test(name = "Updating child lock should only change its current value") {
        val capability = ChildLock(
            current = true,
            context = Example,
            control = Capability.Control.ReadOnly,
        )

        val updated = capability.updateWith(
            capability = ChildLock(
                current = false,
                context = Example,
                control = Capability.Control.Controllable,
            ),
        )

        expectThat(subject = updated)
            .with(ChildLock::current) { isEqualTo(false) }
            .with(ChildLock::context) { isEqualTo(Example) }
            .with(ChildLock::control) { isEqualTo(Capability.Control.ReadOnly) }
    }

    test(name = "Child lock capability can be created with default context") {
        expectThat(ChildLock(current = true))
            .get(ChildLock::context)
            .isA<Capability.Context.Empty>()
    }

    test(name = "Child lock capability can be associated with a context") {
        expectThat(ChildLock(current = true) with Example)
            .get(ChildLock::context)
            .isA<Example>()
    }

    test(name = "Child lock capability is of the correct type") {
        expectThat(ChildLock(current = true))
            .get(ChildLock::type)
            .isEqualTo(ChildLock)
    }

    test(name = "Child lock capability on entity action is able to be created") {
        val action = ChildLock.Toggle.On(
            entity = EntityIdentifier("thermostat.test"),
        )

        expectThat(action)
            .isA<ChildLock.Toggle>()
    }

    test(name = "Child lock capability off entity action is able to be created") {
        val action = ChildLock.Toggle.Off(
            entity = EntityIdentifier("thermostat.test"),
        )

        expectThat(action)
            .isA<ChildLock.Toggle>()
    }

    testSuite(name = "Toggle actions") {
        val identifier = EntityIdentifier("thermostat.living-room")

        test(name = "Toggle on should set the child lock value to true") {
            val action = ChildLock.Toggle.On(
                entity = identifier,
            )

            expectThat(action)
                .with(Capability.Action.SetValue<*, *>::type) { isEqualTo(ChildLock) }
                .with(Capability.Action.SetValue<*, *>::value) { isEqualTo(true) }
        }

        test(name = "Toggle off should set the child lock value to false") {
            val action = ChildLock.Toggle.Off(
                entity = identifier,
            )

            expectThat(action)
                .with(Capability.Action.SetValue<*, *>::type) { isEqualTo(ChildLock) }
                .with(Capability.Action.SetValue<*, *>::value) { isEqualTo(false) }
        }
    }
}
