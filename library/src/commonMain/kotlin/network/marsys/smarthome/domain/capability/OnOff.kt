package network.marsys.smarthome.domain.capability

import network.marsys.smarthome.domain.entity.EntityIdentifier

data class OnOff(
    override val current: Boolean,
    override val context: Context = Context.Empty,
    override val control: Control = Control.Controllable,
) : Capability<Boolean, OnOff>() {
    override val type: Type<OnOff>
        get() = OnOff

    override fun updateWith(value: Boolean, context: Context) =
        copy(
            current = value,
            context = context,
        )

    sealed interface Toggle : Action.SetValue<Boolean, OnOff> {
        override val type: Type<OnOff>
            get() = OnOff

        data class On(
            override val entity: EntityIdentifier,
            override val context: Context = Context.Empty,
        ) : Toggle {
            override val value: Boolean
                get() = true
        }

        data class Off(
            override val entity: EntityIdentifier,
            override val context: Context = Context.Empty,
        ) : Toggle {
            override val value: Boolean
                get() = false
        }
    }

    companion object : Type<OnOff>
}
