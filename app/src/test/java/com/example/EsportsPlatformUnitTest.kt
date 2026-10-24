package com.example

import com.example.data.EsportsRepository
import com.example.ui.viewmodel.AppTab
import com.example.ui.viewmodel.EsportsViewModel
import com.example.ui.viewmodel.TournamentSubTab
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class EsportsPlatformUnitTest {

    private lateinit var repository: EsportsRepository
    private lateinit var viewModel: EsportsViewModel

    @Before
    fun setUp() {
        repository = EsportsRepository()
        viewModel = EsportsViewModel(repository)
    }

    @Test
    fun testMonochromeThemeToggle() {
        // Default is dark mode
        assertTrue(viewModel.isDarkMode.value)

        // Toggle to light mode
        viewModel.toggleMonochromeTheme()
        assertFalse(viewModel.isDarkMode.value)

        // Toggle back to dark mode
        viewModel.toggleMonochromeTheme()
        assertTrue(viewModel.isDarkMode.value)
    }

    @Test
    fun testNavigationTabs() {
        assertEquals(AppTab.HOME, viewModel.currentTab.value)

        viewModel.selectTab(AppTab.LIVE)
        assertEquals(AppTab.LIVE, viewModel.currentTab.value)

        viewModel.selectTab(AppTab.TOURNAMENTS)
        assertEquals(AppTab.TOURNAMENTS, viewModel.currentTab.value)

        viewModel.selectTab(AppTab.CHAT)
        assertEquals(AppTab.CHAT, viewModel.currentTab.value)

        viewModel.selectTab(AppTab.PROFILE)
        assertEquals(AppTab.PROFILE, viewModel.currentTab.value)
    }

    @Test
    fun testJoinTournamentUpdatesSlots() {
        val initialTourn = repository.tournaments.value.first { it.id == "tourn-01" }
        val initialSlots = initialTourn.slotsJoined
        assertFalse(initialTourn.isJoined)

        // Join
        viewModel.joinTournament("tourn-01")
        val joinedTourn = repository.tournaments.value.first { it.id == "tourn-01" }
        assertTrue(joinedTourn.isJoined)
        assertEquals(initialSlots + 1, joinedTourn.slotsJoined)

        // Withdraw
        viewModel.joinTournament("tourn-01")
        val withdrawnTourn = repository.tournaments.value.first { it.id == "tourn-01" }
        assertFalse(withdrawnTourn.isJoined)
        assertEquals(initialSlots, withdrawnTourn.slotsJoined)
    }

    @Test
    fun testCreateTournamentAddsToFeedAndLiveStreams() {
        val streamUrl = "https://twitch.tv/my_esports_broadcast"
        viewModel.createTournament(
            title = "Test Championship 2026",
            game = "Valorant",
            mode = "5v5 Competitive",
            schedule = "Tomorrow 20:00",
            prizePool = "$1,000",
            entryFee = "Free Entry",
            maxSlots = 32,
            bracketType = "Single Elimination",
            rules = "Standard rules",
            liveStreamUrl = streamUrl
        )

        // Verify tournament exists
        val created = repository.tournaments.value.find { it.title == "Test Championship 2026" }
        assertNotNull(created)
        assertEquals("Valorant", created?.game)
        assertEquals(32, created?.maxSlots)

        // Verify stream item is aggregated in streams list
        val streamItem = repository.streams.value.find { it.tournamentTitle == "Test Championship 2026" }
        assertNotNull(streamItem)
        assertEquals(streamUrl, streamItem?.streamUrl)
    }

    @Test
    fun testDirectMessagingStrictlyTextOnly() {
        val friendId = "friend-01"
        val messageText = "Tactical execute on site A ready."

        viewModel.sendDirectMessage(friendId, messageText)

        val messages = repository.directMessages.value[friendId]
        assertNotNull(messages)
        val lastMessage = messages?.last()
        assertEquals(messageText, lastMessage?.text)
        assertTrue(lastMessage?.isMine == true)
    }

    @Test
    fun testStrictPrivacyRuleGmailContactNoPhone() {
        val profile = repository.profile.value

        // Strictly Gmail ID
        assertTrue(profile.gmail.endsWith("@gmail.com"))
        // Username starts with @
        assertTrue(profile.username.startsWith("@"))
    }
}
