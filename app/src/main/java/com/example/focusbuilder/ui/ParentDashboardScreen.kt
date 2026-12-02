package com.example.focusbuilder.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.focusbuilder.data.ProgressStore

@Composable
fun ParentDashboardScreen(
    onNavigateBack: () -> Unit
) {
    // Real stats recorded on this device by ProgressStore.
    val stats = remember { ProgressStore.snapshot() }
    val hasData = stats.totalPlayMs > 0 || stats.gamesFinishedTotal > 0

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(24.dp)
    ) {
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
        ) {
            Spacer(modifier = Modifier.height(24.dp))

            Text(
                text = "Parent Dashboard",
                style = MaterialTheme.typography.headlineLarge,
                color = MaterialTheme.colorScheme.onBackground
            )

            Spacer(modifier = Modifier.height(24.dp))

            androidx.compose.foundation.Image(
                painter = androidx.compose.ui.res.painterResource(id = com.example.focusbuilder.R.drawable.illust_dashboard),
                contentDescription = "A gentle mama bear watching over a cub, representing the parent dashboard",
                contentScale = androidx.compose.ui.layout.ContentScale.Fit,
                modifier = Modifier.fillMaxWidth().aspectRatio(16f / 9f)
            )

            Spacer(modifier = Modifier.height(32.dp))

            if (!hasData) {
                Text(
                    text = "No practice yet. Play a game together and progress will show up here.",
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.7f)
                )
                Spacer(modifier = Modifier.height(16.dp))
            }

            DashboardStatCard(title = "Practice today", stat = formatDuration(stats.todayPlayMs))
            Spacer(modifier = Modifier.height(16.dp))
            DashboardStatCard(title = "Total practice time", stat = formatDuration(stats.totalPlayMs))
            Spacer(modifier = Modifier.height(16.dp))
            DashboardStatCard(
                title = "Games finished (last 7 days)",
                stat = pluralGames(stats.gamesFinishedThisWeek)
            )
            Spacer(modifier = Modifier.height(16.dp))
            DashboardStatCard(title = "Games finished in total", stat = pluralGames(stats.gamesFinishedTotal))

            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = "Progress is stored only on this device.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.5f)
            )
            val uriHandler = androidx.compose.ui.platform.LocalUriHandler.current
            androidx.compose.material3.TextButton(
                onClick = { uriHandler.openUri(PRIVACY_POLICY_URL) },
                contentPadding = PaddingValues(0.dp)
            ) {
                Text(text = "Privacy policy", style = MaterialTheme.typography.bodyMedium)
            }
            Spacer(modifier = Modifier.height(16.dp))
        }

        Button(
            onClick = onNavigateBack,
            shape = RoundedCornerShape(50),
            colors = ButtonDefaults.buttonColors(
                containerColor = MaterialTheme.colorScheme.surface,
                contentColor = MaterialTheme.colorScheme.onBackground
            ),
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp)
        ) {
            Text(text = "Close", style = MaterialTheme.typography.labelLarge)
        }
    }
}

private fun formatDuration(ms: Long): String {
    val minutes = ms / 60_000
    return when {
        ms <= 0 -> "0 mins"
        minutes < 1 -> "Under 1 min"
        minutes < 60 -> if (minutes == 1L) "1 min" else "$minutes mins"
        else -> "${minutes / 60} h ${minutes % 60} min"
    }
}

private fun pluralGames(count: Int): String = if (count == 1) "1 game" else "$count games"

@Composable
fun DashboardStatCard(title: String, stat: String) {
    Card(
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(24.dp)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.7f)
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = stat,
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.primary
            )
        }
    }
}
