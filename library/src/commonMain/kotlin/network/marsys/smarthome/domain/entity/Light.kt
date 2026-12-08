package network.marsys.smarthome.domain.entity

import network.marsys.smarthome.domain.capability.Brightness
import network.marsys.smarthome.domain.capability.Capability
import network.marsys.smarthome.domain.capability.Capability.Context
import network.marsys.smarthome.domain.capability.OnOff
import network.marsys.smarthome.domain.capability.capabilitiesOf
import network.marsys.smarthome.domain.capability.require
import network.marsys.smarthome.domain.zone.ZoneIdentifier

data class Light(
    override val identifier: EntityIdentifier,
    override val naming: EntityNaming = Light.naming(),
    override val state: Entity.State = State.Unknown,
    override val zone: ZoneIdentifier? = null,
) : Entity, Entity.Activatable {
    override val active: Boolean
        get() = state is State.Known && state.onOff.value.current

    override val type: Entity.Type<*> = Light

    sealed interface State : Entity.State {
        data class Known(
            val onOff: Capability.Required<OnOff>,
            val brightness: Capability.Optional<Brightness>,
        ) : State, Entity.State.Known {
            override val capabilities: Collection<Capability.Present<*>> =
                capabilitiesOf(
                    brightness,
                    onOff,
                )

            init {
                onOff.require(expected = Context.Empty)
                brightness.require(expected = Context.Empty)
            }

            override fun updateWith(
                capability: Capability<*, *>,
            ): State = when (capability) {
                is OnOff if capability.context == Context.Empty ->
                    copy(onOff = onOff.updateWith(capability = capability))

                is Brightness if capability.context == Context.Empty ->
                    copy(brightness = brightness.updateWith(capability = capability))

                else ->
                    unsupportedCapabilityError(capability = capability)
            }
        }

        data object Unknown : State, Entity.State.Unknown
    }

    companion object : Entity.Type<Light> {
        override val defaultNamingKey = "light"
    }
}
