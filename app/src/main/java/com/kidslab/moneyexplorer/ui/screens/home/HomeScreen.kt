package com.kidslab.moneyexplorer.ui.screens.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.kidslab.moneyexplorer.ui.components.BigActionButton
import com.kidslab.moneyexplorer.ui.components.EducationCapsuleCard
import com.kidslab.moneyexplorer.ui.components.FeedbackBanner
import com.kidslab.moneyexplorer.ui.components.KidProgressBar
import com.kidslab.moneyexplorer.ui.components.ScreenHeader
import com.kidslab.moneyexplorer.ui.components.StatTile
import com.kidslab.moneyexplorer.ui.theme.BlueLight
import com.kidslab.moneyexplorer.ui.theme.GreenLight
import com.kidslab.moneyexplorer.ui.theme.GreenSave
import com.kidslab.moneyexplorer.ui.theme.PinkFun
import com.kidslab.moneyexplorer.ui.theme.PurpleMain
import com.kidslab.moneyexplorer.ui.theme.TextDark
import com.kidslab.moneyexplorer.ui.theme.TextSoft
import com.kidslab.moneyexplorer.ui.theme.YellowCoin
import com.kidslab.moneyexplorer.ui.theme.YellowLight

/** Pantalla 2: Inicio / Mi dinero. */
@Composable
fun HomeScreen(
    viewModel: HomeViewModel,
    onOpenQuiz: () -> Unit,
    onOpenHistory: () -> Unit,
    onOpenGoals: () -> Unit
) {
    val state by viewModel.uiState.collectAsState()
    val message by viewModel.message.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp)
    ) {
        ScreenHeader(
            emoji = state.avatar,
            title = if (state.name.isBlank()) "Mi dinero" else "Hola, ${state.name}",
            subtitle = "Nivel ${state.level} \u00B7 Monedas Explorer"
        )

        if (message != null) {
            FeedbackBanner(
                emoji = "\u2728",
                message = message ?: "",
                background = GreenLight
            )
            Spacer(modifier = Modifier.height(12.dp))
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            StatTile(
                emoji = "\uD83E\uDE99",
                label = "Disponibles",
                value = state.availableCoins.toString(),
                background = YellowLight,
                modifier = Modifier.weight(1f)
            )
            StatTile(
                emoji = "\uD83D\uDC37",
                label = "Ahorradas",
                value = state.savedCoins.toString(),
                background = GreenLight,
                modifier = Modifier.weight(1f)
            )
            StatTile(
                emoji = "\u2B50",
                label = "Nivel",
                value = state.level.toString(),
                background = BlueLight,
                modifier = Modifier.weight(1f)
            )
        }

        Spacer(modifier = Modifier.height(16.dp))
        Card(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(18.dp)) {
                Text(
                    text = "Mi objetivo actual",
                    style = MaterialTheme.typography.titleMedium,
                    color = TextDark
                )
                Spacer(modifier = Modifier.height(6.dp))
                val goal = state.currentGoal
                if (goal == null) {
                    Text(
                        text = "Todavia no tienes ninguna meta. Crea una en Metas.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextSoft
                    )
                } else {
                    Text(
                        text = "${goal.emoji}  ${goal.name}",
                        style = MaterialTheme.typography.titleLarge,
                        color = TextDark
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    KidProgressBar(progress = goal.progress, color = GreenSave)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "${goal.currentAmount} de ${goal.targetAmount} monedas \u00B7 ${state.goalPercent}%",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextSoft
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = YellowLight)
        ) {
            Column(modifier = Modifier.padding(18.dp)) {
                Text(
                    text = "Experiencia",
                    style = MaterialTheme.typography.titleMedium,
                    color = TextDark
                )
                Spacer(modifier = Modifier.height(8.dp))
                KidProgressBar(progress = state.levelProgress, color = YellowCoin)
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "${state.experience} puntos de experiencia",
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextSoft
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))
        BigActionButton(
            emoji = "\uD83D\uDCB0",
            text = if (state.allowanceAvailable) {
                "Recibir asignacion semanal"
            } else {
                "Asignacion ya recibida"
            },
            enabled = state.allowanceAvailable,
            container = GreenSave,
            onClick = { viewModel.claimAllowance() }
        )

        Spacer(modifier = Modifier.height(12.dp))
        BigActionButton(
            emoji = "\uD83E\uDDE0",
            text = "Jugar: necesidad o deseo",
            container = PinkFun,
            onClick = {
                viewModel.clearMessage()
                onOpenQuiz()
            }
        )

        Spacer(modifier = Modifier.height(12.dp))
        BigActionButton(
            emoji = "\uD83D\uDCDC",
            text = "Ver mi historial",
            container = PurpleMain,
            onClick = {
                viewModel.clearMessage()
                onOpenHistory()
            }
        )

        Spacer(modifier = Modifier.height(12.dp))
        BigActionButton(
            emoji = "\uD83C\uDFAF",
            text = "Mis metas de ahorro",
            container = PurpleMain,
            onClick = {
                viewModel.clearMessage()
                onOpenGoals()
            }
        )

        Spacer(modifier = Modifier.height(16.dp))
        EducationCapsuleCard(capsule = state.capsule)
        Spacer(modifier = Modifier.height(24.dp))
    }
}
