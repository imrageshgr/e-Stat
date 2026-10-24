package com.example.model

data class Tournament(
    val id: String,
    val title: String,
    val game: String,
    val mode: String,
    val schedule: String,
    val prizePool: String,
    val entryFee: String = "Free Entry",
    val organizerUsername: String,
    val organizerGmail: String,
    val slotsJoined: Int,
    val maxSlots: Int,
    val isJoined: Boolean = false,
    val liveStreamUrl: String? = null,
    val bracketType: String = "Single Elimination",
    val rules: String = "Standard competitive rule set. 15-minute check-in grace period.",
    val posterUrl: String = "",
    val isFeatured: Boolean = false,
    val category: String = "Tournament" // Tournament, Announcement, Event
)

data class StreamItem(
    val id: String,
    val tournamentId: String,
    val tournamentTitle: String,
    val game: String,
    val streamerName: String,
    val streamUrl: String,
    val viewerCount: Int,
    val posterUrl: String,
    val matchScore: String,
    val isLive: Boolean = true
)

data class ChatMessage(
    val id: String,
    val conversationId: String,
    val senderUsername: String,
    val text: String, // Strictly text-only
    val timestamp: String,
    val isMine: Boolean
)

data class FriendConnection(
    val id: String,
    val username: String, // e.g. @valkyrie_aim
    val fullName: String,
    val gmail: String, // Gmail ID exclusively - zero phone numbers
    val isFriend: Boolean = true,
    val isOnline: Boolean = true,
    val statusText: String = "In Ranked Queue",
    val lastMessage: String? = null,
    val lastMessageTime: String = "Just now",
    val unreadCount: Int = 0
)

data class EventComment(
    val id: String,
    val tournamentId: String,
    val authorUsername: String,
    val authorGmail: String,
    val commentText: String,
    val timestamp: String
)

data class GameplayClip(
    val id: String,
    val title: String,
    val game: String,
    val duration: String,
    val viewsCount: Int,
    val clipUrl: String,
    val thumbnailUrl: String,
    val uploadedAt: String
)

data class GameRank(
    val game: String,
    val rankTier: String,
    val rankDivision: String,
    val competitivePoints: String
)

data class Achievement(
    val id: String,
    val title: String,
    val game: String,
    val date: String,
    val placement: String // e.g. "1st Place", "MVP"
)

data class EsportsProfile(
    val username: String,
    val fullName: String,
    val gmail: String, // Strictly Gmail ID
    val bio: String,
    val followersCount: Int,
    val followingCount: Int,
    val friendsCount: Int,
    val winRate: String,
    val kdRatio: String,
    val totalMatches: Int,
    val tournamentsWon: Int,
    val gameRanks: List<GameRank>,
    val achievements: List<Achievement>,
    val isFollowing: Boolean = false,
    val isFriend: Boolean = false
)
