package network.marsys.smarthome.domain.capability

import network.marsys.smarthome.domain.unit.Dimension
import network.marsys.smarthome.domain.unit.Quantity

data class MeasurePower(
    override val current: Quantity<Dimension.Power>,
    override val context: Context = Context.Empty,
) : Capability<Quantity<Dimension.Power>, MeasurePower>() {
    override val control: Control
        get() = Control.ReadOnly

    override val type: Type<MeasurePower>
        get() = MeasurePower

    override fun updateWith(value: Quantity<Dimension.Power>, context: Context) =
        copy(
            current = value,
            context = context,
        )

    companion object : Type<MeasurePower>
}
