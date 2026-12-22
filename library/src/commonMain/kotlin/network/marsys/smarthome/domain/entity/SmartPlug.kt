package network.marsys.smarthome.domain.entity

import network.marsys.smarthome.domain.capability.Capability
import network.marsys.smarthome.domain.capability.Capability.Context
import network.marsys.smarthome.domain.capability.MeasureEnergy
import network.marsys.smarthome.domain.capability.MeasurePower
import network.marsys.smarthome.domain.capability.OnOff
import network.marsys.smarthome.domain.capability.capabilitiesOf
import network.marsys.smarthome.domain.capability.require
import network.marsys.smarthome.domain.zone.ZoneIdentifier

data class SmartPlug(
    override val identifier: EntityIdentifier,
    override val naming: EntityNaming = SmartPlug.naming(),
    override val state: Entity.State = State.Unknown,
    override val zone: ZoneIdentifier? = null,
) : Entity, Entity.Activatable {
    override val active: Boolean
        get() = state is State.Known && state.onOff.value.current

    override val type: Entity.Type<*> = SmartPlug

    sealed interface State : Entity.State {
        data class Known(
            val onOff: Capability.Required<OnOff>,
            val power: Capability.Optional<MeasurePower> = Capability.Unsupported,
            val energy: Capability.Optional<MeasureEnergy> = Capability.Unsupported,
        ) : State, Entity.State.Known {
            override val capabilities: Collection<Capability.Present<*>> =
                capabilitiesOf(
                    onOff,
                    power,
                    energy,
                )

            init {
                onOff.require(expected = Context.Empty)
                power.require(expected = Context.Empty)
                energy.require(expected = Context.Empty)
            }

            override fun updateWith(
                capability: Capability<*, *>,
            ): State = when (capability) {
                is OnOff if capability.context == Context.Empty ->
                    copy(onOff = onOff.updateWith(capability = capability))

                is MeasurePower if capability.context == Context.Empty ->
                    copy(power = power.updateWith(capability = capability))

                is MeasureEnergy if capability.context == Context.Empty ->
                    copy(energy = energy.updateWith(capability = capability))

                else ->
                    unsupportedCapabilityError(capability = capability)
            }
        }

        data object Unknown : State, Entity.State.Unknown
    }

    companion object : Entity.Type<SmartPlug> {
        override val defaultNamingKey = "smart-plug"
    }
}
