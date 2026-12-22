package network.marsys.smarthome.domain.capability

import network.marsys.smarthome.domain.unit.Dimension
import network.marsys.smarthome.domain.unit.Quantity

data class MeasureEnergy(
    override val current: Quantity<Dimension.Energy>,
    override val context: Context = Context.Empty,
) : Capability<Quantity<Dimension.Energy>, MeasureEnergy>() {
    override val control: Control
        get() = Control.ReadOnly

    override val type: Type<MeasureEnergy>
        get() = MeasureEnergy

    override fun updateWith(value: Quantity<Dimension.Energy>, context: Context) =
        copy(
            current = value,
            context = context,
        )

    companion object : Type<MeasureEnergy>
}
