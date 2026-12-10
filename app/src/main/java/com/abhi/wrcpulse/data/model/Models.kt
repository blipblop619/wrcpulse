package com.abhi.wrcpulse.data.model

data class RallyEvent(
    val round: Int,
    val name: String,
    val country: String,
    val dates: String,
    val status: String,
    val officialUrl: String
)

data class Crew(
    val driver: String,
    val coDriver: String,
    val driverNationality: String,
    val coDriverNationality: String,
    val team: String,
    val car: String,
    val season: String = "2026 roster"
)

data class Driver(
    val name: String,
    val coDriver: String,
    val country: String,
    val team: String,
    val car: String,
    val number: String
)

data class Constructor(val name: String, val car: String, val category: String, val description: String)
data class ChampionshipEntry(val position: Int, val driver: String, val team: String, val points: Int)
data class RallyNews(val category: String, val headline: String, val source: String, val url: String, val age: String)
