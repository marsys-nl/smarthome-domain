package network.marsys.smarthome.domain.capability

import de.infix.testBalloon.framework.core.testSuite
import dev.nmarsman.expect.api.expectThat
import dev.nmarsman.expect.assertions.isFalse
import dev.nmarsman.expect.assertions.isTrue
import network.marsys.smarthome.domain.unit.celsius
import network.marsys.smarthome.domain.unit.percent

val CapabilityMatchingTest by testSuite(
    name = "Capability matching tests",
) {
    testSuite(
        name = "Matching capability",
    ) {
        test(name = "Capabilities of the same type with equal values should match") {
            expectThat(
                subject = OnOff(current = true)
                    .matches(other = OnOff(current = true)),
            ).isTrue()
        }

        test(name = "Capabilities of the same type with different values should not match") {
            expectThat(
                subject = OnOff(current = true)
                    .matches(other = OnOff(current = false)),
            ).isFalse()
        }

        test(name = "Capabilities of different types should not match") {
            expectThat(
                subject = OnOff(current = true)
                    .matches(other = Brightness(current = 75.percent)),
            ).isFalse()
        }

        test(name = "Capabilities with different contexts should not match") {
            expectThat(
                subject = OnOff(
                    current = true,
                    context = Channel(1),
                ).matches(
                    other = OnOff(
                        current = true,
                        context = Channel(2),
                    ),
                ),
            ).isFalse()
        }

        test(name = "Capabilities with equivalent combined contexts should match") {
            expectThat(
                subject = OnOff(
                    current = true,
                    context = Channel(1) + Endpoint("living-room"),
                ).matches(
                    other = OnOff(
                        current = true,
                        context = Endpoint("living-room") + Channel(1),
                    ),
                ),
            ).isTrue()
        }

        test(name = "Capabilities with equal values and different control should match") {
            expectThat(
                subject = OnOff(
                    current = true,
                    control = Capability.Control.Controllable,
                ).matches(
                    other = OnOff(
                        current = true,
                        control = Capability.Control.ReadOnly,
                    ),
                ),
            ).isTrue()
        }

        test(name = "Capabilities with equal values and different configurations should match") {
            expectThat(
                subject = TargetTemperature(
                    current = 20.celsius,
                    configuration = TargetTemperature.Configuration(
                        range = 5.celsius..35.celsius,
                    ),
                ).matches(
                    other = TargetTemperature(
                        current = 20.celsius,
                        configuration = TargetTemperature.Configuration(
                            range = 5.celsius..30.celsius,
                        ),
                    ),
                ),
            ).isTrue()
        }
    }

    testSuite(
        name = "Capability characteristics matching",
    ) {
        test(name = "Present capabilities with equal characteristics should match") {
            expectThat(
                subject = Capability.required(OnOff(current = true))
                    .matches(
                        other = Capability.required(OnOff(current = true)),
                    ),
            ).isTrue()
        }

        test(name = "Present capabilities with different values should match") {
            expectThat(
                subject = Capability.required(OnOff(current = true))
                    .matches(
                        other = Capability.required(OnOff(current = false)),
                    ),
            ).isTrue()
        }

        test(name = "Present capabilities of different types should not match") {
            expectThat(
                subject = Capability.required(OnOff(current = true))
                    .matches(
                        other = Capability.required(Brightness(current = 75.percent)),
                    ),
            ).isFalse()
        }

        test(name = "Present capabilities with different contexts should not match") {
            expectThat(
                subject = Capability.required(
                    OnOff(
                        current = true,
                        context = Channel(1),
                    ),
                ).matches(
                    other = Capability.required(
                        OnOff(
                            current = true,
                            context = Channel(2),
                        ),
                    ),
                ),
            ).isFalse()
        }

        test(name = "Present capabilities with equivalent combined contexts should match") {
            expectThat(
                subject = Capability.required(
                    OnOff(
                        current = true,
                        context = Channel(1) + Endpoint("living-room"),
                    ),
                ).matches(
                    other = Capability.required(
                        OnOff(
                            current = true,
                            context = Endpoint("living-room") + Channel(1),
                        ),
                    ),
                ),
            ).isTrue()
        }

        test(name = "Present capabilities with different origins should not match") {
            expectThat(
                subject = Capability.required(
                    value = OnOff(current = true),
                    origin = Capability.Origin.Reported,
                ).matches(
                    other = Capability.required(
                        value = OnOff(current = true),
                        origin = Capability.Origin.Computed,
                    ),
                ),
            ).isFalse()
        }

        test(name = "Present capabilities with different control should not match") {
            expectThat(
                subject = Capability.required(
                    OnOff(
                        current = true,
                        control = Capability.Control.Controllable,
                    ),
                ).matches(
                    other = Capability.required(
                        OnOff(
                            current = true,
                            control = Capability.Control.ReadOnly,
                        ),
                    ),
                ),
            ).isFalse()
        }

        test(name = "Present capabilities with equal configurations should match") {
            expectThat(
                subject = Capability.required(
                    TargetTemperature(
                        current = 20.celsius,
                        configuration = TargetTemperature.Configuration(
                            range = 5.celsius..35.celsius,
                        ),
                    ),
                ).matches(
                    other = Capability.required(
                        TargetTemperature(
                            current = 21.celsius,
                            configuration = TargetTemperature.Configuration(
                                range = 5.celsius..35.celsius,
                            ),
                        ),
                    ),
                ),
            ).isTrue()
        }

        test(name = "Present capabilities with different configurations should not match") {
            expectThat(
                subject = Capability.required(
                    TargetTemperature(
                        current = 20.celsius,
                        configuration = TargetTemperature.Configuration(
                            range = 5.celsius..35.celsius,
                        ),
                    ),
                ).matches(
                    other = Capability.required(
                        TargetTemperature(
                            current = 20.celsius,
                            configuration = TargetTemperature.Configuration(
                                range = 5.celsius..30.celsius,
                            ),
                        ),
                    ),
                ),
            ).isFalse()
        }

        test(name = "Required and available capabilities with equal characteristics should match") {
            expectThat(
                subject = Capability.required(
                    OnOff(current = true),
                ).matches(
                    other = Capability.Available(
                        value = OnOff(current = true),
                    ),
                ),
            ).isTrue()
        }
    }
}
