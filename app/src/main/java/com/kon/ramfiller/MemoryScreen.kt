package com.kon.ramfiller

import android.app.ActivityManager
import android.content.Context
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MemoryScreen(
    getService: () -> MemoryService?,
    isServiceBound: Boolean
) {
    var totalAllocated by remember { mutableStateOf(0L) }
    var availableRam by remember { mutableStateOf(0L) }
    var totalRam by remember { mutableStateOf(0L) }
    var isFilling by remember { mutableStateOf(false) }
    var showBanner by remember { mutableStateOf(false) }

    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    // Stats Loop
    LaunchedEffect(Unit) {
        while (true) {
            val memInfo = ActivityManager.MemoryInfo()
            val activityManager =
                context.getSystemService(Context.ACTIVITY_SERVICE) as ActivityManager
            activityManager.getMemoryInfo(memInfo)

            availableRam = memInfo.availMem
            totalRam = memInfo.totalMem

            getService()?.let {
                totalAllocated = it.allocatedBytes
            }
            delay(100)
        }
    }

    val usedRam = if (totalRam > 0) totalRam - availableRam else 0L
    val usagePercent = if (totalRam > 0) (usedRam.toDouble() / totalRam) * 100 else 0.0

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("FILL MEMORY", fontWeight = FontWeight.Bold) },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = NeonBlue,
                    titleContentColor = TextWhite,
                    navigationIconContentColor = TextWhite,
                    actionIconContentColor = TextWhite
                )
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(16.dp)
        ) {
            // Stats Row

            // Stats Row
            Row(
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column {
                    Text("Total ${formatBytes(totalRam)}", color = TextWhite)
                    Text("Used ${formatBytes(usedRam)}", color = NeonBlue)
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text("Free ${formatBytes(availableRam)}", color = TextWhite)
                    Text(
                        "Low ${if (availableRam < 200 * 1024 * 1024) "true" else "false"}",
                        color = if (availableRam < 200 * 1024 * 1024) Color.Red else NeonBlue
                    )
                }
            }

            Spacer(modifier = Modifier.weight(0.5f))

            // Center Progress
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier.fillMaxWidth()
            ) {
                CircularProgress(percentage = usagePercent.toFloat(), size = 250.dp)
                Text(
                    text = "${String.format("%.1f", usagePercent)} %",
                    fontSize = 48.sp,
                    color = TextWhite,
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(modifier = Modifier.weight(0.5f))

            // Buttons Grid
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                MemoryButton("10 MB", Modifier.weight(1f)) { getService()?.allocate(10) }
                MemoryButton("50 MB", Modifier.weight(1f)) { getService()?.allocate(50) }
                MemoryButton("100 MB", Modifier.weight(1f)) { getService()?.allocate(100) }
                MemoryButton("500 MB", Modifier.weight(1f)) { getService()?.allocate(500) }
            }

            Spacer(modifier = Modifier.height(20.dp))

            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                MemoryButton("FILL FULL (SLOW)", Modifier.weight(1f)) {
                    scope.launch {
                        isFilling = true
                        while (isFilling && availableRam > 200 * 1024 * 1024) { // Stop if free < 200MB
                            getService()?.allocate(200)
                            delay(500) // Slow
                        }
                        isFilling = false
                    }
                }
                MemoryButton("FILL FULL (QUICK)", Modifier.weight(1f)) {
                    scope.launch {
                        isFilling = true
                        while (isFilling && availableRam > 200 * 1024 * 1024) {
                            getService()?.allocate(500)
                            delay(100) // Quick
                        }
                        isFilling = false
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            Button(
                onClick = {
                    isFilling = false // Stop filling if running
                    getService()?.clear()
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .border(1.dp, NeonBlue, RoundedCornerShape(8.dp)),
                colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent),
                shape = RoundedCornerShape(8.dp)
            ) {
                Text("CLEAR USED MEMORY", color = TextWhite, fontWeight = FontWeight.Bold)
            }

            Spacer(modifier = Modifier.height(16.dp))


            // Install ad placeholder - purely visual as per request
            // Using a Card to simulate the banner area
            if (showBanner) {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White)
                ) {
                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Text("Ad Banner Placeholder", color = Color.Black)
                    }
                }
            }
        }
    }
}

@Composable
fun MemoryButton(text: String, modifier: Modifier = Modifier, onClick: () -> Unit) {
    Button(
        onClick = onClick,
        modifier = modifier
            .height(40.dp)
            .border(1.dp, NeonBlue, RoundedCornerShape(8.dp)),
        colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent),
        shape = RoundedCornerShape(8.dp),
        contentPadding = PaddingValues(0.dp)
    ) {
        Text(text, color = TextWhite, fontSize = 12.sp, fontWeight = FontWeight.Bold)
    }
}

@Composable
fun CircularProgress(percentage: Float, size: Dp) {
    Canvas(modifier = Modifier.size(size)) {
        val strokeWidth = 8.dp.toPx()
        val radius = size.toPx() / 2 - strokeWidth / 2

        // Background Circle
        drawCircle(
            color = DarkBlue,
            radius = radius,
            style = Stroke(width = strokeWidth)
        )

        // Progress Arc
        drawArc(
            color = NeonBlue,
            startAngle = -90f,
            sweepAngle = 3.6f * percentage,
            useCenter = false,
            style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
        )
    }
}

@Preview
@Composable
fun MemoryScreenPreview() {
    RamFillerTheme {
        MemoryScreen(getService = { null }, isServiceBound = false)
    }
}

fun formatBytes(bytes: Long): String {
    val mb = bytes / (1024 * 1024)
    return "$mb MB"
}