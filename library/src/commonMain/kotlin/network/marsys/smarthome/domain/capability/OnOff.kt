package network.marsys.smarthome.domain.capability

import network.marsys.smarthome.domain.entity.EntityIdentifier

data class OnOff(
    override val current: Boolean,
    override val context: Context = Context.Empty,
) : Capability<Boolean, OnOff>() {
    override val type: Type<OnOff>
        get() = OnOff

    override fun updateWith(value: Boolean, context: Context) =
        copy(
            current = value,
            context = context,
        )

    sealed interface Toggle : Action.Stateful<OnOff> {
        data class On(
            override val entity: EntityIdentifier,
            override val context: Context = Context.Empty,
        ) : Toggle {
            override val desired: OnOff
                get() = OnOff(
                    current = true,
                    context = context,
                )
        }

        data class Off(
            override val entity: EntityIdentifier,
            override val context: Context = Context.Empty,
        ) : Toggle {
            override val desired: OnOff
                get() = OnOff(
                    current = false,
                    context = context,
                )
        }
    }

    companion object : Type<OnOff>
}
