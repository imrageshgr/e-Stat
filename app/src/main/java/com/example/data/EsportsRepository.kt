package com.example.data

import com.example.model.Achievement
import com.example.model.ChatMessage
import com.example.model.EsportsProfile
import com.example.model.EventComment
import com.example.model.FriendConnection
import com.example.model.GameRank
import com.example.model.GameplayClip
import com.example.model.StreamItem
import com.example.model.Tournament
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import java.util.UUID

class EsportsRepository {

    // Tournament & Events Feed State
    private val _tournaments = MutableStateFlow<List<Tournament>>(getInitialTournaments())
    val tournaments: StateFlow<List<Tournament>> = _tournaments.asStateFlow()

    // Live Streams State
    private val _streams = MutableStateFlow<List<StreamItem>>(getInitialStreams())
    val streams: StateFlow<List<StreamItem>> = _streams.asStateFlow()

    // Connected Friends & Mutual Followers State
    private val _friends = MutableStateFlow<List<FriendConnection>>(getInitialFriends())
    val friends: StateFlow<List<FriendConnection>> = _friends.asStateFlow()

    // 1-on-1 Direct Messages (conversationId / friendId -> List<ChatMessage>)
    private val _directMessages = MutableStateFlow<Map<String, List<ChatMessage>>>(getInitialMessages())
    val directMessages: StateFlow<Map<String, List<ChatMessage>>> = _directMessages.asStateFlow()

    // Event Public Chat / Comments (tournamentId -> List<EventComment>)
    private val _eventComments = MutableStateFlow<Map<String, List<EventComment>>>(getInitialComments())
    val eventComments: StateFlow<Map<String, List<EventComment>>> = _eventComments.asStateFlow()

    // User Profile Portfolio & Records State
    private val _profile = MutableStateFlow<EsportsProfile>(getInitialProfile())
    val profile: StateFlow<EsportsProfile> = _profile.asStateFlow()

    // Gameplay Clips Showcase State
    private val _gameplayClips = MutableStateFlow<List<GameplayClip>>(getInitialClips())
    val gameplayClips: StateFlow<List<GameplayClip>> = _gameplayClips.asStateFlow()

    // Actions
    fun joinTournament(tournamentId: String) {
        _tournaments.update { list ->
            list.map { t ->
                if (t.id == tournamentId) {
                    val newJoined = !t.isJoined
                    val newSlots = if (newJoined) (t.slotsJoined + 1).coerceAtMost(t.maxSlots) else (t.slotsJoined - 1).coerceAtLeast(0)
                    t.copy(isJoined = newJoined, slotsJoined = newSlots)
                } else t
            }
        }
    }

    fun createTournament(
        title: String,
        game: String,
        mode: String,
        schedule: String,
        prizePool: String,
        entryFee: String,
        maxSlots: Int,
        bracketType: String,
        rules: String,
        liveStreamUrl: String?,
        posterUrl: String = ""
    ): Tournament {
        val newId = UUID.randomUUID().toString().take(8)
        val defaultPoster = if (posterUrl.isNotBlank()) posterUrl else getPosterForGame(game)
        val newTournament = Tournament(
            id = newId,
            title = title,
            game = game,
            mode = mode,
            schedule = schedule,
            prizePool = prizePool,
            entryFee = if (entryFee.isBlank()) "Free Entry" else entryFee,
            organizerUsername = _profile.value.username,
            organizerGmail = _profile.value.gmail,
            slotsJoined = 1,
            maxSlots = maxSlots,
            isJoined = true,
            liveStreamUrl = liveStreamUrl,
            bracketType = bracketType,
            rules = rules,
            posterUrl = defaultPoster,
            isFeatured = false,
            category = "Tournament"
        )
        _tournaments.update { listOf(newTournament) + it }

        // If a stream link was provided, register stream aggregator
        if (!liveStreamUrl.isNullOrBlank()) {
            val newStream = StreamItem(
                id = UUID.randomUUID().toString().take(8),
                tournamentId = newId,
                tournamentTitle = title,
                game = game,
                streamerName = _profile.value.username,
                streamUrl = liveStreamUrl,
                viewerCount = 1,
                posterUrl = defaultPoster,
                matchScore = "Starting Soon • Bracket Seeding",
                isLive = true
            )
            _streams.update { listOf(newStream) + it }
        }

        // Initialize empty comments lobby
        _eventComments.update { current ->
            current + (newId to listOf(
                EventComment(
                    id = UUID.randomUUID().toString(),
                    tournamentId = newId,
                    authorUsername = _profile.value.username,
                    authorGmail = _profile.value.gmail,
                    commentText = "Tournament lobby officially open! Welcome participants. Please review check-in rules.",
                    timestamp = "Just now"
                )
            ))
        }

        return newTournament
    }

    fun addLiveStream(
        tournamentTitle: String,
        game: String,
        streamUrl: String,
        streamerName: String,
        matchScore: String = "Round 1 Live"
    ) {
        val newStream = StreamItem(
            id = UUID.randomUUID().toString().take(8),
            tournamentId = UUID.randomUUID().toString().take(8),
            tournamentTitle = tournamentTitle,
            game = game,
            streamerName = streamerName,
            streamUrl = streamUrl,
            viewerCount = 42,
            posterUrl = getPosterForGame(game),
            matchScore = matchScore,
            isLive = true
        )
        _streams.update { listOf(newStream) + it }
    }

    fun sendDirectMessage(friendId: String, text: String) {
        if (text.isBlank()) return
        val currentMessages = _directMessages.value[friendId].orEmpty()
        val newMessage = ChatMessage(
            id = UUID.randomUUID().toString(),
            conversationId = friendId,
            senderUsername = _profile.value.username,
            text = text.trim(),
            timestamp = "Just now",
            isMine = true
        )
        _directMessages.update { map ->
            map + (friendId to (currentMessages + newMessage))
        }

        // Update friend last message
        _friends.update { list ->
            list.map { f ->
                if (f.id == friendId) {
                    f.copy(lastMessage = text.trim(), lastMessageTime = "Just now")
                } else f
            }
        }
    }

    fun postEventComment(tournamentId: String, text: String) {
        if (text.isBlank()) return
        val currentList = _eventComments.value[tournamentId].orEmpty()
        val newComment = EventComment(
            id = UUID.randomUUID().toString(),
            tournamentId = tournamentId,
            authorUsername = _profile.value.username,
            authorGmail = _profile.value.gmail,
            commentText = text.trim(),
            timestamp = "Just now"
        )
        _eventComments.update { map ->
            map + (tournamentId to (currentList + newComment))
        }
    }

    fun uploadGameplayClip(
        title: String,
        game: String,
        duration: String,
        clipUrl: String
    ) {
        val newClip = GameplayClip(
            id = UUID.randomUUID().toString().take(8),
            title = title,
            game = game,
            duration = if (duration.isBlank()) "0:45" else duration,
            viewsCount = 1,
            clipUrl = clipUrl,
            thumbnailUrl = getPosterForGame(game),
            uploadedAt = "Just now"
        )
        _gameplayClips.update { listOf(newClip) + it }
    }

    fun toggleFriendConnection(friendId: String) {
        _friends.update { list ->
            list.map { f ->
                if (f.id == friendId) f.copy(isFriend = !f.isFriend) else f
            }
        }
    }

    fun toggleProfileFollow() {
        _profile.update { p ->
            val next = !p.isFollowing
            p.copy(
                isFollowing = next,
                followersCount = if (next) p.followersCount + 1 else p.followersCount - 1
            )
        }
    }

    fun toggleProfileFriend() {
        _profile.update { p ->
            val next = !p.isFriend
            p.copy(
                isFriend = next,
                friendsCount = if (next) p.friendsCount + 1 else p.friendsCount - 1
            )
        }
    }

    // Helper for visual game posters
    private fun getPosterForGame(game: String): String {
        return when {
            game.contains("Valorant", ignoreCase = true) ->
                "https://images.unsplash.com/photo-1542751371-adc38448a05e?w=800&q=80"
            game.contains("Apex", ignoreCase = true) ->
                "https://images.unsplash.com/photo-1511512578047-dfb367046420?w=800&q=80"
            game.contains("CS", ignoreCase = true) || game.contains("Counter", ignoreCase = true) ->
                "https://images.unsplash.com/photo-1552824796-015e100e461f?w=800&q=80"
            game.contains("Rocket", ignoreCase = true) ->
                "https://images.unsplash.com/photo-1538481199705-c710c4e965fc?w=800&q=80"
            else ->
                "https://images.unsplash.com/photo-1518709268805-4e9042af9f23?w=800&q=80"
        }
    }

    private fun getInitialTournaments(): List<Tournament> = listOf(
        Tournament(
            id = "tourn-01",
            title = "Apex Predator Invitational Season 4",
            game = "Apex Legends",
            mode = "Squad (Trio)",
            schedule = "Saturday • 19:00 UTC",
            prizePool = "$10,000 USD",
            entryFee = "Free Entry",
            organizerUsername = "@respawn_circuit",
            organizerGmail = "circuit.organizer@gmail.com",
            slotsJoined = 54,
            maxSlots = 60,
            isJoined = false,
            liveStreamUrl = "https://twitch.tv/esports_live_championship",
            bracketType = "Battle Royale Points + Match Point",
            rules = "6 matches total. ALGS standard scoring system. 35 threshold for match point.",
            posterUrl = "https://images.unsplash.com/photo-1511512578047-dfb367046420?w=800&q=80",
            isFeatured = true,
            category = "Tournament"
        ),
        Tournament(
            id = "tourn-02",
            title = "Valorant Masters Open: Radiant Clash",
            game = "Valorant",
            mode = "5v5 Competitive",
            schedule = "Tomorrow • 17:30 UTC",
            prizePool = "$5,000 USD",
            entryFee = "Free Entry",
            organizerUsername = "@riot_affiliate",
            organizerGmail = "tournaments.master@gmail.com",
            slotsJoined = 28,
            maxSlots = 32,
            isJoined = true,
            liveStreamUrl = "https://youtube.com/live/valorant_open_stage",
            bracketType = "Double Elimination",
            rules = "Standard VCT map pool. Veto process 30 mins prior to match. OT win by two.",
            posterUrl = "https://images.unsplash.com/photo-1542751371-adc38448a05e?w=800&q=80",
            isFeatured = true,
            category = "Tournament"
        ),
        Tournament(
            id = "tourn-03",
            title = "Global Offensive Pro Series Major",
            game = "CS2",
            mode = "5v5 Demolition",
            schedule = "Nov 15, 2026 • 20:00 UTC",
            prizePool = "$15,000 USD",
            entryFee = "Free Entry",
            organizerUsername = "@counter_champs",
            organizerGmail = "cs2major.desk@gmail.com",
            slotsJoined = 48,
            maxSlots = 64,
            isJoined = false,
            liveStreamUrl = "https://twitch.tv/cs2_pro_stream",
            bracketType = "Swiss System -> Single Elimination",
            rules = "MR12 standard. Anti-cheat client mandatory. Overtime MR3 $10,000.",
            posterUrl = "https://images.unsplash.com/photo-1552824796-015e100e461f?w=800&q=80",
            isFeatured = false,
            category = "Tournament"
        ),
        Tournament(
            id = "tourn-04",
            title = "Supersonic Aerial Cup",
            game = "Rocket League",
            mode = "3v3 Standard",
            schedule = "Sunday • 16:00 UTC",
            prizePool = "$2,500 USD",
            entryFee = "Free Entry",
            organizerUsername = "@soccar_league",
            organizerGmail = "soccar.official@gmail.com",
            slotsJoined = 16,
            maxSlots = 32,
            isJoined = false,
            liveStreamUrl = "https://twitch.tv/rocket_league_clash",
            bracketType = "Single Elimination",
            rules = "Best of 5 series. Grand finals Best of 7 with bracket reset for lower seed.",
            posterUrl = "https://images.unsplash.com/photo-1538481199705-c710c4e965fc?w=800&q=80",
            isFeatured = false,
            category = "Tournament"
        ),
        Tournament(
            id = "tourn-05",
            title = "Platform Update: Zero-Latency Chat & Google Auth Verified",
            game = "Platform System",
            mode = "All Roster",
            schedule = "Active Notice",
            prizePool = "Security Upgrade",
            entryFee = "All Players",
            organizerUsername = "@system_operations",
            organizerGmail = "platform.support@gmail.com",
            slotsJoined = 100,
            maxSlots = 100,
            isJoined = false,
            liveStreamUrl = null,
            bracketType = "Notice",
            rules = "Strict privacy policy enforced. Phone numbers removed; official contact via Gmail ID exclusively.",
            posterUrl = "https://images.unsplash.com/photo-1526374965328-7f61d4dc18c5?w=800&q=80",
            isFeatured = false,
            category = "Announcement"
        )
    )

    private fun getInitialStreams(): List<StreamItem> = listOf(
        StreamItem(
            id = "stream-01",
            tournamentId = "tourn-02",
            tournamentTitle = "Radiant Clash Semifinals",
            game = "Valorant",
            streamerName = "@official_broadcast",
            streamUrl = "https://youtube.com/live/valorant_open_stage",
            viewerCount = 1420,
            posterUrl = "https://images.unsplash.com/photo-1542751371-adc38448a05e?w=800&q=80",
            matchScore = "Map 2 (Bind): Sentinels 9 - 7 Fnatic",
            isLive = true
        ),
        StreamItem(
            id = "stream-02",
            tournamentId = "tourn-01",
            tournamentTitle = "Apex Predator Invitational Finals",
            game = "Apex Legends",
            streamerName = "@algs_caster_hub",
            streamUrl = "https://twitch.tv/esports_live_championship",
            viewerCount = 3890,
            posterUrl = "https://images.unsplash.com/photo-1511512578047-dfb367046420?w=800&q=80",
            matchScore = "Game 4 of 6: 14 Teams Alive • Ring 3 Closing",
            isLive = true
        ),
        StreamItem(
            id = "stream-03",
            tournamentId = "tourn-03",
            tournamentTitle = "CS2 Major Swiss Round 3",
            game = "CS2",
            streamerName = "@starladder_live",
            streamUrl = "https://twitch.tv/cs2_pro_stream",
            viewerCount = 2150,
            posterUrl = "https://images.unsplash.com/photo-1552824796-015e100e461f?w=800&q=80",
            matchScore = "Nuke: NaVi 11 - 10 FaZe Clan",
            isLive = true
        )
    )

    private fun getInitialFriends(): List<FriendConnection> = listOf(
        FriendConnection(
            id = "friend-01",
            username = "@valkyrie_aim",
            fullName = "Elena Rostova",
            gmail = "elena.aim@gmail.com",
            isFriend = true,
            isOnline = true,
            statusText = "Warmup Deathmatch • Looking for Duo",
            lastMessage = "Are you ready for the Radiant Clash bracket check-in?",
            lastMessageTime = "12m ago",
            unreadCount = 1
        ),
        FriendConnection(
            id = "friend-02",
            username = "@nexus_sniper",
            fullName = "Marcus Trent",
            gmail = "trent.marcus.esports@gmail.com",
            isFriend = true,
            isOnline = true,
            statusText = "In Custom Scrim Lobby",
            lastMessage = "Sent the tactical notes to your Gmail.",
            lastMessageTime = "1h ago",
            unreadCount = 0
        ),
        FriendConnection(
            id = "friend-03",
            username = "@frost_igl",
            fullName = "Kai Chen",
            gmail = "kai.frost.igl@gmail.com",
            isFriend = true,
            isOnline = false,
            statusText = "Offline • Last seen 3h ago",
            lastMessage = "GGs yesterday, our retakes were clean.",
            lastMessageTime = "Yesterday",
            unreadCount = 0
        ),
        FriendConnection(
            id = "friend-04",
            username = "@blitz_entry",
            fullName = "Darius Cole",
            gmail = "darius.blitz@gmail.com",
            isFriend = true,
            isOnline = true,
            statusText = "Streaming Ranked",
            lastMessage = "Check out the tournament rules in Tab 3.",
            lastMessageTime = "2d ago",
            unreadCount = 0
        )
    )

    private fun getInitialMessages(): Map<String, List<ChatMessage>> = mapOf(
        "friend-01" to listOf(
            ChatMessage(
                id = "m1",
                conversationId = "friend-01",
                senderUsername = "@valkyrie_aim",
                text = "Hey! Saw you registered for the Valorant Masters tournament.",
                timestamp = "14:10",
                isMine = false
            ),
            ChatMessage(
                id = "m2",
                conversationId = "friend-01",
                senderUsername = "@player_one",
                text = "Yeah, bracket locks in 2 hours. Our squad has been running Ascent executes.",
                timestamp = "14:12",
                isMine = true
            ),
            ChatMessage(
                id = "m3",
                conversationId = "friend-01",
                senderUsername = "@valkyrie_aim",
                text = "Are you ready for the Radiant Clash bracket check-in?",
                timestamp = "14:25",
                isMine = false
            )
        ),
        "friend-02" to listOf(
            ChatMessage(
                id = "m4",
                conversationId = "friend-02",
                senderUsername = "@nexus_sniper",
                text = "I analyzed our Game 3 replay from the Apex cup.",
                timestamp = "11:05",
                isMine = false
            ),
            ChatMessage(
                id = "m5",
                conversationId = "friend-02",
                senderUsername = "@nexus_sniper",
                text = "Sent the tactical notes to your Gmail.",
                timestamp = "11:06",
                isMine = false
            )
        )
    )

    private fun getInitialComments(): Map<String, List<EventComment>> = mapOf(
        "tourn-02" to listOf(
            EventComment(
                id = "c1",
                tournamentId = "tourn-02",
                authorUsername = "@riot_affiliate",
                authorGmail = "tournaments.master@gmail.com",
                commentText = "All team captains please report to discord/lobby for map veto 30 minutes before match start.",
                timestamp = "1h ago"
            ),
            EventComment(
                id = "c2",
                tournamentId = "tourn-02",
                authorUsername = "@valkyrie_aim",
                authorGmail = "elena.aim@gmail.com",
                commentText = "Looking for +1 substitute controller player. Reach out to my Gmail!",
                timestamp = "35m ago"
            ),
            EventComment(
                id = "c3",
                tournamentId = "tourn-02",
                authorUsername = "@phantom_strike",
                authorGmail = "player.contact@gmail.com",
                commentText = "Team Phantom locked in. Excited for the match point series!",
                timestamp = "10m ago"
            )
        ),
        "tourn-01" to listOf(
            EventComment(
                id = "c4",
                tournamentId = "tourn-01",
                authorUsername = "@respawn_circuit",
                authorGmail = "circuit.organizer@gmail.com",
                commentText = "Custom match codes will be dispatched to registered players 15 minutes before round 1.",
                timestamp = "2h ago"
            )
        )
    )

    private fun getInitialProfile(): EsportsProfile = EsportsProfile(
        username = "@phantom_strike",
        fullName = "Alex Vance",
        gmail = "player.contact@gmail.com", // Strictly Gmail ID
        bio = "Professional Competitive FPS Player • Radiant VCT Contender • Apex Predator S18-S22. Focused on high-tier tournament play.",
        followersCount = 1840,
        followingCount = 342,
        friendsCount = 42,
        winRate = "68.4%",
        kdRatio = "2.42",
        totalMatches = 842,
        tournamentsWon = 12,
        gameRanks = listOf(
            GameRank("Valorant", "Radiant", "Top 500", "840 RR"),
            GameRank("Apex Legends", "Predator", "Division 1", "34,200 RP"),
            GameRank("CS2", "Global Elite", "Faceit Level 10", "2,840 ELO"),
            GameRank("Rocket League", "Grand Champion II", "Division 3", "1,620 MMR")
        ),
        achievements = listOf(
            Achievement("ach-1", "Radiant Invitational Champion", "Valorant", "Oct 2026", "1st Place • MVP"),
            Achievement("ach-2", "ALGS Regional Challenger", "Apex Legends", "Aug 2026", "2nd Place"),
            Achievement("ach-3", "RedBull Solo Clutch Major", "CS2", "May 2026", "1st Place"),
            Achievement("ach-4", "Masters Winter Open", "Valorant", "Jan 2026", "Quarter-Finalist")
        ),
        isFollowing = false,
        isFriend = false
    )

    private fun getInitialClips(): List<GameplayClip> = listOf(
        GameplayClip(
            id = "clip-01",
            title = "1v4 Retake Clutch with Sheriff on A Site",
            game = "Valorant",
            duration = "0:38",
            viewsCount = 3420,
            clipUrl = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/WeAreGoingOnBullrun.mp4",
            thumbnailUrl = "https://images.unsplash.com/photo-1542751371-adc38448a05e?w=800&q=80",
            uploadedAt = "2 days ago"
        ),
        GameplayClip(
            id = "clip-02",
            title = "Kraber Quickscope Squad Wipe in Final Ring",
            game = "Apex Legends",
            duration = "0:45",
            viewsCount = 5120,
            clipUrl = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/ForBiggerBlazes.mp4",
            thumbnailUrl = "https://images.unsplash.com/photo-1511512578047-dfb367046420?w=800&q=80",
            uploadedAt = "5 days ago"
        ),
        GameplayClip(
            id = "clip-03",
            title = "Inferno Banana Ace with AWP",
            game = "CS2",
            duration = "0:52",
            viewsCount = 1890,
            clipUrl = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/ForBiggerEscapes.mp4",
            thumbnailUrl = "https://images.unsplash.com/photo-1552824796-015e100e461f?w=800&q=80",
            uploadedAt = "1 week ago"
        )
    )
}
