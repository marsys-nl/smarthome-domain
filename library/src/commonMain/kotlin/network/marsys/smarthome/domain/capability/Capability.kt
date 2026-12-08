package network.marsys.smarthome.domain.capability

import network.marsys.smarthome.domain.entity.Entity

sealed class Capability<T : Any, S : Capability<T, S>> {
    abstract val current: T
    abstract val context: Context
    abstract val type: Type<S>

    abstract val control: Control

    /**
     * Matches another capability by comparing the type, context, and current value.
     * This method is used to determine if two capabilities are equivalent in terms of their
     * type, context, and current value. It does not consider the control or configuration of
     * the capabilities.
     */
    @Suppress("UNCHECKED_CAST")
    fun matches(other: Capability<*, *>): Boolean =
        type == other.type &&
            context == other.context &&
            matches(other.current as T)

    open fun matches(other: T): Boolean =
        current == other

    internal fun updateWith(capability: Capability<*, *>): S {
        require(type == capability.type) {
            "Cannot update capability of type '$type' with capability of type '${capability.type}'."
        }

        require(context == capability.context) {
            "Cannot update capability with context '$context' with capability of context '${capability.context}'."
        }

        @Suppress("UNCHECKED_CAST")
        return updateWith(
            value = capability.current as T,
            context = capability.context,
        )
    }

    protected abstract fun updateWith(
        value: T,
        context: Context,
    ): S

    infix fun with(context: Context): S =
        updateWith(value = current, context = this.context + context)

    /*
     * Action
     */

    interface Action : Entity.Action {
        val context: Context

        interface SetValue<T : Any, S : Capability<T, S>> : Action {
            val type: Type<S>
            val value: T
        }
    }

    /*
     * Context
     */

    /**
     * Context is a set of additional information that can be associated with a capability.
     * It can be used to provide additional context for the capability, for example to
     * uniquely identify a capability in a specific context.
     */
    interface Context {
        operator fun <E : Element> get(key: Key<E>): E?
        operator fun plus(context: Context): Context

        operator fun contains(element: Element): Boolean =
            get(element.key) == element

        fun <R> fold(initial: R, operation: (R, Element) -> R): R

        interface Key<E : Element>

        interface Element : Context {
            val key: Key<*>

            @Suppress("UNCHECKED_CAST")
            override fun <E : Element> get(key: Key<E>): E? =
                takeIf { this.key == key } as? E

            override fun plus(context: Context): Context =
                CombinedContext.combine(left = this, right = context)

            override fun <R> fold(initial: R, operation: (R, Element) -> R): R =
                operation(initial, this)
        }

        /**
         * Represents an empty context with no elements.
         */
        data object Empty : Context {
            override fun <E : Element> get(key: Key<E>): E? = null

            override fun plus(context: Context): Context = context

            override fun <R> fold(initial: R, operation: (R, Element) -> R): R = initial
        }

        /**
         * Represents a context that combines multiple elements into a single context.
         */
        private class CombinedContext(
            private val elements: Map<Key<*>, Element>,
        ) : Context {
            @Suppress("UNCHECKED_CAST")
            override fun <E : Element> get(key: Key<E>): E? =
                elements[key] as E?

            override fun plus(context: Context): Context =
                combine(left = this, right = context)

            override fun <R> fold(initial: R, operation: (R, Element) -> R): R =
                elements.values.fold(
                    initial = initial,
                    operation = operation,
                )

            override fun equals(other: Any?): Boolean =
                other is CombinedContext && elements == other.elements

            override fun hashCode(): Int =
                elements.hashCode()

            companion object {
                fun combine(left: Context, right: Context): Context {
                    val elements = buildMap {
                        left.fold(Unit) { _, element ->
                            put(element.key, element)
                        }

                        right.fold(Unit) { _, element ->
                            put(element.key, element)
                        }
                    }

                    return when (elements.size) {
                        1 -> elements.values.single()
                        else -> CombinedContext(elements = elements)
                    }
                }
            }
        }
    }

    /*
     * Characteristics.
     */

    enum class Origin {
        Reported,
        Computed,
    }

    enum class Control {
        ReadOnly,
        Controllable,
    }

    interface ConfigurationAware<out C : Any> {
        val configuration: C
    }

    /*
     * Constraints
     */

    /**
     * Represents a constraint on a capability.
     */
    sealed interface Constraint<out C : Capability<*, *>>

    /**
     * Represents a constraint that indicates that the capability is present and has a value.
     */
    sealed interface Present<out C : Capability<*, *>> : Constraint<C> {
        val value: C

        val origin: Origin

        val context: Context
            get() = value.context

        val control: Control
            get() = value.control

        val type: Type<*>
            get() = value.type

        /**
         * Matches another present capability by comparing the type, context, control, and origin.
         * This method is used to determine if two present capabilities are equivalent in terms of their
         * type, context, control, and origin. It does, by design, not consider the current value or
         * configuration of the capabilities.
         */
        fun matches(other: Present<*>): Boolean =
            type == other.type &&
                context == other.context &&
                control == other.control &&
                origin == other.origin &&
                (value as? ConfigurationAware<*>)?.configuration ==
                (other.value as? ConfigurationAware<*>)?.configuration
    }

    /**
     * Represents a constraint that indicates that the capability is required and must have a value.
     */
    data class Required<C : Capability<*, *>>(
        override val value: C,
        override val origin: Origin = Origin.Reported,
    ) : Constraint<C>, Present<C> {
        fun updateWith(capability: C): Required<C> =
            copy(value = value.updateCurrentWith(capability = capability))
    }

    /**
     * Represents a constraint that indicates that the capability is optional and may or may not have a value.
     */
    sealed class Optional<out C : Capability<*, *>> : Constraint<C> {
        @Suppress("UNCHECKED_CAST")
        fun updateWith(capability: @UnsafeVariance C): Optional<C> =
            when (this) {
                is Available<*> -> update(capability = capability)
                else -> this
            } as Optional<C>
    }

    /**
     * Represents a constraint that indicates that the capability is unsupported and does not have a value.
     */
    data object Unsupported : Optional<Nothing>()

    /**
     * Represents a constraint that indicates that the capability is available and has a value.
     */
    data class Available<C : Capability<*, *>>(
        override val value: C,
        override val origin: Origin = Origin.Reported,
    ) : Optional<C>(), Present<C> {
        internal fun update(capability: Capability<*, *>): Available<C> =
            copy(value = value.updateCurrentWith(capability = capability))
    }

    companion object {
        fun <T : Capability<*, *>> optional(
            value: T?,
            origin: Origin = Origin.Reported,
        ) = when (value) {
            null -> Unsupported

            else -> Available(
                value = value,
                origin = origin,
            )
        }

        fun <T : Capability<*, *>> required(
            value: T,
            origin: Origin = Origin.Reported,
        ) = Required(
            value = value,
            origin = origin,
        )
    }

    /*
     * Query
     */

    sealed interface Query<C : Capability<*, *>> {
        val type: Type<C>
        val context: Context

        private data class Combined<C : Capability<*, *>>(
            override val type: Type<C>,
            override val context: Context,
        ) : Query<C>

        companion object {
            operator fun <C : Capability<*, *>> invoke(
                type: Type<C>,
                context: Context,
            ): Query<C> = Combined(type = type, context = context)
        }
    }

    /*
     * Type
     */

    interface Type<C : Capability<*, *>> : Query<C> {
        override val type: Type<C>
            get() = this

        override val context: Context
            get() = Context.Empty
    }
}

/*
 * Extensions
 */

val <T : Any, C : Capability<T, C>> Capability.Present<C>.current: T
    get() = value.current

infix fun <C : Capability<*, *>> Capability.Type<C>.with(context: Capability.Context): Capability.Query<C> =
    Capability.Query(type = this, context = context)

@Suppress("UNCHECKED_CAST")
private fun <C : Capability<*, *>> C.updateCurrentWith(capability: Capability<*, *>): C =
    updateWith(capability = capability) as C

internal fun Capability.Constraint<*>.require(expected: Capability.Context) {
    if (this is Capability.Present<*>) {
        require(context == expected) {
            "Capability '${type}' requires context '$expected', " +
                "but received '${context}'."
        }
    }
}

/*
 * Utility / helper functions
 */

internal fun capabilitiesOf(vararg capabilities: Capability.Constraint<*>): List<Capability.Present<*>> =
    capabilities
        .filterIsInstance<Capability.Present<*>>()
