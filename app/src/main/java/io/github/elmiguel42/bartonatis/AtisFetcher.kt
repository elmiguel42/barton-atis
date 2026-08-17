package io.github.elmiguel42.bartonatis

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.jsoup.Jsoup
import java.time.LocalDateTime
import java.time.ZoneId
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter

suspend fun fetchAtis(): AtisData = withContext(Dispatchers.IO) {

    val document = Jsoup
        .connect("https://egcbatis.co.uk/main/index.php")
        .get()

    val text = document.body().text()

    val statusMatch = Regex(
        """AIRFIELD STATUS:\s*(Airfield \w+)"""
    ).find(text) ?: error("Could not find airfield status")

    val airfieldStatus = statusMatch.groupValues[1]

    if (airfieldStatus.equals("Airfield Closed", ignoreCase = true)) {
        return@withContext AtisData(
            airfieldStatus = airfieldStatus,
            information = "",
            zuluTime = "",
            localTime = "",
            date = "",
            runway = "",
            circuit = "",
            qnh = "",
            qfe = "",
            touchAndGos = "",
            briefing = emptyList()
        )
    }

    val updatedMatch = Regex(
        """Data updated (\d{2}):(\d{2}):(\d{2}) (\d{2}/\d{2}/\d{2})"""
    ).find(text) ?: error("Could not find ATIS update time")

    val infoMatch = Regex(
        """INFO\s+([A-Z])\s*/\s*(\d{4})\s*z"""
    ).find(text) ?: error("Could not find ATIS information")

    val runwayMatch = Regex(
        """RWY / CCT\s+(\S+)\s*/\s*(\S+)"""
    ).find(text) ?: error("Could not find runway")

    val touchAndGosMatch = Regex(
        """TOUCH AND GO's:\s*(.*?)\s+RWY / CCT"""
    ).find(text) ?: error("Could not find Touch and Go status")

    val qnhMatch = Regex(
        """M/CR QNH\s+(\d{4})"""
    ).find(text) ?: error("Could not find QNH")

    val qfeMatch = Regex(
        """BARTON QFE\s+(\d{4})"""
    ).find(text) ?: error("Could not find QFE")

    val briefingHeading = document
        .select("span.style_headings")
        .firstOrNull { it.text().trim() == "BRIEFING:" }

    val briefingElement = generateSequence(
        briefingHeading?.nextElementSibling()
    ) { it.nextElementSibling() }
        .firstOrNull {
            it.tagName() == "span" && it.hasClass("style_datatext")
        }

    val briefing = briefingElement
        ?.html()
        ?.split(Regex("(?i)<br\\s*/?>"))
        ?.map { Jsoup.parse(it).text().trim() }
        ?.map { it.trim('*', ' ') }
        ?.filter { it.isNotBlank() }
        ?: emptyList()

    val information = infoMatch.groupValues[1]
    val zuluTime = infoMatch.groupValues[2]

    val date = updatedMatch.groupValues[4]

    val runway = runwayMatch.groupValues[1]
    val circuit = runwayMatch.groupValues[2]
    val touchAndGos = touchAndGosMatch.groupValues[1].trim()

    val qnh = qnhMatch.groupValues[1]
    val qfe = qfeMatch.groupValues[1]

    val utcFormatter = DateTimeFormatter.ofPattern("dd/MM/yy HHmm")
    val localFormatter = DateTimeFormatter.ofPattern("HH:mm")

    val utcDateTime = LocalDateTime.parse(
        "$date $zuluTime",
        utcFormatter
    )

    val localTime = utcDateTime
        .atZone(ZoneOffset.UTC)
        .withZoneSameInstant(ZoneId.systemDefault())
        .format(localFormatter)

    AtisData(
        airfieldStatus = airfieldStatus,
        information = information,
        zuluTime = zuluTime,
        localTime = localTime,
        date = date,
        runway = runway,
        circuit = circuit,
        touchAndGos = touchAndGos,
        qnh = qnh,
        qfe = qfe,
        briefing = briefing
    )
}