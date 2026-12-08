package network.marsys.smarthome.domain.entity

import network.marsys.smarthome.domain.capability.Capability
import network.marsys.smarthome.domain.capability.Capability.Context
import network.marsys.smarthome.domain.capability.Movement
import network.marsys.smarthome.domain.capability.Opened
import network.marsys.smarthome.domain.capability.Position
import network.marsys.smarthome.domain.capability.capabilitiesOf
import network.marsys.smarthome.domain.capability.require
import network.marsys.smarthome.domain.unit.percent

sealed class Cover : Entity {
    abstract val orientation: Orientation
    abstract override val state: State

    sealed interface Orientation {
        data object Horizontal : Orientation
        data object Vertical : Orientation
    }

    sealed interface State : Entity.State {
        sealed interface Known : State, Entity.State.Known {
            val control: Control
        }
    }

    data class Control(
        val opened: Capability.Required<Opened>,
        val movement: Capability.Optional<Movement> = Capability.Unsupported,
        val position: Capability.Optional<Position> = Capability.Unsupported,
    ) {
        val capabilities: Collection<Capability.Present<*>> =
            capabilitiesOf(
                movement,
                opened,
                position,
            )

        init {
            opened.require(expected = Context.Empty)
            movement.require(expected = Context.Empty)
            position.require(expected = Context.Empty)
        }

        fun updateWith(capability: Capability<*, *>): Control =
            when (capability) {
                is Movement if capability.context == Context.Empty ->
                    copy(movement = movement.updateWith(capability))

                is Opened if capability.context == Context.Empty ->
                    copy(opened = opened.updateWith(capability))

                is Position if capability.context == Context.Empty ->
                    copy(position = position.updateWith(capability))

                else ->
                    unsupportedCapabilityError(capability = capability)
            }
    }
}
