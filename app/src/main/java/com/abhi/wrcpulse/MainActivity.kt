package com.abhi.wrcpulse

import android.os.Bundle
import android.content.Intent
import android.net.Uri
import androidx.compose.ui.platform.LocalContext
import com.abhi.wrcpulse.data.model.RallyNews
import com.abhi.wrcpulse.data.repository.WrcRepository
import kotlinx.coroutines.launch
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val PulseBlack = Color(0xFF050607)
private val PulsePanel = Color(0xFF151719)
private val PulseMuted = Color(0xFF92979B)
private val PulseCyan = Color(0xFF00D5C4)
private val PulseWhite = Color(0xFFF7F8F8)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = android.graphics.Color.BLACK
        window.navigationBarColor = android.graphics.Color.BLACK
        setContent { WrcPulseRoot() }
    }
}

private enum class PulseTab(val title: String) {
    Home("Home"), Rallies("Rallies"), Standings("Standings"), People("People"), News("News")
}

@Composable
private fun WrcPulseRoot() {
    var tab by remember { mutableStateOf(PulseTab.Home) }
    val repository = remember { WrcRepository() }
    MaterialTheme(colorScheme = darkColorScheme(
        primary = PulseCyan, background = PulseBlack, surface = PulsePanel,
        onBackground = PulseWhite, onSurface = PulseWhite
    )) {
        Scaffold(
            containerColor = PulseBlack,
            bottomBar = {
                NavigationBar(containerColor = Color(0xFF08090A)) {
                    PulseTab.values().forEach { item ->
                        NavigationBarItem(
                            selected = tab == item,
                            onClick = { tab = item },
                            icon = { Text(
                                when (item) {
                                    PulseTab.Home -> "⌂"
                                    PulseTab.Rallies -> "▦"
                                    PulseTab.Standings -> "🏆"
                                    PulseTab.People -> "◎"
                                    PulseTab.News -> "◉"
                                }, fontSize = 20.sp
                            ) },
                            label = { Text(item.title, fontSize = 10.sp) },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = PulseCyan,
                                selectedTextColor = PulseCyan,
                                unselectedIconColor = Color.DarkGray,
                                unselectedTextColor = Color.DarkGray,
                                indicatorColor = Color(0xFF172321)
                            )
                        )
                    }
                }
            }
        ) { insets ->
            Box(Modifier.fillMaxSize().padding(insets)) {
                when (tab) {
                    PulseTab.Home -> HomePage(repository, onNavigate = { tab = it })
                    PulseTab.Rallies -> RalliesPage(repository)
                    PulseTab.Standings -> StandingsPage()
                    PulseTab.People -> PeoplePage(repository)
                    PulseTab.News -> NewsPage(repository)
                }
            }
        }
    }
}

@Composable
private fun PageHeading(title: String, subtitle: String) {
    Column(Modifier.padding(horizontal = 22.dp, vertical = 18.dp)) {
        Text(title.uppercase(), color = PulseWhite, fontSize = 27.sp,
            fontWeight = FontWeight.Black, letterSpacing = 1.sp)
        Text(subtitle, color = PulseMuted, fontSize = 11.sp, letterSpacing = 1.sp)
    }
}

@Composable
private fun HomePage(repository: WrcRepository, onNavigate: (PulseTab) -> Unit) {
    LazyColumn(contentPadding = PaddingValues(bottom = 20.dp)) {
        item { PageHeading("WRC Pulse", "THE WORLD RALLY CHAMPIONSHIP COMPANION") }
        item {
            Box(Modifier.fillMaxWidth().padding(horizontal = 18.dp).height(275.dp)
                .clip(RoundedCornerShape(22.dp))
                .background(Brush.linearGradient(listOf(Color(0xFF07534F), Color(0xFF16292D), PulseBlack)))
                .padding(22.dp), contentAlignment = Alignment.BottomStart) {
                Column {
                    Text("RALLY SEASON", color = PulseCyan, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    Text("Rally action.\nOne place.", color = PulseWhite, fontSize = 35.sp,
                        lineHeight = 39.sp, fontWeight = FontWeight.Black)
                    Text("2027 calendar, official crew roster and rally headlines.",
                        color = Color.LightGray, fontSize = 14.sp)
                }
            }
        }
        item { SectionLabel("Your rally hub") }
        item { Box(Modifier.clickable { onNavigate(PulseTab.Standings) }) { InfoPanel("Championship", "Driver and team standings in one place.") } }
        item { Box(Modifier.clickable { onNavigate(PulseTab.Rallies) }) { InfoPanel("2027 Rally calendar", "15 rounds · Official WRC dates and event links.") } }
        item { Box(Modifier.clickable { onNavigate(PulseTab.News) }) { InfoPanel("Latest stories", "A vertically scrolling editorial feed.") } }
        item { Box(Modifier.clickable { onNavigate(PulseTab.People) }) { InfoPanel("WRC crews", "Latest roster published on the official WRC site.") } }
        item { Text("Calendar: WRC.com · 2027 season", Modifier.padding(horizontal = 22.dp, vertical = 14.dp), color = PulseMuted, fontSize = 10.sp) }
    }
}

@Composable
private fun RalliesPage(repository: WrcRepository) {
    val context = LocalContext.current
    var filter by remember { mutableStateOf("2027 Calendar") }
    val rallies = repository.events
    Column {
        PageHeading("Rallies", "OFFICIAL 2027 WRC CALENDAR")
        SegmentedChoice(filter, listOf("2027 Calendar", "WRC.com")) { filter = it }
        if (filter == "WRC.com") {
            Column(Modifier.fillMaxWidth().padding(22.dp)) {
                Text("Official WRC calendar", color = PulseWhite, fontSize = 21.sp, fontWeight = FontWeight.Bold)
                Text("Open WRC.com for event updates, itinerary releases, service park details and entry lists.", color = PulseMuted, fontSize = 13.sp)
                Spacer(Modifier.height(14.dp))
                Button(onClick = { openArticle(context, repository.calendarSource) }, colors = ButtonDefaults.buttonColors(containerColor = PulseCyan, contentColor = PulseBlack)) {
                    Text("OPEN OFFICIAL CALENDAR", fontWeight = FontWeight.Bold)
                }
            }
        } else {
            LazyColumn(contentPadding = PaddingValues(bottom = 18.dp)) {
                item {
                    Box(Modifier.fillMaxWidth().padding(horizontal = 18.dp).height(205.dp)
                        .clip(RoundedCornerShape(18.dp))
                        .background(Brush.verticalGradient(listOf(Color(0xFF07534F), Color(0xFF172528), PulseBlack)))
                        .padding(20.dp), contentAlignment = Alignment.BottomStart) {
                        Column {
                            Text("ROUND 01 · SEASON OPENER", color = PulseCyan, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.3.sp)
                            Text("Rallye Monte-Carlo", color = PulseWhite, fontSize = 27.sp, fontWeight = FontWeight.Black)
                            Text("21–24 January 2027 · Monaco / France", color = Color.LightGray, fontSize = 12.sp)
                            Text("15 ROUNDS · 5 CONTINENTS", color = PulseWhite, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
                itemsIndexed(rallies) { _, rally ->
                    Column(Modifier.fillMaxWidth().clickable { openArticle(context, rally.officialUrl) }
                        .padding(horizontal = 22.dp, vertical = 15.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("%02d".format(rally.round), color = PulseCyan, fontSize = 23.sp, fontWeight = FontWeight.Black, modifier = Modifier.width(48.dp))
                            Column(Modifier.weight(1f)) {
                                Text(rally.name, color = PulseWhite, fontSize = 17.sp, fontWeight = FontWeight.ExtraBold)
                                Text(rally.country, color = PulseMuted, fontSize = 11.sp)
                            }
                            Text("↗", color = PulseCyan, fontSize = 20.sp)
                        }
                        Text(rally.dates, Modifier.padding(start = 48.dp, top = 5.dp), color = PulseMuted, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                    }
                    ThinDivider()
                }
                item { Text("Dates and round order follow the WRC 2027 calendar announcement. Event-specific itineraries and entries may be published later.", Modifier.padding(horizontal = 22.dp, vertical = 14.dp), color = PulseMuted, fontSize = 10.sp, lineHeight = 15.sp) }
            }
        }
    }
}

private data class DriverRow(val name: String, val team: String, val accent: Color)
private val driverRows = listOf(
    DriverRow("Sébastien Ogier", "Toyota Gazoo Racing", Color(0xFFE53935)),
    DriverRow("Elfyn Evans", "Toyota Gazoo Racing", Color(0xFFE53935)),
    DriverRow("Thierry Neuville", "Hyundai Motorsport", Color(0xFF00A8A0)),
    DriverRow("Kalle Rovanperä", "Toyota Gazoo Racing", Color(0xFFE53935)),
    DriverRow("Ott Tänak", "Hyundai Motorsport", Color(0xFF00A8A0)),
    DriverRow("Adrien Fourmaux", "Hyundai Motorsport", Color(0xFF00A8A0))
)
private data class TeamRow(val name: String, val car: String, val accent: Color)
private val teamRows = listOf(
    TeamRow("Toyota Gazoo Racing", "GR Yaris Rally1", Color(0xFFE53935)),
    TeamRow("Hyundai Motorsport", "i20 N Rally1", Color(0xFF00A8A0)),
    TeamRow("M-Sport Ford", "Puma Rally1", Color(0xFF2878D0))
)

@Composable
private fun StandingsPage() {
    var mode by remember { mutableStateOf("Drivers") }
    Column {
        Spacer(Modifier.height(8.dp))
        SegmentedChoice(mode, listOf("Drivers", "Teams")) { mode = it }
        LazyColumn(contentPadding = PaddingValues(bottom = 18.dp)) {
            item {
                Box(Modifier.fillMaxWidth().height(255.dp)
                    .background(Brush.verticalGradient(listOf(Color(0xFF064A45), Color(0xFF102625), PulseBlack)))
                    .padding(horizontal = 22.dp, vertical = 22.dp), contentAlignment = Alignment.BottomStart) {
                    Column {
                        Text(if (mode == "Drivers") "DRIVER CHAMPIONSHIP" else "CONSTRUCTOR CHAMPIONSHIP",
                            color = PulseCyan, fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.5.sp)
                        Spacer(Modifier.height(10.dp))
                        Text("01", color = PulseWhite.copy(alpha = 0.18f), fontSize = 76.sp, fontWeight = FontWeight.Black)
                        Text(if (mode == "Drivers") "DRIVERS" else "TEAMS",
                            color = PulseWhite, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                        Text("CHAMPIONSHIP STANDINGS", color = PulseMuted, fontSize = 10.sp)
                    }
                }
            }
            if (mode == "Drivers") {
                itemsIndexed(driverRows) { index, row ->
                    StandingLine(index + 1, row.name, row.team, row.accent)
                }
            } else {
                itemsIndexed(teamRows) { index, row ->
                    StandingLine(index + 1, row.name, row.car, row.accent)
                }
            }
            item { SampleNotice() }
        }
    }
}

@Composable
private fun StandingLine(position: Int, name: String, team: String, accent: Color) {
    Column {
        Row(Modifier.fillMaxWidth().heightIn(min = 94.dp).padding(horizontal = 22.dp, vertical = 18.dp),
            verticalAlignment = Alignment.CenterVertically) {
            Text("%02d".format(position), color = PulseWhite, fontSize = 23.sp,
                modifier = Modifier.width(58.dp), fontWeight = FontWeight.Medium)
            Column(Modifier.weight(1f)) {
                Text(name, color = PulseWhite, fontSize = 18.sp, fontWeight = FontWeight.ExtraBold,
                    maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text(team, color = accent, fontSize = 13.sp, fontWeight = FontWeight.SemiBold,
                    maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
            Column(horizontalAlignment = Alignment.End) {
                Text("—", color = PulseWhite, fontSize = 22.sp, fontWeight = FontWeight.Black)
                Text("PTS", color = PulseWhite, fontSize = 10.sp, fontWeight = FontWeight.Bold)
            }
            Text("›", color = PulseMuted, fontSize = 30.sp, modifier = Modifier.padding(start = 12.dp))
        }
        ThinDivider()
    }
}

@Composable
private fun PeoplePage(repository: WrcRepository) {
    val context = LocalContext.current
    var mode by remember { mutableStateOf("Drivers") }
    Column {
        PageHeading("People", "LATEST WRC.COM CREW ROSTER")
        SegmentedChoice(mode, listOf("Drivers", "Co-drivers")) { mode = it }
        Text("Latest roster currently listed by WRC · 2026 season. 2027 crew confirmations are not yet published.",
            Modifier.padding(horizontal = 22.dp, vertical = 5.dp), color = PulseMuted, fontSize = 10.sp, lineHeight = 14.sp)
        LazyColumn(contentPadding = PaddingValues(bottom = 18.dp)) {
            itemsIndexed(repository.crews) { index, crew ->
                val name = if (mode == "Drivers") crew.driver else crew.coDriver
                val nationality = if (mode == "Drivers") crew.driverNationality else crew.coDriverNationality
                Column(Modifier.fillMaxWidth().clickable { openArticle(context, repository.crewsSource) }
                    .padding(horizontal = 22.dp, vertical = 15.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(Modifier.size(44.dp).clip(CircleShape).background(PulsePanel), contentAlignment = Alignment.Center) {
                            Text("%02d".format(index + 1), color = PulseCyan, fontWeight = FontWeight.Bold)
                        }
                        Column(Modifier.weight(1f).padding(start = 14.dp)) {
                            Text(name, color = PulseWhite, fontSize = 17.sp, fontWeight = FontWeight.Bold)
                            Text(nationality.uppercase() + " · " + if (mode == "Drivers") "DRIVER" else "CO-DRIVER",
                                color = PulseCyan, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                        }
                        Text("↗", color = PulseMuted, fontSize = 20.sp)
                    }
                    Text(if (mode == "Drivers") "Co-driver: ${crew.coDriver}" else "Driver: ${crew.driver}",
                        Modifier.padding(start = 58.dp, top = 6.dp), color = PulseWhite, fontSize = 11.sp)
                    Text(crew.team + " · " + crew.car,
                        Modifier.padding(start = 58.dp, top = 3.dp), color = PulseMuted, fontSize = 10.sp)
                }
                ThinDivider()
            }
            item {
                Text("Crew pairings and team labels are transcribed from WRC's official Teams & Drivers listing. Tap a crew to open the source page.",
                    Modifier.padding(horizontal = 22.dp, vertical = 14.dp), color = PulseMuted, fontSize = 10.sp, lineHeight = 15.sp)
            }
        }
    }
}

private data class Story(val category: String, val title: String, val summary: String, val source: String)
private val stories = listOf(
    Story("CHAMPIONSHIP", "The crews to watch this season",
        "Meet the driver and co-driver pairings shaping the championship battle, and the teams chasing every second.",
        "WRC PULSE · EDITORIAL PREVIEW"),
    Story("TECHNOLOGY", "Rally engineering at the limit",
        "Explore the engineering ideas behind modern rally cars, from chassis setup to traction and durability.",
        "WRC PULSE · FEATURE"),
    Story("RALLY CULTURE", "The stages that make rallying unique",
        "From narrow forest roads to high-speed open sections, discover what makes each rally a different challenge.",
        "WRC PULSE · FEATURE")
)

@Composable
private fun NewsPage(repo: WrcRepository) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var stories by remember { mutableStateOf<List<RallyNews>>(emptyList()) }
    var loading by remember { mutableStateOf(true) }
    var error by remember { mutableStateOf<String?>(null) }

    suspend fun refresh() {
        loading = true
        error = null
        try {
            stories = repo.fetchLatestNews()
            if (stories.isEmpty()) error = "The feed returned no WRC headlines. Pull to refresh or try again."
        } catch (e: Exception) {
            error = e.localizedMessage ?: "Could not load headlines. Check your internet connection."
        } finally {
            loading = false
        }
    }

    LaunchedEffect(Unit) { refresh() }

    Column(Modifier.fillMaxSize()) {
        Row(
            Modifier.fillMaxWidth().padding(horizontal = 22.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(Modifier.weight(1f)) {
                Text("NEWSROOM", color = PulseCyan, fontSize = 10.sp, fontWeight = FontWeight.ExtraBold, letterSpacing = 2.sp)
                Text("Rally news", color = PulseWhite, fontSize = 28.sp, fontWeight = FontWeight.Black)
                Text("Latest WRC coverage · Google News RSS", color = PulseMuted, fontSize = 11.sp)
            }
            IconButton(onClick = { scope.launch { refresh() } }) {
                Text("↻", color = PulseCyan, fontSize = 27.sp, fontWeight = FontWeight.Bold)
            }
        }
        when {
            loading && stories.isEmpty() -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = PulseCyan)
            }
            error != null && stories.isEmpty() -> Column(
                Modifier.fillMaxSize().padding(28.dp),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text("NEWS UNAVAILABLE", color = PulseWhite, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(8.dp))
                Text(error ?: "", color = PulseMuted, fontSize = 12.sp)
                Spacer(Modifier.height(16.dp))
                Button(onClick = { scope.launch { refresh() } }, colors = ButtonDefaults.buttonColors(containerColor = PulseCyan, contentColor = PulseBlack)) {
                    Text("RETRY", fontWeight = FontWeight.Bold)
                }
            }
            else -> LazyColumn(contentPadding = PaddingValues(bottom = 20.dp)) {
                if (error != null) item {
                    Text("Refresh failed. Showing the headlines already loaded.", Modifier.padding(horizontal = 22.dp, vertical = 8.dp), color = Color(0xFFFFB49F), fontSize = 11.sp)
                }
                itemsIndexed(stories) { index, story ->
                    Column(Modifier.fillMaxWidth()) {
                        Box(
                            Modifier.fillMaxWidth().height(if (index == 0) 255.dp else 190.dp)
                                .background(Brush.verticalGradient(listOf(
                                    if (index % 2 == 0) Color(0xFF07534F) else Color(0xFF26343A),
                                    Color(0xFF142024), PulseBlack
                                )))
                                .clickable { openArticle(context, story.url) }
                                .padding(22.dp),
                            contentAlignment = Alignment.BottomStart
                        ) {
                            Column {
                                Text("WRC  /  LATEST", color = PulseCyan, fontSize = 10.sp, fontWeight = FontWeight.ExtraBold, letterSpacing = 1.5.sp)
                                Text("RALLY", color = PulseWhite.copy(alpha = 0.16f), fontSize = 66.sp, fontWeight = FontWeight.Black)
                                Text(story.source.uppercase(), color = PulseWhite, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                        Column(Modifier.padding(horizontal = 22.dp, vertical = 15.dp)) {
                            Text(story.source, color = PulseCyan, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                            Spacer(Modifier.height(8.dp))
                            Text(story.headline, color = PulseWhite, fontSize = if (index == 0) 23.sp else 19.sp,
                                fontWeight = FontWeight.ExtraBold, lineHeight = if (index == 0) 28.sp else 24.sp)
                            Spacer(Modifier.height(10.dp))
                            Text(story.age, color = PulseMuted, fontSize = 11.sp)
                            Spacer(Modifier.height(12.dp))
                            Row(
                                Modifier.fillMaxWidth().clip(RoundedCornerShape(22.dp))
                                    .clickable { openArticle(context, story.url) }.padding(vertical = 5.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("↗", color = PulseBlack, modifier = Modifier.clip(CircleShape).background(PulseWhite).padding(horizontal = 8.dp, vertical = 3.dp), fontSize = 16.sp, fontWeight = FontWeight.Bold)
                                Text("  Read original article", color = PulseWhite, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                            }
                        }
                        ThinDivider()
                    }
                }
                item { Text("Headlines are fetched from a public Google News RSS feed. Article content and publisher imagery remain with their original publishers.", Modifier.padding(horizontal = 22.dp, vertical = 16.dp), color = PulseMuted, fontSize = 10.sp, lineHeight = 15.sp) }
            }
        }
    }
}

private fun openArticle(context: android.content.Context, url: String) {
    runCatching { context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url))) }
}

@Composable
private fun SegmentedChoice(value: String, choices: List<String>, onSelect: (String) -> Unit) {
    Row(Modifier.fillMaxWidth().padding(horizontal = 22.dp, vertical = 12.dp)
        .clip(CircleShape).background(PulsePanel).padding(5.dp)) {
        choices.forEach { choice ->
            val selected = value == choice
            Box(Modifier.weight(1f).clip(CircleShape)
                .background(if (selected) PulseWhite else Color.Transparent)
                .clickable { onSelect(choice) }.padding(vertical = 13.dp),
                contentAlignment = Alignment.Center) {
                Text(choice, color = if (selected) PulseBlack else Color.LightGray,
                    fontSize = 15.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
private fun SectionLabel(label: String) {
    Text(label.uppercase(), color = PulseWhite, fontSize = 12.sp, fontWeight = FontWeight.ExtraBold,
        letterSpacing = 1.sp, modifier = Modifier.padding(start = 22.dp, top = 24.dp, bottom = 10.dp))
}

@Composable
private fun InfoPanel(title: String, body: String) {
    Column(Modifier.fillMaxWidth().padding(horizontal = 18.dp, vertical = 5.dp)
        .clip(RoundedCornerShape(14.dp)).background(PulsePanel).padding(16.dp)) {
        Text(title, color = PulseWhite, fontSize = 16.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(5.dp))
        Text(body, color = PulseMuted, fontSize = 13.sp, lineHeight = 19.sp)
    }
}

@Composable
private fun SampleNotice() {
    Text("DESIGN PREVIEW · Sample content only. Points are intentionally blank; no live timing or official standings are connected.",
        color = PulseMuted, fontSize = 10.sp, lineHeight = 15.sp,
        modifier = Modifier.padding(horizontal = 22.dp, vertical = 18.dp))
}

@Composable
private fun ThinDivider() {
    HorizontalDivider(color = Color(0xFF1B1D1F), thickness = 1.dp)
}