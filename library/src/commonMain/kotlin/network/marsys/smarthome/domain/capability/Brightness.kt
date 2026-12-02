package network.marsys.smarthome.domain.capability

import network.marsys.smarthome.domain.entity.EntityIdentifier
import network.marsys.smarthome.domain.unit.Dimension
import network.marsys.smarthome.domain.unit.Quantity

data class Brightness(
    override val current: Quantity<Dimension.Ratio>,
    override val context: Context = Context.Empty,
) : Capability<Quantity<Dimension.Ratio>, Brightness>() {
    override val type: Type<Brightness>
        get() = Brightness

    override fun matches(other: Quantity<Dimension.Ratio>): Boolean =
        current.compareTo(other) == 0

    override fun updateWith(value: Quantity<Dimension.Ratio>, context: Context) =
        copy(
            current = value,
            context = context,
        )

    data class SetBrightness(
        override val entity: EntityIdentifier,
        val brightness: Quantity<Dimension.Ratio>,
        override val context: Context = Context.Empty,
    ) : Action.SetValue<Quantity<Dimension.Ratio>, Brightness> {
        override val type: Type<Brightness>
            get() = Brightness

        override val value: Quantity<Dimension.Ratio>
            get() = brightness
    }

    companion object : Type<Brightness>
}
