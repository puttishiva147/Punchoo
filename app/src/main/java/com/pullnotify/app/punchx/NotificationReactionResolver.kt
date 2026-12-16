package com.pullnotify.app.punchx

/**
 * Maps Android notification metadata to a presentation reaction.
 * Notification body text is never inspected by this resolver.
 *
 * This is a pure mapping contract; the notification listener integration and
 * character-specific rendering remain separate implementation steps.
 */
enum class CharacterReaction {
    MESSAGE,
    MISSED_CALL,
    IMPORTANT,
    GENERAL,
    CLEARED
}

object NotificationReactionResolver {
    fun resolve(
        category: String?,
        isClearEvent: Boolean = false,
        isImportant: Boolean = false
    ): CharacterReaction {
        if (isClearEvent) return CharacterReaction.CLEARED
        if (isImportant) return CharacterReaction.IMPORTANT

        return when (category) {
            android.app.Notification.CATEGORY_MESSAGE,
            android.app.Notification.CATEGORY_EMAIL,
            android.app.Notification.CATEGORY_SOCIAL -> CharacterReaction.MESSAGE

            android.app.Notification.CATEGORY_MISSED_CALL -> CharacterReaction.MISSED_CALL

            else -> CharacterReaction.GENERAL
        }
    }
}
