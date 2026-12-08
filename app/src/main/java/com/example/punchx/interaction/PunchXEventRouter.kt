package com.example.punchx.interaction

/**
 * Minimal, privacy-first event contract shared by PUNCHX Stage 1 features.
 * Events carry metadata only; notification text and remote inputs are intentionally excluded.
 */
enum class PunchXEventType {
    NOTIFICATION_RECEIVED,
    IMPORTANT_NOTIFICATION,
    MESSAGE_NOTIFICATION,
    MISSED_CALL,
    NOTIFICATION_CLEARED,
    ASSISTANT_OPENED,
    QUICK_ACTION_STARTED,
    QUICK_ACTION_SUCCEEDED,
    QUICK_ACTION_FAILED
}

data class PunchXInteractionEvent(
    val id: String,
    val type: PunchXEventType,
    val occurredAtEpochMillis: Long,
    val sourcePackage: String? = null,
    val actionId: String? = null
)

/** Consumers must be short-running and must not block Android service callbacks. */
fun interface PunchXEventConsumer {
    fun onEvent(event: PunchXInteractionEvent)
}

/**
 * In-process fan-out for Stage 1. This is deliberately not a persistent queue or network bus.
 * Callers own lifecycle registration and must unregister when their component is destroyed.
 */
class PunchXEventRouter {
    private val consumers = java.util.concurrent.CopyOnWriteArraySet<PunchXEventConsumer>()

    fun register(consumer: PunchXEventConsumer) {
        consumers.add(consumer)
    }

    fun unregister(consumer: PunchXEventConsumer) {
        consumers.remove(consumer)
    }

    fun dispatch(event: PunchXInteractionEvent) {
        consumers.forEach { consumer ->
            try {
                consumer.onEvent(event)
            } catch (_: RuntimeException) {
                // One UI consumer must not prevent delivery to other registered consumers.
            }
        }
    }

    val consumerCount: Int
        get() = consumers.size
}
