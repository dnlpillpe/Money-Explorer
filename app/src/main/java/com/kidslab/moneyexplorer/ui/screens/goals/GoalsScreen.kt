package com.kidslab.moneyexplorer.ui.screens.goals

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
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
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
import com.kidslab.moneyexplorer.data.local.entity.SavingsGoal
import com.kidslab.moneyexplorer.ui.components.BigActionButton
import com.kidslab.moneyexplorer.ui.components.EducationCapsuleCard
import com.kidslab.moneyexplorer.ui.components.EmptyState
import com.kidslab.moneyexplorer.ui.components.FeedbackBanner
import com.kidslab.moneyexplorer.ui.components.KidProgressBar
import com.kidslab.moneyexplorer.ui.components.ScreenHeader
import com.kidslab.moneyexplorer.ui.components.StepButton
import com.kidslab.moneyexplorer.ui.theme.GreenLight
import com.kidslab.moneyexplorer.ui.theme.GreenSave
import com.kidslab.moneyexplorer.ui.theme.PurpleLight
import com.kidslab.moneyexplorer.ui.theme.PurpleMain
import com.kidslab.moneyexplorer.ui.theme.TextDark
import com.kidslab.moneyexplorer.ui.theme.TextSoft
import com.kidslab.moneyexplorer.ui.theme.YellowLight

/** Pantalla 6: Metas de ahorro (maximo 3). */
@Composable
fun GoalsScreen(viewModel: GoalsViewModel) {
    val state by viewModel.uiState.collectAsState()
    val form by viewModel.form.collectAsState()
    val message by viewModel.message.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp)
    ) {
        ScreenHeader(
            emoji = "\uD83C\uDFAF",
            title = "Mis metas",
            subtitle = "Tienes ${state.available} monedas disponibles"
        )

        if (message != null) {
            FeedbackBanner(
                emoji = "\u2728",
                message = message ?: "",
                background = GreenLight
            )
            Spacer(modifier = Modifier.height(12.dp))
        }

        if (state.goals.isEmpty()) {
            EmptyState(emoji = "\uD83C\uDF1F", message = "Crea tu primera meta de ahorro")
        }

        state.goals.forEach { goal ->
            GoalCard(
                goal = goal,
                quickAmounts = viewModel.quickAmounts,
                available = state.available,
                onContribute = { amount -> viewModel.contribute(goal, amount) }
            )
            Spacer(modifier = Modifier.height(12.dp))
        }

        if (form.visible) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = YellowLight)
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Text(
                        text = "Nueva meta",
                        style = MaterialTheme.typography.titleMedium,
                        color = TextDark
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    OutlinedTextField(
                        value = form.name,
                        onValueChange = { viewModel.updateName(it) },
                        placeholder = { Text("Nombre de la meta") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        viewModel.emojiOptions.forEach { emoji ->
                            Box(
                                modifier = Modifier
                                    .size(48.dp)
                                    .clip(CircleShape)
                                    .background(if (form.emoji == emoji) PurpleMain else PurpleLight)
                                    .clickable { viewModel.selectEmoji(emoji) },
                                contentAlignment = Alignment.Center
                            ) {
                                Text(text = emoji, style = MaterialTheme.typography.titleLarge)
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        StepButton(symbol = "-", onClick = { viewModel.decreaseTarget() })
                        Text(
                            text = "${form.target} monedas",
                            style = MaterialTheme.typography.titleLarge,
                            color = TextDark
                        )
                        StepButton(symbol = "+", onClick = { viewModel.increaseTarget() })
                    }
                    Spacer(modifier = Modifier.height(14.dp))
                    BigActionButton(
                        emoji = "\u2705",
                        text = "Guardar meta",
                        container = GreenSave,
                        onClick = { viewModel.createGoal() }
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    BigActionButton(
                        emoji = "\u274C",
                        text = "Cancelar",
                        container = PurpleMain,
                        onClick = { viewModel.hideForm() }
                    )
                }
            }
        } else if (state.canCreateMore) {
            BigActionButton(
                emoji = "\u2795",
                text = "Crear nueva meta",
                container = PurpleMain,
                onClick = { viewModel.showForm() }
            )
        } else {
            Text(
                text = "Ya tienes tres metas. Completa una para crear otra.",
                style = MaterialTheme.typography.bodyMedium,
                color = TextSoft
            )
        }

        Spacer(modifier = Modifier.height(20.dp))
        EducationCapsuleCard(capsule = viewModel.capsule)
        Spacer(modifier = Modifier.height(24.dp))
    }
}

@Composable
private fun GoalCard(
    goal: SavingsGoal,
    quickAmounts: List<Int>,
    available: Int,
    onContribute: (Int) -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = if (goal.completed) GreenLight else MaterialTheme.colorScheme.surface
        )
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(text = goal.emoji, style = MaterialTheme.typography.headlineLarge)
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text(
                        text = goal.name,
                        style = MaterialTheme.typography.titleLarge,
                        color = TextDark
                    )
                    Text(
                        text = "${goal.currentAmount} de ${goal.targetAmount} monedas",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextSoft
                    )
                }
            }
            Spacer(modifier = Modifier.height(12.dp))
            KidProgressBar(progress = goal.progress, color = GreenSave)
            Spacer(modifier = Modifier.height(12.dp))

            if (goal.completed) {
                Text(
                    text = "\uD83C\uDF89 Meta conseguida",
                    style = MaterialTheme.typography.titleMedium,
                    color = GreenSave
                )
            } else {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    quickAmounts.forEach { amount ->
                        Button(
                            onClick = { onContribute(amount) },
                            enabled = amount <= available,
                            colors = ButtonDefaults.buttonColors(containerColor = GreenSave),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text(text = "+$amount", style = MaterialTheme.typography.labelLarge)
                        }
                    }
                }
            }
        }
    }
}
