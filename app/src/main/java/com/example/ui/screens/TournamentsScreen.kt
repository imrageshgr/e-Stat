package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.filled.Link
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.model.Tournament
import com.example.ui.components.MonochromeBadge
import com.example.ui.components.SlotProgressBar
import com.example.ui.viewmodel.EsportsViewModel
import com.example.ui.viewmodel.TournamentSubTab

@Composable
fun TournamentsScreen(
    viewModel: EsportsViewModel
) {
    val subTab by viewModel.tournamentSubTab.collectAsState()
    val joinTournaments by viewModel.filteredJoinTournaments.collectAsState()
    val gameFilter by viewModel.tournamentGameFilter.collectAsState()

    Column(modifier = Modifier.fillMaxSize()) {
        // Dual-Action Sub-Tabs: "Join Tournament" and "Create Tournament"
        TabRow(
            selectedTabIndex = if (subTab == TournamentSubTab.JOIN) 0 else 1,
            containerColor = MaterialTheme.colorScheme.surface,
            contentColor = MaterialTheme.colorScheme.primary,
            indicator = { tabPositions ->
                TabRowDefaults.SecondaryIndicator(
                    modifier = Modifier.tabIndicatorOffset(
                        tabPositions[if (subTab == TournamentSubTab.JOIN) 0 else 1]
                    ),
                    color = MaterialTheme.colorScheme.primary
                )
            }
        ) {
            Tab(
                selected = subTab == TournamentSubTab.JOIN,
                onClick = { viewModel.setTournamentSubTab(TournamentSubTab.JOIN) },
                text = {
                    Text(
                        text = "JOIN TOURNAMENT",
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 0.5.sp
                        )
                    )
                },
                modifier = Modifier.testTag("subtab_join")
            )
            Tab(
                selected = subTab == TournamentSubTab.CREATE,
                onClick = { viewModel.setTournamentSubTab(TournamentSubTab.CREATE) },
                text = {
                    Text(
                        text = "CREATE TOURNAMENT",
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 0.5.sp
                        )
                    )
                },
                modifier = Modifier.testTag("subtab_create")
            )
        }

        // Sub-Tab Content
        when (subTab) {
            TournamentSubTab.JOIN -> {
                JoinTournamentBrowser(
                    tournaments = joinTournaments,
                    selectedGame = gameFilter,
                    onSelectGame = { viewModel.tournamentGameFilter.value = it },
                    onJoinClick = { viewModel.joinTournament(it.id) },
                    onCardClick = { viewModel.openTournamentDetails(it) }
                )
            }
            TournamentSubTab.CREATE -> {
                CreateTournamentForm(
                    onCreateTournament = { title, game, mode, schedule, prize, fee, slots, bracket, rules, streamUrl ->
                        viewModel.createTournament(
                            title = title,
                            game = game,
                            mode = mode,
                            schedule = schedule,
                            prizePool = prize,
                            entryFee = fee,
                            maxSlots = slots,
                            bracketType = bracket,
                            rules = rules,
                            liveStreamUrl = streamUrl
                        )
                    }
                )
            }
        }
    }
}

@Composable
fun JoinTournamentBrowser(
    tournaments: List<Tournament>,
    selectedGame: String,
    onSelectGame: (String) -> Unit,
    onJoinClick: (Tournament) -> Unit,
    onCardClick: (Tournament) -> Unit
) {
    val games = listOf("All", "Valorant", "Apex Legends", "CS2", "Rocket League")

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "OPEN TOURNAMENTS",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.sp
                    ),
                    color = MaterialTheme.colorScheme.secondary
                )
                Text(
                    text = "${tournaments.size} Available",
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }

        // Game Filter Chips
        item {
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                items(games) { game ->
                    val isSelected = selectedGame == game
                    FilterChip(
                        selected = isSelected,
                        onClick = { onSelectGame(game) },
                        label = { Text(game) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.primary,
                            selectedLabelColor = MaterialTheme.colorScheme.onPrimary,
                            containerColor = MaterialTheme.colorScheme.surfaceVariant,
                            labelColor = MaterialTheme.colorScheme.onSurfaceVariant
                        ),
                        border = FilterChipDefaults.filterChipBorder(
                            enabled = true,
                            selected = isSelected,
                            borderColor = MaterialTheme.colorScheme.outline
                        )
                    )
                }
            }
        }

        // Tournament Browser Items with Slot Counters
        items(tournaments, key = { it.id }) { item ->
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onCardClick(item) }
                    .testTag("join_card_${item.id}"),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = RoundedCornerShape(10.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    // Header Badges
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        MonochromeBadge(text = "${item.game} • ${item.mode}", filled = true)
                        if (item.isJoined) {
                            MonochromeBadge(text = "YOU ARE REGISTERED", filled = false)
                        } else {
                            Text(
                                text = item.prizePool,
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Text(
                        text = item.title,
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )

                    Spacer(modifier = Modifier.height(6.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.CalendarToday,
                                contentDescription = null,
                                modifier = Modifier.size(13.dp),
                                tint = MaterialTheme.colorScheme.secondary
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = item.schedule,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.secondary
                            )
                        }
                        Text(
                            text = "Bracket: ${item.bracketType}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.secondary
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // Slot availability counter (e.g. 48/100 Joined)
                    SlotProgressBar(
                        joined = item.slotsJoined,
                        maxSlots = item.maxSlots
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    // One-click Register / Join action
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            onClick = { onCardClick(item) },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(6.dp),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                        ) {
                            Text("View Details")
                        }
                        Button(
                            onClick = { onJoinClick(item) },
                            modifier = Modifier
                                .weight(1.3f)
                                .testTag("one_click_register_${item.id}"),
                            shape = RoundedCornerShape(6.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (item.isJoined) MaterialTheme.colorScheme.surfaceVariant else MaterialTheme.colorScheme.primary,
                                contentColor = if (item.isJoined) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onPrimary
                            )
                        ) {
                            Icon(
                                imageVector = if (item.isJoined) Icons.Default.Check else Icons.Default.Shield,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = if (item.isJoined) "Registered" else "Register / Join",
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold)
                            )
                        }
                    }
                }
            }
        }

        item {
            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

/**
 * Tab 3: Create Tournament Form
 * Specifies:
 * - Tournament / Event Name
 * - Game Name & Mode (Solo, Duo, Squad, Custom)
 * - Schedule (Start Date & Time)
 * - Rules, Bracket Type, & Max Slots
 * - Live Stream Link (optional, feeds into Live tab)
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CreateTournamentForm(
    onCreateTournament: (String, String, String, String, String, String, Int, String, String, String?) -> Unit
) {
    var tournamentName by remember { mutableStateOf("") }
    var gameName by remember { mutableStateOf("Valorant") }
    var gameMode by remember { mutableStateOf("5v5 Competitive") }
    var schedule by remember { mutableStateOf("This Saturday • 18:00 UTC") }
    var prizePool by remember { mutableStateOf("$3,000 USD") }
    var entryFee by remember { mutableStateOf("Free Entry") }
    var maxSlots by remember { mutableIntStateOf(32) }
    var bracketType by remember { mutableStateOf("Single Elimination") }
    var rules by remember { mutableStateOf("Competitive rule set. Anti-cheat required. 15-minute forfeit timer.") }
    var liveStreamUrl by remember { mutableStateOf("") }

    val bracketTypes = listOf("Single Elimination", "Double Elimination", "Swiss System", "Round Robin")
    val gameModes = listOf("Solo (1v1)", "Duo (2v2)", "Squad (4v4 / 5v5)", "Custom Roster")
    val slotOptions = listOf(16, 32, 64, 100, 128)

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Text(
                text = "HOST A NEW TOURNAMENT",
                style = MaterialTheme.typography.labelSmall.copy(
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.sp
                ),
                color = MaterialTheme.colorScheme.secondary
            )
            Text(
                text = "Tournament Setup",
                style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Black),
                color = MaterialTheme.colorScheme.onBackground
            )
            Text(
                text = "Create a competitive event lobby. Players can register immediately and join the public event chat.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.secondary
            )
        }

        // Tournament Name
        item {
            OutlinedTextField(
                value = tournamentName,
                onValueChange = { tournamentName = it },
                label = { Text("Tournament / Event Name *") },
                placeholder = { Text("e.g. Winter Clash Champions Cup") },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("create_name_input"),
                singleLine = true
            )
        }

        // Game Name
        item {
            OutlinedTextField(
                value = gameName,
                onValueChange = { gameName = it },
                label = { Text("Game Title *") },
                placeholder = { Text("Valorant, Apex Legends, CS2, Rocket League") },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("create_game_input"),
                singleLine = true
            )
        }

        // Game Mode Chips
        item {
            Text(
                text = "GAME MODE",
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.secondary
            )
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(gameModes) { mode ->
                    val isSelected = gameMode == mode
                    FilterChip(
                        selected = isSelected,
                        onClick = { gameMode = mode },
                        label = { Text(mode) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.primary,
                            selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                        )
                    )
                }
            }
        }

        // Bracket Type Chips
        item {
            Text(
                text = "BRACKET TYPE",
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.secondary
            )
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(bracketTypes) { bracket ->
                    val isSelected = bracketType == bracket
                    FilterChip(
                        selected = isSelected,
                        onClick = { bracketType = bracket },
                        label = { Text(bracket) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.primary,
                            selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                        )
                    )
                }
            }
        }

        // Max Slots Chips
        item {
            Text(
                text = "MAXIMUM SLOTS",
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.secondary
            )
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(slotOptions) { slots ->
                    val isSelected = maxSlots == slots
                    FilterChip(
                        selected = isSelected,
                        onClick = { maxSlots = slots },
                        label = { Text("$slots Slots") },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.primary,
                            selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                        )
                    )
                }
            }
        }

        // Schedule & Prize Pool
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = schedule,
                    onValueChange = { schedule = it },
                    label = { Text("Schedule (Date & Time)") },
                    modifier = Modifier.weight(1f),
                    singleLine = true
                )
                OutlinedTextField(
                    value = prizePool,
                    onValueChange = { prizePool = it },
                    label = { Text("Prize Pool") },
                    modifier = Modifier.weight(1f),
                    singleLine = true
                )
            }
        }

        // Rules
        item {
            OutlinedTextField(
                value = rules,
                onValueChange = { rules = it },
                label = { Text("Rules & Bracket Guidelines") },
                modifier = Modifier.fillMaxWidth(),
                minLines = 3
            )
        }

        // Live Stream Link (Feeds directly to Live Tab)
        item {
            OutlinedTextField(
                value = liveStreamUrl,
                onValueChange = { liveStreamUrl = it },
                label = { Text("Live Stream Link (Optional)") },
                placeholder = { Text("https://twitch.tv/broadcast or YouTube Live") },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Default.Link,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.secondary
                    )
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("create_stream_url_input"),
                singleLine = true
            )
            Text(
                text = "Attaching a link will automatically syndicate this tournament to Tab 2 (Live).",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.secondary,
                modifier = Modifier.padding(start = 4.dp, top = 2.dp)
            )
        }

        // Publish Action Button
        item {
            Spacer(modifier = Modifier.height(10.dp))
            Button(
                onClick = {
                    if (tournamentName.isNotBlank() && gameName.isNotBlank()) {
                        onCreateTournament(
                            tournamentName.trim(),
                            gameName.trim(),
                            gameMode,
                            schedule.trim(),
                            prizePool.trim(),
                            entryFee.trim(),
                            maxSlots,
                            bracketType,
                            rules.trim(),
                            if (liveStreamUrl.isBlank()) null else liveStreamUrl.trim()
                        )
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .testTag("publish_tournament_btn"),
                shape = RoundedCornerShape(8.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                )
            ) {
                Icon(imageVector = Icons.Default.Add, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "PUBLISH TOURNAMENT",
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                )
            }
            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}
