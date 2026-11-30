package network.marsys.smarthome.domain.capability

import de.infix.testBalloon.framework.core.testSuite
import dev.nmarsman.expect.api.expectThat
import dev.nmarsman.expect.assertions.containsExactly
import dev.nmarsman.expect.assertions.isA
import dev.nmarsman.expect.assertions.isEqualTo
import dev.nmarsman.expect.assertions.isFalse
import dev.nmarsman.expect.assertions.isNull
import dev.nmarsman.expect.assertions.isTrue

val CapabilityContextTest by testSuite(
    name = "Capability context tests",
) {
    test(name = "An empty context doesn't contain any elements") {
        expectThat(Example in Capability.Context.Empty)
            .isFalse()
    }

    test(name = "Adding an element to an empty context results in a context that contains said element") {
        expectThat(Capability.Context.Empty + Example)
            .isA<Example>()
    }

    test(name = "Adding an empty context to an element results ignores the empty context and returns the element") {
        expectThat(Example + Capability.Context.Empty)
            .isA<Example>()
    }

    test(name = "Adding two elements results in a context that contains both elements") {
        expectThat(Example + Another) {
            get { Example in this }.isTrue()
            get { Another in this }.isTrue()
        }
    }

    test(name = "Adding a third element to a combined context results in a context that contains all three elements") {
        expectThat(Example + Another + Third) {
            get { Example in this }.isTrue()
            get { Another in this }.isTrue()
            get { Third in this }.isTrue()
        }
    }

    test(name = "Combining two combined contexts results in a context that contains all elements") {
        expectThat((Example + Another) + (Third + Fourth)) {
            get { Example in this }.isTrue()
            get { Another in this }.isTrue()
            get { Third in this }.isTrue()
            get { Fourth in this }.isTrue()
        }
    }

    test(name = "Checking if an element is contained in a context that contains it returns true") {
        expectThat(Example in (Capability.Context.Empty + Example))
            .isTrue()
    }

    test(name = "Checking if an element is contained in a context that doesn't contain it returns false") {
        expectThat(Example in (Capability.Context.Empty + Another))
            .isFalse()
    }

    test(name = "Getting an element by key from an empty context returns null") {
        expectThat(Capability.Context.Empty[Example])
            .isNull()
    }

    test(name = "Getting an element by its own key returns the element") {
        expectThat(Example[Example])
            .isA<Example>()
    }

    test(name = "Getting an element by another key returns null") {
        expectThat(Example[Another])
            .isNull()
    }

    test(name = "Getting an unknown key from a combined context should return null") {
        val context = Channel(1) + Endpoint("living-room")

        expectThat(context[Location.Key])
            .isNull()
    }

    testSuite(
        name = "Context equality",
    ) {
        test(name = "Independently combined contexts should be equal") {
            val first = Channel(1) + Endpoint("living-room")
            val second = Channel(1) + Endpoint("living-room")

            expectThat(first)
                .isEqualTo(second)

            expectThat(first.hashCode())
                .isEqualTo(second.hashCode())
        }

        test(name = "Combined context equality should be independent of element order") {
            val first = Channel(1) + Endpoint("living-room")
            val second = Endpoint("living-room") + Channel(1)

            expectThat(first)
                .isEqualTo(second)

            expectThat(first.hashCode())
                .isEqualTo(second.hashCode())
        }

        test(name = "Contexts with different element values should not be equal") {
            val first = Channel(1) + Endpoint("living-room")
            val second = Channel(2) + Endpoint("living-room")

            expectThat(first == second)
                .isFalse()
        }

        test(name = "Combining identical elements should result in a single element") {
            val element = Channel(1)

            expectThat(element + element)
                .isEqualTo(element)
        }

        test(name = "Combining elements with the same key should retain the last element") {
            val first = Channel(1)
            val second = Channel(2)

            expectThat(first + second)
                .isEqualTo(second)
        }

        test(name = "Adding an empty context should preserve the original context") {
            val context = Channel(1) + Endpoint("living-room")

            expectThat(context + Capability.Context.Empty)
                .isEqualTo(context)
        }

        test(name = "Replacing an element in a combined context should preserve other elements") {
            val context = Channel(1) +
                Endpoint("living-room") +
                Channel(2)

            expectThat(context[Channel.Key])
                .isEqualTo(Channel(2))

            expectThat(context[Endpoint.Key])
                .isEqualTo(Endpoint("living-room"))
        }

        test(name = "Folding a context should only include effective elements") {
            val context = Channel(1) +
                Endpoint("living-room") +
                Channel(2)

            val elements = context.fold(initial = emptySet<Capability.Context.Element>()) { accumulator, element ->
                accumulator + element
            }

            expectThat(elements)
                .containsExactly(
                    Channel(2),
                    Endpoint("living-room"),
                )
        }

        test(name = "A combined context should not be equal to a single element") {
            val context = Channel(1) + Endpoint("living-room")

            expectThat(context == Channel(1))
                .isEqualTo(false)
        }

        test(name = "A combined context should not be equal to an empty context") {
            val context = Channel(1) + Endpoint("living-room")

            expectThat(context == Capability.Context.Empty)
                .isEqualTo(false)
        }

        test(name = "A combined context should not be equal to null") {
            val context = Channel(1) + Endpoint("living-room")

            expectThat(context.equals(null))
                .isEqualTo(false)
        }
    }
}

data object Example : Capability.Context.Element, Capability.Context.Key<Example> {
    override val key: Capability.Context.Key<Example>
        get() = Example
}

private data object Another : Capability.Context.Element, Capability.Context.Key<Another> {
    override val key: Capability.Context.Key<Another>
        get() = Another
}

private data object Third : Capability.Context.Element, Capability.Context.Key<Third> {
    override val key: Capability.Context.Key<Third>
        get() = Third
}

private data object Fourth : Capability.Context.Element, Capability.Context.Key<Fourth> {
    override val key: Capability.Context.Key<Fourth>
        get() = Fourth
}

internal data class Channel(val number: Int) : Capability.Context.Element {
    override val key: Capability.Context.Key<Channel>
        get() = Key

    data object Key : Capability.Context.Key<Channel>
}

internal data class Endpoint(val name: String) : Capability.Context.Element {
    override val key: Capability.Context.Key<*>
        get() = Key

    data object Key : Capability.Context.Key<Endpoint>
}

private data class Location(val name: String) : Capability.Context.Element {
    override val key: Capability.Context.Key<*>
        get() = Key

    data object Key : Capability.Context.Key<Location>
}
