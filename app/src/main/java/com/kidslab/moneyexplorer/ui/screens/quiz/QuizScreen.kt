package com.kidslab.moneyexplorer.ui.screens.quiz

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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.kidslab.moneyexplorer.ui.components.BigActionButton
import com.kidslab.moneyexplorer.ui.components.EmptyState
import com.kidslab.moneyexplorer.ui.components.FeedbackBanner
import com.kidslab.moneyexplorer.ui.components.ScreenHeader
import com.kidslab.moneyexplorer.ui.theme.BlueLight
import com.kidslab.moneyexplorer.ui.theme.BlueShare
import com.kidslab.moneyexplorer.ui.theme.GreenLight
import com.kidslab.moneyexplorer.ui.theme.GreenSave
import com.kidslab.moneyexplorer.ui.theme.PinkFun
import com.kidslab.moneyexplorer.ui.theme.PinkLight
import com.kidslab.moneyexplorer.ui.theme.PurpleLight
import com.kidslab.moneyexplorer.ui.theme.PurpleMain
import com.kidslab.moneyexplorer.ui.theme.TextDark
import com.kidslab.moneyexplorer.ui.theme.TextSoft

@Composable
fun QuizScreen(viewModel: QuizViewModel) {
    val state by viewModel.uiState.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp)
    ) {
        ScreenHeader(
            emoji = "\uD83E\uDDE0",
            title = "Necesidad o deseo",
            subtitle = "Aciertos: ${state.correctCount} de ${state.answeredCount}"
        )

        val question = state.currentQuestion
        if (state.questions.isEmpty()) {
            EmptyState(emoji = "\u23F3", message = "Preparando las tarjetas...")
            return@Column
        }

        if (question == null) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = GreenLight)
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth().padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(text = "\uD83C\uDF89", style = MaterialTheme.typography.headlineLarge)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Has terminado las tarjetas",
                        style = MaterialTheme.typography.titleLarge,
                        color = TextDark
                    )
                    Text(
                        text = "Aciertos: ${state.correctCount} de ${state.answeredCount}",
                        style = MaterialTheme.typography.bodyLarge,
                        color = TextSoft
                    )
                }
            }
            Spacer(modifier = Modifier.height(16.dp))
            BigActionButton(
                emoji = "\uD83D\uDD01",
                text = "Jugar otra vez",
                container = PurpleMain,
                onClick = { viewModel.restart() }
            )
            return@Column
        }

        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = PurpleLight)
        ) {
            Column(
                modifier = Modifier.fillMaxWidth().padding(28.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(text = question.emoji, style = MaterialTheme.typography.headlineLarge)
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = question.label,
                    style = MaterialTheme.typography.headlineMedium,
                    color = TextDark,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "Tarjeta ${state.index + 1} de ${state.questions.size}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextSoft
                )
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        if (!state.answered) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                BigActionButton(
                    emoji = "\uD83D\uDCA7",
                    text = "NECESIDAD",
                    container = BlueShare,
                    modifier = Modifier.weight(1f),
                    onClick = { viewModel.answer(true) }
                )
                BigActionButton(
                    emoji = "\uD83C\uDF6C",
                    text = "DESEO",
                    container = PinkFun,
                    modifier = Modifier.weight(1f),
                    onClick = { viewModel.answer(false) }
                )
            }
        } else {
            FeedbackBanner(
                emoji = if (state.lastCorrect) "\u2705" else "\uD83E\uDD14",
                message = if (state.lastCorrect) "Muy bien. ${state.explanation}" else "Casi. ${state.explanation}",
                background = if (state.lastCorrect) GreenLight else PinkLight
            )
            if (state.newBadgeNames.isNotEmpty()) {
                Spacer(modifier = Modifier.height(10.dp))
                FeedbackBanner(
                    emoji = "\uD83C\uDFC5",
                    message = "Nueva insignia: ${state.newBadgeNames.joinToString(", ")}",
                    background = BlueLight
                )
            }
            Spacer(modifier = Modifier.height(16.dp))
            BigActionButton(
                emoji = "\u27A1\uFE0F",
                text = "Siguiente tarjeta",
                container = GreenSave,
                onClick = { viewModel.next() }
            )
        }

        Spacer(modifier = Modifier.height(24.dp))
    }
}
