package com.abhi.wrcpulse.data.repository

import android.util.Xml
import com.abhi.wrcpulse.data.model.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.xmlpull.v1.XmlPullParser
import java.net.HttpURLConnection
import java.net.URL

/** Officially published calendar and latest crew roster displayed on WRC.com. */
class WrcRepository {
    // WRC's announced 2027 calendar. The 2027 schedule is published; event-specific details
    // such as itineraries, surfaces and service parks are not added until WRC confirms them.
    val events = listOf(
        RallyEvent(1, "Rallye Monte-Carlo", "Monaco / France", "21–24 JAN 2027", "UPCOMING", "https://www.wrc.com/en/events/wrc-rallye-monte-carlo-2027"),
        RallyEvent(2, "Rally Sweden", "Sweden", "18–21 FEB 2027", "UPCOMING", "https://www.wrc.com/en/calendar"),
        RallyEvent(3, "Safari Rally Kenya", "Kenya", "18–21 MAR 2027", "UPCOMING", "https://www.wrc.com/en/calendar"),
        RallyEvent(4, "Croatia Rally", "Croatia", "08–11 APR 2027", "UPCOMING", "https://www.wrc.com/en/calendar"),
        RallyEvent(5, "Rally Islas Canarias", "Spain", "06–09 MAY 2027", "UPCOMING", "https://www.wrc.com/en/calendar"),
        RallyEvent(6, "FORUM8 Rally Japan", "Japan", "03–06 JUN 2027", "UPCOMING", "https://www.wrc.com/en/calendar"),
        RallyEvent(7, "EKO Acropolis Rally Greece", "Greece", "24–27 JUN 2027", "UPCOMING", "https://www.wrc.com/en/calendar"),
        RallyEvent(8, "Rally d’Italia", "Italy · Rome / Lazio", "08–11 JUL 2027", "UPCOMING", "https://www.wrc.com/en/calendar"),
        RallyEvent(9, "Delfi Rally Estonia", "Estonia", "22–25 JUL 2027", "UPCOMING", "https://www.wrc.com/en/calendar"),
        RallyEvent(10, "Secto Rally Finland", "Finland", "29 JUL–01 AUG 2027", "UPCOMING", "https://www.wrc.com/en/calendar"),
        RallyEvent(11, "Hankook Rally US", "United States", "26–29 AUG 2027", "UPCOMING", "https://www.wrc.com/en/calendar"),
        RallyEvent(12, "Rally Scotland", "United Kingdom · Scotland", "30 SEP–03 OCT 2027", "UPCOMING", "https://www.wrc.com/en/calendar"),
        RallyEvent(13, "Rally del Paraguay", "Paraguay", "21–24 OCT 2027", "UPCOMING", "https://www.wrc.com/en/calendar"),
        RallyEvent(14, "Rally Chile Biobío", "Chile", "04–07 NOV 2027", "UPCOMING", "https://www.wrc.com/en/calendar"),
        RallyEvent(15, "Rally Saudi Arabia", "Saudi Arabia", "24–27 NOV 2027", "UPCOMING", "https://www.wrc.com/en/calendar")
    )

    // Latest roster currently listed on WRC's Teams & Drivers page. These are 2026 roster
    // pairings, not a claim that the same crews are confirmed for the 2027 season.
    val crews = listOf(
        Crew("Adrien Fourmaux", "Alexandre Coria", "France", "France", "Hyundai Shell Mobis World Rally Team", "Hyundai i20 N Rally1"),
        Crew("Esapekka Lappi", "Enni Mälkönen", "Finland", "Finland", "Hyundai Shell Mobis World Rally Team", "Hyundai i20 N Rally1"),
        Crew("Thierry Neuville", "Martijn Wydaeghe", "Belgium", "Belgium", "Hyundai Shell Mobis World Rally Team", "Hyundai i20 N Rally1"),
        Crew("Hayden Paddon", "John Kennard", "New Zealand", "New Zealand", "Hyundai Shell Mobis World Rally Team", "Hyundai i20 N Rally1"),
        Crew("Dani Sordo", "Patricia Sáiz", "Spain", "Spain", "Hyundai Shell Mobis World Rally Team", "Hyundai i20 N Rally1"),
        Crew("Jon Armstrong", "Shane Byrne", "Ireland", "Ireland", "M-Sport Ford World Rally Team", "Ford Puma Rally1"),
        Crew("Josh McErlean", "Eoin Treacy", "Ireland", "Ireland", "M-Sport Ford World Rally Team", "Ford Puma Rally1"),
        Crew("Grégoire Munster", "Louis Louka", "Luxembourg", "Belgium", "M-Sport Ford World Rally Team", "Ford Puma Rally1"),
        Crew("Mārtiņš Sesks", "Renars Francis", "Latvia", "Latvia", "M-Sport Ford World Rally Team", "Ford Puma Rally1"),
        Crew("Lorenzo Bertelli", "Simone Scattolin", "Italy", "Italy", "Toyota Gazoo Racing World Rally Team", "Toyota GR Yaris Rally1"),
        Crew("Elfyn Evans", "Scott Martin", "United Kingdom", "United Kingdom", "Toyota Gazoo Racing World Rally Team", "Toyota GR Yaris Rally1"),
        Crew("Takamoto Katsuta", "Aaron Johnston", "Japan", "Ireland", "Toyota Gazoo Racing World Rally Team", "Toyota GR Yaris Rally1"),
        Crew("Sébastien Ogier", "Vincent Landais", "France", "France", "Toyota Gazoo Racing World Rally Team", "Toyota GR Yaris Rally1"),
        Crew("Sami Pajari", "Marko Salminen", "Finland", "Finland", "Toyota Gazoo Racing World Rally Team", "Toyota GR Yaris Rally1"),
        Crew("Oliver Solberg", "Elliott Edmondson", "Sweden", "United Kingdom", "Toyota Gazoo Racing World Rally Team", "Toyota GR Yaris Rally1")
    )

    val calendarSource = "https://www.wrc.com/en/calendar"
    val crewsSource = "https://www.wrc.com/en/teams-and-drivers"
    val drivers = crews.mapIndexed { index, crew ->
        Driver(crew.driver, crew.coDriver, crew.driverNationality, crew.team, crew.car, (index + 1).toString())
    }

    val constructors = listOf(
        Constructor("Toyota Gazoo Racing", "GR Yaris Rally1", "RALLY1", "Toyota Gazoo Racing World Rally Team"),
        Constructor("Hyundai Shell Mobis", "i20 N Rally1", "RALLY1", "Hyundai Shell Mobis World Rally Team"),
        Constructor("M-Sport Ford", "Puma Rally1", "RALLY1", "M-Sport Ford World Rally Team")
    )

    // Championship points are deliberately not shown as live data until verified standings are integrated.
    val standings = emptyList<ChampionshipEntry>()

    /** Fetch current WRC headlines directly from the public Google News RSS endpoint. */
    suspend fun fetchLatestNews(): List<RallyNews> = withContext(Dispatchers.IO) {
        val feedUrl = "https://news.google.com/rss/search?q=WRC+rally+championship&hl=en-IN&gl=IN&ceid=IN:en"
        val connection = (URL(feedUrl).openConnection() as HttpURLConnection).apply {
            requestMethod = "GET"
            connectTimeout = 10000
            readTimeout = 15000
            setRequestProperty("User-Agent", "WrcPulse/0.3 (Android)")
        }
        try {
            connection.inputStream.use { input ->
                val parser = Xml.newPullParser()
                parser.setInput(input, "UTF-8")
                val result = mutableListOf<RallyNews>()
                var event = parser.eventType
                var inItem = false
                var title = ""
                var link = ""
                var source = "Google News"
                var pubDate = ""
                while (event != XmlPullParser.END_DOCUMENT && result.size < 40) {
                    when (event) {
                        XmlPullParser.START_TAG -> when (parser.name.lowercase()) {
                            "item" -> { inItem = true; title = ""; link = ""; source = "Google News"; pubDate = "" }
                            "title" -> if (inItem) title = parser.nextText().trim()
                            "link" -> if (inItem) link = parser.nextText().trim()
                            "pubdate" -> if (inItem) pubDate = parser.nextText().trim()
                            "source" -> if (inItem) source = parser.nextText().trim()
                        }
                        XmlPullParser.END_TAG -> if (parser.name.equals("item", true) && inItem) {
                            if (title.isNotBlank() && link.startsWith("https://")) {
                                result += RallyNews("LATEST", title, source, link, pubDate.ifBlank { "Recently published" })
                            }
                            inItem = false
                        }
                    }
                    event = parser.next()
                }
                result
            }
        } finally { connection.disconnect() }
    }
}
