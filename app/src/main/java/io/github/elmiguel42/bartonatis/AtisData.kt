package io.github.elmiguel42.bartonatis

data class AtisData(
    val airfieldStatus: String,
    val information: String,
    val zuluTime: String,
    val localTime: String,
    val date: String,
    val runway: String,
    val circuit: String,
    val touchAndGos: String,
    val qnh: String,
    val qfe: String,
    val briefing: List<String>
)

val atis = AtisData(
    airfieldStatus = "Airfield Open",
    information = "G",
    zuluTime = "1630",
    localTime = "17:30",
    date = "16/08/26",
    runway = "26R",
    circuit = "RH",
    touchAndGos = "Permitted",
    qnh = "1018",
    qfe = "1016",
    briefing = listOf(
        "FISO TRAINING ON BARTON INFORMATION 120.255",
        "ALPHA TAXIWAY CLOSED BETWEEN A4 AND A5 DUE WIP",
        "BRAVO 4 HOLDING POINT IN USE - NO HOLDING POINT SIGN - HOLD LINE PRESENT"
    )
)