package com.kidslab.moneyexplorer.ui.screens.welcome

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import com.kidslab.moneyexplorer.ui.components.BigActionButton
import com.kidslab.moneyexplorer.ui.components.ScreenHeader
import com.kidslab.moneyexplorer.ui.components.StepButton
import com.kidslab.moneyexplorer.ui.theme.GreenSave
import com.kidslab.moneyexplorer.ui.theme.PurpleLight
import com.kidslab.moneyexplorer.ui.theme.PurpleMain
import com.kidslab.moneyexplorer.ui.theme.TextDark
import com.kidslab.moneyexplorer.ui.theme.TextSoft
import com.kidslab.moneyexplorer.ui.theme.YellowLight

/**
 * Pantalla 1: Bienvenida.
 * Tres decisiones: avatar, nombre opcional y primera meta.
 */
@Composable
fun WelcomeScreen(
    viewModel: WelcomeViewModel,
    onFinished: () -> Unit
) {
    val state by viewModel.uiState.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp)
    ) {
        ScreenHeader(
            emoji = "\uD83D\uDC4B",
            title = "Hola explorador",
            subtitle = "Elige tu avatar y tu primera meta de ahorro"
        )

        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = "1. Elige tu avatar",
            style = MaterialTheme.typography.titleMedium,
            color = TextDark
        )
        Spacer(modifier = Modifier.height(10.dp))

        state.avatars.chunked(4).forEach { rowAvatars ->
            Row(
                modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                rowAvatars.forEach { avatar ->
                    val selected = avatar == state.selectedAvatar
                    Box(
                        modifier = Modifier
                            .size(66.dp)
                            .clip(CircleShape)
                            .background(if (selected) PurpleMain else PurpleLight)
                            .clickable { viewModel.selectAvatar(avatar) },
                        contentAlignment = Alignment.Center
                    ) {
                        Text(text = avatar, style = MaterialTheme.typography.headlineMedium)
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = "2. Tu nombre (opcional)",
            style = MaterialTheme.typography.titleMedium,
            color = TextDark
        )
        Spacer(modifier = Modifier.height(8.dp))
        OutlinedTextField(
            value = state.name,
            onValueChange = { viewModel.updateName(it) },
            placeholder = { Text("Como te llamamos?") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(20.dp))
        Text(
            text = "3. Tu primera meta",
            style = MaterialTheme.typography.titleMedium,
            color = TextDark
        )
        Spacer(modifier = Modifier.height(8.dp))

        state.starterGoals.forEachIndexed { index, goal ->
            val selected = !state.customGoalSelected && state.selectedGoalIndex == index
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 5.dp)
                    .clickable { viewModel.selectStarterGoal(index) },
                colors = CardDefaults.cardColors(
                    containerColor = if (selected) PurpleLight else MaterialTheme.colorScheme.surface
                )
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(text = goal.emoji, style = MaterialTheme.typography.headlineMedium)
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(
                            text = goal.name,
                            style = MaterialTheme.typography.titleMedium,
                            color = TextDark
                        )
                        Text(
                            text = "${goal.target} Monedas Explorer",
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextSoft
                        )
                    }
                }
            }
        }

        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 5.dp)
                .clickable { viewModel.selectCustomGoal() },
            colors = CardDefaults.cardColors(
                containerColor = if (state.customGoalSelected) YellowLight else MaterialTheme.colorScheme.surface
            )
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(text = "\u2B50", style = MaterialTheme.typography.headlineMedium)
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(
                        text = "Meta personalizada",
                        style = MaterialTheme.typography.titleMedium,
                        color = TextDark
                    )
                }
                if (state.customGoalSelected) {
                    Spacer(modifier = Modifier.height(12.dp))
                    OutlinedTextField(
                        value = state.customGoalName,
                        onValueChange = { viewModel.updateCustomGoalName(it) },
                        placeholder = { Text("Que quieres conseguir?") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        StepButton(symbol = "-", onClick = { viewModel.decreaseCustomTarget() })
                        Text(
                            text = "${state.customGoalTarget} monedas",
                            style = MaterialTheme.typography.titleLarge,
                            color = TextDark
                        )
                        StepButton(symbol = "+", onClick = { viewModel.increaseCustomTarget() })
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))
        BigActionButton(
            emoji = "\uD83D\uDE80",
            text = "Empezar aventura",
            enabled = state.canContinue,
            container = GreenSave,
            onClick = { viewModel.finish(onFinished) }
        )
        Spacer(modifier = Modifier.height(24.dp))
    }
}
