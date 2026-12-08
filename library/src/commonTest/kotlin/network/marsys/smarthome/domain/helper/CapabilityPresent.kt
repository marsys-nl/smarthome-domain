package network.marsys.smarthome.domain.helper

import network.marsys.smarthome.domain.capability.Capability
import network.marsys.smarthome.domain.capability.Capability.Origin

internal fun <T : Capability<*, *>> available(
    value: T,
    origin: Origin = Origin.Reported,
) = Capability.Available(
    value = value,
    origin = origin,
)
