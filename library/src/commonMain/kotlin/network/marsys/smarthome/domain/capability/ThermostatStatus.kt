package network.marsys.smarthome.domain.capability

import network.marsys.smarthome.domain.unit.Dimension
import network.marsys.smarthome.domain.unit.Quantity

data class ThermostatStatus(
    override val current: Status,
    override val context: Context = Context.Empty,
    override val control: Control = Control.Controllable,
) : Capability<ThermostatStatus.Status, ThermostatStatus>() {
    override val type: Type<ThermostatStatus>
        get() = ThermostatStatus

    override fun updateWith(value: Status, context: Context) =
        copy(
            current = value,
            context = context,
        )

    sealed interface Status {
        data object Off : Status
        data object Idle : Status
        data object Heating : Status
        data object Cooling : Status
    }

    companion object : Type<ThermostatStatus>
}
