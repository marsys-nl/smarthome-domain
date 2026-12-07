package network.marsys.smarthome.domain.capability

import network.marsys.smarthome.domain.entity.Entity
import network.marsys.smarthome.domain.entity.EntityIdentifier
import network.marsys.smarthome.domain.unit.Dimension
import network.marsys.smarthome.domain.unit.Quantity
import network.marsys.smarthome.domain.unit.celsius

data class TargetTemperature(
    override val current: Quantity<Dimension.Temperature>,
    override val context: Context = Context.Empty,
    override val control: Control = Control.Controllable,
    override val configuration: Configuration = Configuration(),
) : Capability<Quantity<Dimension.Temperature>, TargetTemperature>(),
    Capability.ConfigurationAware<TargetTemperature.Configuration> {

    override val type: Type<TargetTemperature>
        get() = TargetTemperature

    init {
        require(current in configuration.range) {
            "Current temperature $current is out of range. Given range: ${configuration.range}."
        }
    }

    override fun updateWith(value: Quantity<Dimension.Temperature>, context: Context) =
        copy(
            current = value,
            context = context,
        )

    data class Configuration(
        val range: ClosedRange<Quantity<Dimension.Temperature>> = defaultTemperatureRange,
    )

    data class SetTargetTemperature(
        override val entity: EntityIdentifier,
        val temperature: Quantity<Dimension.Temperature>,
        override val context: Context = Context.Empty,
    ) : Action.SetValue<Quantity<Dimension.Temperature>, TargetTemperature> {
        override val type: Type<TargetTemperature>
            get() = TargetTemperature

        override val value: Quantity<Dimension.Temperature>
            get() = temperature
    }

    companion object : Type<TargetTemperature> {
        private val MIN_TARGET_TEMPERATURE = 5.celsius
        private val MAX_TARGET_TEMPERATURE = 35.celsius

        private val defaultTemperatureRange = MIN_TARGET_TEMPERATURE..MAX_TARGET_TEMPERATURE
    }
}
