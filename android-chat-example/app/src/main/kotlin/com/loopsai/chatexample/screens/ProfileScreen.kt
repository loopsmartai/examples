package com.loopsai.chatexample.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.automirrored.outlined.ArrowForward
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.loopsai.chatexample.chat.ChatIntent
import com.loopsai.chatexample.chat.LoopsConfig
import com.loopsai.chatexample.chat.launchChat
import com.loopsai.chatexample.components.BrandChip
import com.loopsai.chatexample.data.AnalyticsLog
import com.loopsai.chatexample.data.AppState
import com.loopsai.chatexample.data.Catalog
import com.loopsai.chatexample.data.ChatPresentation
import com.loopsai.chatexample.data.TestResult
import com.loopsai.chatexample.data.TestResults
import com.loopsai.chatexample.data.TestScenario
import com.loopsai.chatexample.data.Bag
import androidx.compose.ui.platform.LocalContext
import com.loopsai.chatexample.ui.theme.BrandTheme

/**
 * Profile / demo settings: user context, locale, environment, agent info, and
 * developer controls. Feeds directly into the chat config. Mirror of the iOS
 * `ProfileView`.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ProfileScreen(
    onOpenEvents: () -> Unit,
    onOpenScenarios: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var showResetConfirm by remember { mutableStateOf(false) }

    LaunchedEffect(AppState.environment) {
        AppState.refreshAvailability()
    }

    Column(
        modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text("Profile", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)

        SectionCard("User Context") {
            OutlinedTextField(AppState.userId, { AppState.userId = it }, label = { Text("User ID") }, singleLine = true, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(AppState.firstName, { AppState.firstName = it }, label = { Text("First name") }, singleLine = true, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(
                AppState.email, { AppState.email = it }, label = { Text("Email") }, singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                modifier = Modifier.fillMaxWidth()
            )
        }

        SectionCard("Locale") {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                AppState.localeOptions.forEach { option ->
                    BrandChip(option.uppercase(), selected = AppState.locale == option) { AppState.locale = option }
                }
            }
        }

        SectionCard("Environment") {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                AppState.Env.entries.forEach { env ->
                    BrandChip(env.title, selected = AppState.environment == env) { AppState.setEnvironment(context, env) }
                }
            }
            Text(AppState.environment.subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }

        SectionCard("Cart Scenarios") {
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                AppState.CartScenario.entries.forEach { scenario ->
                    BrandChip(scenario.title, selected = AppState.cartScenario == scenario) {
                        AppState.cartScenario = scenario
                    }
                }
            }
            Text(
                AppState.cartScenario.subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            TextButton(onClick = { Bag.seedSampleItems() }) {
                Text("Pre-fill sample bag (2 items)")
            }
        }

        SectionCard("Chat Presentation") {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                ChatPresentation.entries.forEach { style ->
                    BrandChip(style.title, selected = AppState.presentation == style) { AppState.presentation = style }
                }
            }
        }

        SectionCard("Testing") {
            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Test Scenarios", style = MaterialTheme.typography.bodyMedium)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        "${TestResults.count(TestResult.PASSED)}/${TestScenario.all.size}",
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    TextButton(onClick = onOpenScenarios) {
                        Text("Open")
                        Icon(Icons.AutoMirrored.Outlined.ArrowForward, contentDescription = null, modifier = Modifier.padding(start = 4.dp))
                    }
                }
            }
            HorizontalDivider()
            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Sheet lab", style = MaterialTheme.typography.bodyMedium)
                TextButton(onClick = {
                    TestScenario.all.firstOrNull { it.id == "sheet-lab" }?.let { scenario ->
                        val product = Catalog.products.firstOrNull()
                        launchChat(
                            context,
                            scenario.intent(product),
                            seedProduct = scenario.seedProduct(product),
                            presentation = scenario.presentation,
                            overrides = scenario.overrides
                        )
                    }
                }) { Text("Run") }
            }
        }

        SectionCard("Loops AI Agent") {
            LabeledValue("Agent ID", LoopsConfig.AGENT_ID)
            LabeledValue(
                "Channel availability",
                when (AppState.isAgentAvailable) {
                    true -> "Active"
                    false -> "Passive"
                    null -> "Checking..."
                }
            )
            Text(
                "Configure loops.agentId in loops.properties to connect your own Loops AI agent.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        SectionCard("Developer Settings") {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text("Analytics debug overlay", style = MaterialTheme.typography.bodyMedium)
                Switch(checked = AppState.showAnalyticsOverlay, onCheckedChange = { AppState.showAnalyticsOverlay = it })
            }
            HorizontalDivider()
            Row(
                Modifier.fillMaxWidth().padding(vertical = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Captured events", style = MaterialTheme.typography.bodyMedium)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("${AnalyticsLog.count}", color = MaterialTheme.colorScheme.onSurfaceVariant)
                    TextButton(onClick = onOpenEvents) {
                        Text("View")
                        Icon(Icons.AutoMirrored.Outlined.ArrowForward, contentDescription = null, modifier = Modifier.padding(start = 4.dp))
                    }
                }
            }
            HorizontalDivider()
            TextButton(onClick = { showResetConfirm = true }) {
                Icon(Icons.Outlined.DeleteOutline, contentDescription = null, tint = MaterialTheme.colorScheme.error)
                Text("Reset all data", color = MaterialTheme.colorScheme.error, modifier = Modifier.padding(start = 8.dp))
            }
        }

        com.loopsai.chatexample.components.BrandPrimaryButton(title = "Open AI Assistant", icon = Icons.Outlined.AutoAwesome, modifier = Modifier.fillMaxWidth()) {
            launchChat(context, ChatIntent.Open, entryPoint = "showcase_profile")
        }
    }

    if (showResetConfirm) {
        AlertDialog(
            onDismissRequest = { showResetConfirm = false },
            confirmButton = {
                TextButton(onClick = {
                    AppState.resetAllData(context)
                    showResetConfirm = false
                }) { Text("Reset", color = MaterialTheme.colorScheme.error) }
            },
            dismissButton = { TextButton(onClick = { showResetConfirm = false }) { Text("Cancel") } },
            title = { Text("Reset everything?") },
            text = { Text("This clears your bag, captured events, profile and chat session — including the cached web chat. This can't be undone.") }
        )
    }
}

@Composable
private fun SectionCard(title: String, content: @Composable () -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(title.uppercase(), style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant, fontWeight = FontWeight.SemiBold)
        Card(Modifier.fillMaxWidth()) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) { content() }
        }
    }
}

@Composable
private fun LabeledValue(label: String, value: String) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(value, style = MaterialTheme.typography.bodySmall, fontFamily = FontFamily.Monospace)
    }
}
