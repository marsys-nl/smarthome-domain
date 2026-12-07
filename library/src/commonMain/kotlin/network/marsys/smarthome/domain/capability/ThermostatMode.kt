package network.marsys.smarthome.domain.capability

data class ThermostatMode(
    override val current: Mode,
    override val context: Context = Context.Empty,
    override val control: Control = Control.Controllable,
    override val configuration: Configuration = Configuration(),
) : Capability<ThermostatMode.Mode, ThermostatMode>(),
    Capability.ConfigurationAware<ThermostatMode.Configuration> {

    override val type: Type<ThermostatMode>
        get() = ThermostatMode

    init {
        require(current in configuration.supported) {
            "Current mode '$current' is not supported. Supported modes are: ${configuration.supported}."
        }
    }

    fun supports(mode: Mode): Boolean = when (mode) {
        in configuration.supported -> true
        Mode.Heat if Mode.Auto in configuration.supported -> true
        Mode.Cool if Mode.Auto in configuration.supported -> true
        else -> false
    }

    override fun updateWith(value: Mode, context: Context) =
        copy(
            current = value,
            context = context,
        )

    enum class Mode {
        Heat,
        Cool,
        Auto,
    }

    data class Configuration(
        val supported: Set<Mode> = Mode.entries.toSet(),
    )

    companion object : Type<ThermostatMode>
}
