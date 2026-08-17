package io.github.elmiguel42.bartonatis

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import kotlinx.coroutines.launch
import kotlinx.coroutines.delay
import java.time.format.DateTimeFormatter
import androidx.compose.ui.platform.LocalContext
import androidx.compose.foundation.clickable
import android.util.Log

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            EgcbBriefScreen()
        }
    }
}

@Composable
fun EgcbBriefScreen() {

    var liveAtis by remember {
        mutableStateOf(atis)
    }

    val scope = rememberCoroutineScope()

    var isRefreshing by remember {
        mutableStateOf(false)
    }

    var lastChecked by remember {
        mutableStateOf("--:--")
    }

    val context = LocalContext.current

    LaunchedEffect(Unit) {
        while (true) {
            try {
                isRefreshing = true

                liveAtis = fetchAtis()

                lastChecked = java.time.LocalTime.now()
                    .format(DateTimeFormatter.ofPattern("HH:mm"))

            } catch (e: Exception) {
                Log.e("ATIS", "Refresh failed", e)
            } finally {
                isRefreshing = false
            }

            delay(15 * 60 * 1000L)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
            .padding(
                start = 24.dp,
                end = 24.dp,
                top = 48.dp,
                bottom = 48.dp
            )
    ) {

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Top
        ) {
            Column {
                Text(
                    text = "Barton ATIS",
                    fontSize = 28.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.Black
                )

                Text(
                    text = liveAtis.date,
                    fontSize = 20.sp,
                    color = Color.DarkGray
                )
            }

            Text(
                text = "✕",
                fontSize = 28.sp,
                color = Color.Black,
                modifier = Modifier
                    .size(48.dp)
                    .clickable {
                        (context as? ComponentActivity)?.finishAndRemoveTask()
                    }
                    .wrapContentSize(Alignment.Center)
            )
        }

        Spacer(modifier = Modifier.height(32.dp))

        if (liveAtis.airfieldStatus.equals("Airfield Closed", ignoreCase = true)) {

            Spacer(modifier = Modifier.weight(1f))

            Text(
                text = "AIRFIELD CLOSED",
                fontSize = 36.sp,
                fontWeight = FontWeight.Bold,
                color = Color.Black,
                modifier = Modifier.align(Alignment.CenterHorizontally)
            )

            Spacer(modifier = Modifier.weight(1f))

        } else {

            Text(
                text = "Information ${liveAtis.information}",
                fontSize = 32.sp,
                fontWeight = FontWeight.Bold,
                color = Color.Black
            )

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "${liveAtis.zuluTime} Zulu",
                    fontSize = 28.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.Black
                )

                Text(
                    text = "${liveAtis.localTime} Local",
                    fontSize = 24.sp,
                    color = Color.DarkGray
                )
            }

            Spacer(modifier = Modifier.height(32.dp))

            Text(
                text = "ACTIVE RUNWAY",
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold,
                color = Color.Black
            )

            Text(
                text = "${liveAtis.runway}     ${liveAtis.circuit}",
                fontSize = 52.sp,
                fontWeight = FontWeight.Bold,
                color = Color.Black
            )

            if (!liveAtis.touchAndGos.equals("Permitted", ignoreCase = true)) {
                Text(
                    text = "TOUCH AND GO'S: ${liveAtis.touchAndGos.uppercase()}",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.Red
                )
            }

            Spacer(modifier = Modifier.height(18.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text(
                        text = "QNH",
                        fontSize = 28.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.Black
                    )

                    Text(
                        text = liveAtis.qnh,
                        fontSize = 52.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.Black
                    )
                }

                Column(
                    horizontalAlignment = Alignment.End
                ) {
                    Text(
                        text = "QFE",
                        fontSize = 28.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.Black
                    )

                    Text(
                        text = liveAtis.qfe,
                        fontSize = 52.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.Black
                    )
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            Text(
                text = "BRIEFING",
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = Color.Black
            )

            Spacer(modifier = Modifier.height(8.dp))

            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
            ) {
                items(liveAtis.briefing) { message ->
                    Text(
                        text = message,
                        fontSize = 16.sp,
                        color = Color.Black,
                        lineHeight = 22.sp
                    )

                    Spacer(modifier = Modifier.height(8.dp))
                }
            }
        }

        Button(
            onClick = {
                scope.launch {
                    isRefreshing = true

                    try {
                        liveAtis = fetchAtis()

                        lastChecked = java.time.LocalTime.now()
                            .format(DateTimeFormatter.ofPattern("HH:mm"))

                    } catch (e: Exception) {
                        Log.e("ATIS", "Manual refresh failed", e)
                    } finally {
                        isRefreshing = false
                    }
                }
            },
            enabled = !isRefreshing,
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp)
        ) {
            Text(
                text = if (isRefreshing) "REFRESHING..." else "REFRESH",
                fontSize = 20.sp
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = "Last checked: $lastChecked",
            fontSize = 14.sp,
            color = Color.DarkGray
        )
    }
}