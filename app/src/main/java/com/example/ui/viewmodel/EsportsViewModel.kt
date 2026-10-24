package com.example.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.EsportsRepository
import com.example.model.ChatMessage
import com.example.model.EsportsProfile
import com.example.model.EventComment
import com.example.model.FriendConnection
import com.example.model.GameplayClip
import com.example.model.StreamItem
import com.example.model.Tournament
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update

enum class AppTab(val title: String, val index: Int) {
    HOME("Home", 0),
    LIVE("Live", 1),
    TOURNAMENTS("Tournaments", 2),
    CHAT("Chat", 3),
    PROFILE("Profile", 4)
}

enum class TournamentSubTab {
    JOIN,
    CREATE
}

class EsportsViewModel(
    private val repository: EsportsRepository = EsportsRepository()
) : ViewModel() {

    // Universal Monochrome Theme Toggle (Dark Mode default)
    private val _isDarkMode = MutableStateFlow(true)
    val isDarkMode: StateFlow<Boolean> = _isDarkMode.asStateFlow()

    // Navigation State
    private val _currentTab = MutableStateFlow(AppTab.HOME)
    val currentTab: StateFlow<AppTab> = _currentTab.asStateFlow()

    // Tournament Sub-Tab State (Join vs Create)
    private val _tournamentSubTab = MutableStateFlow(TournamentSubTab.JOIN)
    val tournamentSubTab: StateFlow<TournamentSubTab> = _tournamentSubTab.asStateFlow()

    // Selected Screens / Modal Overlays
    private val _selectedTournament = MutableStateFlow<Tournament?>(null)
    val selectedTournament: StateFlow<Tournament?> = _selectedTournament.asStateFlow()

    private val _activeChatFriend = MutableStateFlow<FriendConnection?>(null)
    val activeChatFriend: StateFlow<FriendConnection?> = _activeChatFriend.asStateFlow()

    private val _activeStreamToWatch = MutableStateFlow<StreamItem?>(null)
    val activeStreamToWatch: StateFlow<StreamItem?> = _activeStreamToWatch.asStateFlow()

    private val _activeClipToWatch = MutableStateFlow<GameplayClip?>(null)
    val activeClipToWatch: StateFlow<GameplayClip?> = _activeClipToWatch.asStateFlow()

    private val _showGoogleAuthModal = MutableStateFlow(false)
    val showGoogleAuthModal: StateFlow<Boolean> = _showGoogleAuthModal.asStateFlow()

    private val _showAddStreamDialog = MutableStateFlow(false)
    val showAddStreamDialog: StateFlow<Boolean> = _showAddStreamDialog.asStateFlow()

    private val _showUploadClipDialog = MutableStateFlow(false)
    val showUploadClipDialog: StateFlow<Boolean> = _showUploadClipDialog.asStateFlow()

    // Filters & Search Queries
    val homeCategoryFilter = MutableStateFlow("All")
    val liveGameFilter = MutableStateFlow("All")
    val tournamentGameFilter = MutableStateFlow("All")
    val chatSearchQuery = MutableStateFlow("")

    // Raw Flows from Repository
    val allTournaments: StateFlow<List<Tournament>> = repository.tournaments
    val allStreams: StateFlow<List<StreamItem>> = repository.streams
    val allFriends: StateFlow<List<FriendConnection>> = repository.friends
    val directMessages: StateFlow<Map<String, List<ChatMessage>>> = repository.directMessages
    val eventComments: StateFlow<Map<String, List<EventComment>>> = repository.eventComments
    val profile: StateFlow<EsportsProfile> = repository.profile
    val gameplayClips: StateFlow<List<GameplayClip>> = repository.gameplayClips

    // Filtered Tournaments for Home Feed
    val filteredHomeFeed: StateFlow<List<Tournament>> = combine(
        allTournaments,
        homeCategoryFilter
    ) { tournaments, filter ->
        if (filter == "All") tournaments
        else tournaments.filter { it.category.equals(filter, ignoreCase = true) || it.game.contains(filter, ignoreCase = true) }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Filtered Streams for Live Screen
    val filteredStreams: StateFlow<List<StreamItem>> = combine(
        allStreams,
        liveGameFilter
    ) { streams, filter ->
        if (filter == "All") streams
        else streams.filter { it.game.contains(filter, ignoreCase = true) }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Filtered Tournaments for Join Browser
    val filteredJoinTournaments: StateFlow<List<Tournament>> = combine(
        allTournaments,
        tournamentGameFilter
    ) { tournaments, filter ->
        val list = tournaments.filter { it.category == "Tournament" }
        if (filter == "All") list
        else list.filter { it.game.contains(filter, ignoreCase = true) }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Filtered Friends for Chat Section
    val filteredFriends: StateFlow<List<FriendConnection>> = combine(
        allFriends,
        chatSearchQuery
    ) { friends, query ->
        if (query.isBlank()) friends
        else friends.filter {
            it.username.contains(query, ignoreCase = true) ||
            it.fullName.contains(query, ignoreCase = true)
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Theme Toggle Action
    fun toggleMonochromeTheme() {
        _isDarkMode.update { !it }
    }

    // Navigation Tab Selection
    fun selectTab(tab: AppTab) {
        _currentTab.value = tab
    }

    fun setTournamentSubTab(subTab: TournamentSubTab) {
        _tournamentSubTab.value = subTab
    }

    // Tournament Actions
    fun openTournamentDetails(tournament: Tournament) {
        _selectedTournament.value = tournament
    }

    fun closeTournamentDetails() {
        _selectedTournament.value = null
    }

    fun joinTournament(tournamentId: String) {
        repository.joinTournament(tournamentId)
        // If current selected tournament is updated, sync it
        val current = _selectedTournament.value
        if (current != null && current.id == tournamentId) {
            val updated = repository.tournaments.value.find { it.id == tournamentId }
            if (updated != null) {
                _selectedTournament.value = updated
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
        liveStreamUrl: String?
    ) {
        val created = repository.createTournament(
            title = title,
            game = game,
            mode = mode,
            schedule = schedule,
            prizePool = prizePool,
            entryFee = entryFee,
            maxSlots = maxSlots,
            bracketType = bracketType,
            rules = rules,
            liveStreamUrl = liveStreamUrl
        )
        // Switch to Join tab to see the created tournament in feed
        _tournamentSubTab.value = TournamentSubTab.JOIN
        _selectedTournament.value = created
    }

    fun postEventComment(tournamentId: String, text: String) {
        repository.postEventComment(tournamentId, text)
    }

    // Chat Actions
    fun openChatWithFriend(friend: FriendConnection) {
        _activeChatFriend.value = friend
    }

    fun closeChat() {
        _activeChatFriend.value = null
    }

    fun sendDirectMessage(friendId: String, text: String) {
        repository.sendDirectMessage(friendId, text)
    }

    // Stream Actions
    fun openStreamToWatch(stream: StreamItem) {
        _activeStreamToWatch.value = stream
    }

    fun closeStream() {
        _activeStreamToWatch.value = null
    }

    fun setAddStreamDialogVisible(visible: Boolean) {
        _showAddStreamDialog.value = visible
    }

    fun addLiveStream(
        tournamentTitle: String,
        game: String,
        streamUrl: String,
        streamerName: String
    ) {
        repository.addLiveStream(
            tournamentTitle = tournamentTitle,
            game = game,
            streamUrl = streamUrl,
            streamerName = streamerName
        )
        _showAddStreamDialog.value = false
    }

    // Clip Actions
    fun openClipToWatch(clip: GameplayClip) {
        _activeClipToWatch.value = clip
    }

    fun closeClip() {
        _activeClipToWatch.value = null
    }

    fun setUploadClipDialogVisible(visible: Boolean) {
        _showUploadClipDialog.value = visible
    }

    fun uploadGameplayClip(
        title: String,
        game: String,
        duration: String,
        clipUrl: String
    ) {
        repository.uploadGameplayClip(
            title = title,
            game = game,
            duration = duration,
            clipUrl = clipUrl
        )
        _showUploadClipDialog.value = false
    }

    // Profile & Google Auth
    fun setGoogleAuthModalVisible(visible: Boolean) {
        _showGoogleAuthModal.value = visible
    }

    fun toggleProfileFollow() {
        repository.toggleProfileFollow()
    }

    fun toggleProfileFriend() {
        repository.toggleProfileFriend()
    }

    fun toggleFriendStatus(friendId: String) {
        repository.toggleFriendConnection(friendId)
        val active = _activeChatFriend.value
        if (active != null && active.id == friendId) {
            _activeChatFriend.value = active.copy(isFriend = !active.isFriend)
        }
    }
}
