package network.marsys.smarthome.domain.capability

import network.marsys.smarthome.domain.entity.EntityIdentifier
import network.marsys.smarthome.domain.unit.Dimension
import network.marsys.smarthome.domain.unit.Percent
import network.marsys.smarthome.domain.unit.Quantity
import network.marsys.smarthome.domain.unit.percent
import kotlin.math.roundToInt

@ConsistentCopyVisibility
data class Brightness private constructor(
    override val current: Quantity<Dimension.Ratio>,
    override val context: Context = Context.Empty,
    override val control: Control = Control.Controllable,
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

    @ConsistentCopyVisibility
    data class SetBrightness private constructor(
        override val entity: EntityIdentifier,
        val brightness: Quantity<Dimension.Ratio>,
        override val context: Context = Context.Empty,
    ) : Action.SetValue<Quantity<Dimension.Ratio>, Brightness> {
        override val type: Type<Brightness>
            get() = Brightness

        override val value: Quantity<Dimension.Ratio>
            get() = brightness

        companion object {
            operator fun invoke(
                entity: EntityIdentifier,
                brightness: Quantity<Dimension.Ratio>,
                context: Context = Context.Empty,
            ): SetBrightness = SetBrightness(
                entity = entity,
                brightness = normalize(brightness),
                context = context,
            )
        }
    }

    companion object : Type<Brightness> {
        operator fun invoke(
            current: Quantity<Dimension.Ratio>,
            context: Context = Context.Empty,
            control: Control = Control.Controllable,
        ) = Brightness(
            current = normalize(current),
            context = context,
            control = control,
        )

        private fun normalize(quantity: Quantity<Dimension.Ratio>): Quantity<Dimension.Ratio> {
            val percentage = (quantity into Percent).value

            require(percentage in 0.0..100.0) {
                "Brightness value must be between 0% and 100%, but was $percentage%."
            }

            return percentage
                .roundToInt()
                .percent
        }
    }
}
