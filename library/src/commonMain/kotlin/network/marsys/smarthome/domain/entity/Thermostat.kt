package network.marsys.smarthome.domain.entity

import network.marsys.smarthome.domain.capability.Capability
import network.marsys.smarthome.domain.capability.Capability.Context
import network.marsys.smarthome.domain.capability.ChildLock
import network.marsys.smarthome.domain.capability.MeasureTemperature
import network.marsys.smarthome.domain.capability.OnOff
import network.marsys.smarthome.domain.capability.ScheduledMode
import network.marsys.smarthome.domain.capability.TargetTemperature
import network.marsys.smarthome.domain.capability.ThermostatMode
import network.marsys.smarthome.domain.capability.ThermostatStatus
import network.marsys.smarthome.domain.capability.WindowDetection
import network.marsys.smarthome.domain.capability.capabilitiesOf
import network.marsys.smarthome.domain.capability.require
import network.marsys.smarthome.domain.zone.ZoneIdentifier

data class Thermostat(
    override val identifier: EntityIdentifier,
    override val naming: EntityNaming = Thermostat.naming(),
    override val state: Entity.State = State.Unknown,
    override val zone: ZoneIdentifier? = null,
) : Entity, Entity.Activatable {
    override val type: Entity.Type<*> = Thermostat

    override val active: Boolean
        get() = state is State.Known && state.status.value.current in setOf(
            ThermostatStatus.Status.Heating,
            ThermostatStatus.Status.Cooling,
        )

    sealed interface State : Entity.State {
        data class Known(
            val onOff: Capability.Required<OnOff>,
            val mode: Capability.Required<ThermostatMode>,
            val temperatures: Temperatures,
            val childLock: Capability.Optional<ChildLock> = Capability.Unsupported,
            val windowDetection: Capability.Optional<WindowDetection> = Capability.Unsupported,
            val scheduledMode: Capability.Optional<ScheduledMode> = Capability.Unsupported,
        ) : State, Entity.State.Known {
            override val capabilities: Collection<Capability<*, *>> =
                capabilitiesOf(
                    childLock,
                    mode,
                    onOff,
                    scheduledMode,
                    status,
                    temperatures.current,
                    temperatures.outdoor,
                    temperatures.target,
                    windowDetection,
                )

            val status: Capability.Computed<ThermostatStatus>
                get() = Capability.Computed(
                    value = ThermostatStatus(
                        current = ThermostatStatus.compute(
                            onOff = onOff.value,
                            mode = mode.value,
                            targetTemperature = temperatures.target.value.current,
                            currentTemperature = temperatures.current.value.current,
                        ),
                    ),
                )

            init {
                childLock.require(expected = Context.Empty)
                mode.require(expected = Context.Empty)
                onOff.require(expected = Context.Empty)
                scheduledMode.require(expected = Context.Empty)
                windowDetection.require(expected = Context.Empty)
            }

            override fun updateWith(
                capability: Capability<*, *>,
            ): Entity.State = when (capability) {
                is OnOff if capability.context == Context.Empty ->
                    copy(onOff = onOff.updateWith(capability = capability))

                is ThermostatMode if capability.context == Context.Empty ->
                    copy(mode = mode.updateWith(capability = capability))

                is TargetTemperature if capability.context == Context.Empty ->
                    copy(temperatures = temperatures.copy(target = temperatures.target.updateWith(capability)))

                is MeasureTemperature if capability.context == TemperatureType.Current ->
                    copy(temperatures = temperatures.copy(current = temperatures.current.updateWith(capability)))

                is MeasureTemperature if capability.context == TemperatureType.Outdoor ->
                    copy(temperatures = temperatures.copy(outdoor = temperatures.outdoor.updateWith(capability)))

                is MeasureTemperature if capability.context == Context.Empty ->
                    error("Context is required for 'measure temperature' capability")

                is ChildLock if capability.context == Context.Empty ->
                    copy(childLock = childLock.updateWith(capability))

                is WindowDetection if capability.context == Context.Empty ->
                    copy(windowDetection = windowDetection.updateWith(capability))

                is ScheduledMode if capability.context == Context.Empty ->
                    copy(scheduledMode = scheduledMode.updateWith(capability))

                else -> unsupportedCapabilityError(capability)
            }
        }

        data object Unknown : State, Entity.State.Unknown
    }

    data class Temperatures(
        val target: Capability.Required<TargetTemperature>,
        val current: Capability.Required<MeasureTemperature>,
        val outdoor: Capability.Optional<MeasureTemperature> = Capability.Unsupported,
    ) {
        init {
            current.require(expected = TemperatureType.Current)
            outdoor.require(expected = TemperatureType.Outdoor)
            target.require(expected = Context.Empty)
        }
    }

    sealed interface TemperatureType {
        data object Current : TemperatureType, Context.Element, Context.Key<Current> {
            override val key: Context.Key<*> = Current
        }

        data object Outdoor : TemperatureType, Context.Element, Context.Key<Outdoor> {
            override val key: Context.Key<*> = Outdoor
        }
    }

    companion object : Entity.Type<Thermostat> {
        override val defaultNamingKey = "thermostat"
    }
}
