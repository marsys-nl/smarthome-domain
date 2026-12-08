package network.marsys.smarthome.domain.entity

import network.marsys.smarthome.domain.capability.Capability
import network.marsys.smarthome.domain.capability.with

fun Entity.Action.satisfiedBy(observed: Capability<*, *>): Boolean =
    when (this) {
        is Capability.Action.SetValue<*, *> ->
            satisfiedBy(observed = observed)

        else -> false
    }

fun Entity.Action.satisfiedBy(state: Entity.State): Boolean =
    when (this) {
        is Capability.Action.SetValue<*, *> ->
            satisfiedBy(state = state)

        else -> false
    }

@Suppress("UNCHECKED_CAST")
private fun <T : Any, S : Capability<T, S>> Capability.Action.SetValue<T, S>.satisfiedBy(
    observed: Capability<*, *>,
): Boolean =
    observed.type == type &&
        observed.context == context &&
        (observed as S).matches(other = value)

private fun <T : Any, S : Capability<T, S>> Capability.Action.SetValue<T, S>.satisfiedBy(
    state: Entity.State,
): Boolean {
    val capability = state.get(query = type with context)
        ?: return false

    return capability.value
        .matches(other = value)
}
