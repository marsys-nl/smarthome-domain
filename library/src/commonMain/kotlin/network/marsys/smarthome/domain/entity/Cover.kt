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

    sealed interface Control {
        val movement: Capability.Optional<Movement>
        val opened: Capability.Present<Opened>
        val position: Capability.Constraint<Position>
            get() = Capability.Unsupported

        val capabilities: Collection<Capability<*, *>>

        fun updateWith(capability: Capability<*, *>): Control

        data class WithPosition(
            override val position: Capability.Required<Position>,
            override val movement: Capability.Optional<Movement> = Capability.Unsupported,
        ) : Control {
            override val opened: Capability.Computed<Opened>
                get() = Capability.Computed(
                    value = Opened(current = position.value.current > 0.percent),
                )

            override val capabilities: Collection<Capability<*, *>> =
                capabilitiesOf(
                    movement,
                    opened,
                    position,
                )

            init {
                position.require(expected = Context.Empty)
                movement.require(expected = Context.Empty)
            }

            override fun updateWith(capability: Capability<*, *>): Control =
                when (capability) {
                    is Movement if capability.context == Context.Empty ->
                        copy(movement = movement.updateWith(capability))

                    is Position if capability.context == Context.Empty ->
                        copy(position = position.updateWith(capability))

                    else ->
                        unsupportedCapabilityError(capability = capability)
                }
        }

        data class WithoutPosition(
            override val opened: Capability.Required<Opened>,
            override val movement: Capability.Optional<Movement> = Capability.Unsupported,
        ) : Control {
            override val capabilities: Collection<Capability<*, *>> =
                capabilitiesOf(
                    opened,
                    movement,
                )

            init {
                opened.require(expected = Context.Empty)
                movement.require(expected = Context.Empty)
            }

            override fun updateWith(capability: Capability<*, *>): Control =
                when (capability) {
                    is Movement if capability.context == Context.Empty ->
                        copy(movement = movement.updateWith(capability))

                    is Opened if capability.context == Context.Empty ->
                        copy(opened = opened.updateWith(capability))

                    else ->
                        unsupportedCapabilityError(capability = capability)
                }
        }
    }
}
