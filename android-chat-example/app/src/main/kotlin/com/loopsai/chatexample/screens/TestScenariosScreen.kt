package com.loopsai.chatexample.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.outlined.Cancel
import androidx.compose.material.icons.outlined.Circle
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.loopsai.chatexample.chat.launchChat
import com.loopsai.chatexample.data.AppState
import com.loopsai.chatexample.data.Catalog
import com.loopsai.chatexample.data.TestResult
import com.loopsai.chatexample.data.TestResults
import com.loopsai.chatexample.data.TestScenario

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TestScenariosScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Test Scenarios") },
                navigationIcon = {
                    IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back") }
                },
                actions = {
                    TextButton(onClick = { TestResults.reset(context) }) { Text("Reset") }
                }
            )
        }
    ) { padding ->
        LazyColumn(
            Modifier.fillMaxSize().padding(padding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Text(
                    "Passed ${TestResults.count(TestResult.PASSED)} · Failed ${TestResults.count(TestResult.FAILED)} · Untested ${TestResults.count(TestResult.UNTESTED)}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            items(TestScenario.all, key = { it.id }) { scenario ->
                ScenarioCard(scenario) {
                    val product = Catalog.products.firstOrNull()
                    launchChat(
                        context,
                        scenario.intent(product),
                        seedProduct = scenario.seedProduct(product),
                        presentation = scenario.presentation,
                        overrides = scenario.overrides
                    )
                }
            }
        }
    }
}

@Composable
private fun ScenarioCard(scenario: TestScenario, run: () -> Unit) {
    val context = LocalContext.current
    val result = TestResults.get(scenario)
    Card(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    when (result) {
                        TestResult.UNTESTED -> Icons.Outlined.Circle
                        TestResult.PASSED -> Icons.Filled.CheckCircle
                        TestResult.FAILED -> Icons.Outlined.Cancel
                    },
                    contentDescription = result.title,
                    tint = when (result) {
                        TestResult.UNTESTED -> MaterialTheme.colorScheme.onSurfaceVariant
                        TestResult.PASSED -> Color(0xFF2E7D32)
                        TestResult.FAILED -> MaterialTheme.colorScheme.error
                    }
                )
                Spacer(Modifier.width(8.dp))
                Text(scenario.title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f))
                Text(
                    (scenario.presentation ?: AppState.presentation).title,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Text(scenario.expectation, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Button(onClick = run) {
                    Icon(Icons.Filled.PlayArrow, contentDescription = null)
                    Text("Run", modifier = Modifier.padding(start = 4.dp))
                }
                Spacer(Modifier.weight(1f))
                TestResult.entries.filter { it != TestResult.UNTESTED }.forEach { option ->
                    FilterChip(
                        selected = result == option,
                        onClick = { TestResults.set(context, scenario, if (result == option) TestResult.UNTESTED else option) },
                        label = { Text(option.title) }
                    )
                }
            }
        }
    }
}
