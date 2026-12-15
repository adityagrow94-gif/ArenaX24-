package com.example.data.model

enum class TournamentCategory(
    val displayName: String,
    val shortLabel: String,
    val defaultMode: String,
    val defaultMap: String,
    val defaultMatchType: String,
    val defaultBannerKey: String
) {
    FULL_MAP_SOLO("Full Map Solo", "Solo BR", "Battle Royale", "Bermuda", "Solo", "banner_solo"),
    LONE_WOLF_1V1("Lone Wolf 1v1", "LW 1v1", "Lone Wolf", "Iron Cage", "1v1", "banner_squad"),
    LONE_WOLF_2V2("Lone Wolf 2v2", "LW 2v2", "Lone Wolf", "Iron Cage", "2v2", "banner_squad"),
    CLASH_SQUAD_1V1("Clash Squad 1v1", "CS 1v1", "Clash Squad", "Nexterra", "1v1", "hero_arena"),
    CLASH_SQUAD_2V2("Clash Squad 2v2", "CS 2v2", "Clash Squad", "Kalahari", "2v2", "hero_arena"),
    FREE_MATCH("Free Match", "Free Match", "Battle Royale", "Purgatory", "Open", "banner_solo"),
    NIGHT_MODE("Night Mode", "Night Ops", "Night Battle", "Bermuda Night", "Solo / Duo", "hero_arena");

    companion object {
        fun fromRaw(raw: String?): TournamentCategory =
            entries.firstOrNull { it.name == raw } ?: FULL_MAP_SOLO
    }
}

enum class TournamentStatus(val label: String) {
    UPCOMING("Upcoming"),
    REGISTRATION_OPEN("Registration Open"),
    FULL("Full"),
    ONGOING("Ongoing"),
    COMPLETED("Completed"),
    CANCELLED("Cancelled");

    companion object {
        fun fromRaw(raw: String?): TournamentStatus =
            entries.firstOrNull { it.name == raw } ?: UPCOMING
    }
}

enum class AccountStatus(val label: String) {
    ACTIVE("Active"),
    SUSPENDED("Suspended");

    companion object {
        fun fromRaw(raw: String?): AccountStatus =
            entries.firstOrNull { it.name == raw } ?: ACTIVE
    }
}

enum class RegistrationStatus(val label: String) {
    APPROVED("Approved"),
    PENDING("Pending"),
    REJECTED("Rejected"),
    CANCELLED("Cancelled");

    companion object {
        fun fromRaw(raw: String?): RegistrationStatus =
            entries.firstOrNull { it.name == raw } ?: PENDING
    }
}

enum class AnnouncementCategory(val label: String) {
    TOURNAMENT("Tournament"),
    SYSTEM("System"),
    REWARD("Reward"),
    URGENT("Urgent");

    companion object {
        fun fromRaw(raw: String?): AnnouncementCategory =
            entries.firstOrNull { it.name == raw } ?: SYSTEM
    }
}

enum class TransactionType(val label: String) {
    DAILY_LOGIN("Daily Login"),
    PARTICIPATION("Participation"),
    ACHIEVEMENT("Achievement"),
    ADMIN_AWARD("Admin Award"),
    TOURNAMENT_BONUS("Match Bonus");

    companion object {
        fun fromRaw(raw: String?): TransactionType =
            entries.firstOrNull { it.name == raw } ?: ACHIEVEMENT
    }
}

enum class TicketCategory(val label: String) {
    TOURNAMENT("Tournament Issue"),
    ROOM_CREDENTIALS("Room ID / Password"),
    COINS_REWARDS("Virtual Coins"),
    ACCOUNT("Account & UID"),
    BUG_REPORT("Bug Report"),
    OTHER("Other");

    companion object {
        fun fromRaw(raw: String?): TicketCategory =
            entries.firstOrNull { it.name == raw } ?: OTHER
    }
}

enum class TicketStatus(val label: String) {
    OPEN("Open"),
    IN_PROGRESS("In Progress"),
    RESOLVED("Resolved"),
    CLOSED("Closed");

    companion object {
        fun fromRaw(raw: String?): TicketStatus =
            entries.firstOrNull { it.name == raw } ?: OPEN
    }
}

enum class NotificationType(val label: String) {
    TOURNAMENT_PUBLISHED("Tournament Published"),
    REGISTRATION_CONFIRMED("Registration Confirmed"),
    MATCH_STARTING("Match Starting Soon"),
    ROOM_RELEASED("Room Details Released"),
    RESULT_PUBLISHED("Result Published"),
    ANNOUNCEMENT("New Announcement");

    companion object {
        fun fromRaw(raw: String?): NotificationType =
            entries.firstOrNull { it.name == raw } ?: ANNOUNCEMENT
    }
}

enum class LeaderboardFilter(val label: String) {
    DAILY("Daily"),
    WEEKLY("Weekly"),
    MONTHLY("Monthly"),
    ALL_TIME("All Time")
}
