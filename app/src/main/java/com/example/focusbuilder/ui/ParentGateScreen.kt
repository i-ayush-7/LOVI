package com.example.focusbuilder.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import kotlin.random.Random

/**
 * Simple "ask a grown-up" check shown before any purchase screen, so a child
 * can't reach the Google Play purchase sheet on their own.
 */
@Composable
fun ParentGateScreen(
    onPassed: () -> Unit,
    onCancel: () -> Unit
) {
    var a by rememberSaveable { mutableIntStateOf(Random.nextInt(6, 10)) }
    var b by rememberSaveable { mutableIntStateOf(Random.nextInt(6, 10)) }
    var answer by rememberSaveable { mutableStateOf("") }
    var showError by rememberSaveable { mutableStateOf(false) }

    val darkGreen = Color(0xFF1E3A2F)
    val accent = Color(0xFF5CB895)

    Surface(modifier = Modifier.fillMaxSize(), color = Color(0xFFFDFBF7)) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = "Ask a grown-up",
                style = MaterialTheme.typography.headlineLarge,
                fontWeight = FontWeight.Bold,
                color = darkGreen
            )
            Spacer(Modifier.height(12.dp))
            Text(
                text = "This area is for parents. Please answer to continue.",
                style = MaterialTheme.typography.bodyLarge,
                textAlign = TextAlign.Center,
                color = darkGreen.copy(alpha = 0.7f)
            )
            Spacer(Modifier.height(32.dp))
            Text(
                text = "What is $a × $b?",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                color = darkGreen
            )
            Spacer(Modifier.height(16.dp))
            OutlinedTextField(
                value = answer,
                onValueChange = { input ->
                    answer = input.filter { it.isDigit() }.take(3)
                    showError = false
                },
                singleLine = true,
                isError = showError,
                supportingText = if (showError) {
                    { Text("That's not right. Try this one.") }
                } else null,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                modifier = Modifier.fillMaxWidth(),
                shape = CircleShape,
                textStyle = MaterialTheme.typography.titleLarge.copy(textAlign = TextAlign.Center)
            )
            Spacer(Modifier.height(24.dp))
            Button(
                onClick = {
                    if (answer.toIntOrNull() == a * b) {
                        onPassed()
                    } else {
                        // New question on every wrong answer so guessing doesn't work.
                        a = Random.nextInt(6, 10)
                        b = Random.nextInt(6, 10)
                        answer = ""
                        showError = true
                    }
                },
                enabled = answer.isNotEmpty(),
                colors = ButtonDefaults.buttonColors(containerColor = accent),
                shape = CircleShape,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
            ) {
                Text("Continue", fontWeight = FontWeight.Bold, color = Color.White)
            }
            Spacer(Modifier.height(16.dp))
            TextButton(onClick = onCancel) {
                Text("Go back", color = Color.Gray)
            }
        }
    }
}
