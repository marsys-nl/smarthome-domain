package network.marsys.smarthome.domain.platform

import network.marsys.smarthome.domain.capability.Capability
import network.marsys.smarthome.domain.entity.Entity
import network.marsys.smarthome.domain.entity.EntityIdentifier
import kotlin.time.Instant

sealed interface PlatformEvent {
    data class CapabilityUpdated(
        val identifier: EntityIdentifier,
        val capability: Capability<*, *>,
        val occurredAt: Instant,
    ) : PlatformEvent

    data class EntityUpdated(
        val entity: Entity,
        val occurredAt: Instant,
    ) : PlatformEvent
}
