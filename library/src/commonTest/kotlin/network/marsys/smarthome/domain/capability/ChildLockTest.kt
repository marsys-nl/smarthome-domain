package network.marsys.smarthome.domain.capability

import de.infix.testBalloon.framework.core.testSuite
import dev.nmarsman.expect.api.expectThat
import dev.nmarsman.expect.assertions.isA
import dev.nmarsman.expect.assertions.isEqualTo
import dev.nmarsman.expect.assertions.isFalse
import dev.nmarsman.expect.assertions.isTrue
import network.marsys.smarthome.domain.entity.EntityIdentifier

val ChildLockTest by testSuite(
    name = "Child lock capability tests",
) {
    test(name = "Updating the child lock capability preserves the context") {
        val capability = ChildLock(current = true, context = Example)

        expectThat(capability.updateWith(value = false))
            .get(ChildLock::context)
            .isA<Example>()
    }

    test(name = "Updating the child lock capability mutates the value") {
        val capability = ChildLock(current = true, context = Example)
        val updated = capability.updateWith(value = false)

        expectThat(updated)
            .get(ChildLock::current)
            .isFalse()
    }

    test(name = "Updating the child lock capability does not mutate the original capability") {
        val capability = ChildLock(current = true, context = Example)
        capability.updateWith(value = false)

        expectThat(capability)
            .get(ChildLock::current)
            .isTrue()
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
