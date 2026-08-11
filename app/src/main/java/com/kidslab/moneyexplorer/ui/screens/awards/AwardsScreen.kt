package com.kidslab.moneyexplorer.ui.screens.awards

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.kidslab.moneyexplorer.ui.components.KidProgressBar
import com.kidslab.moneyexplorer.ui.components.ScreenHeader
import com.kidslab.moneyexplorer.ui.theme.GreenLight
import com.kidslab.moneyexplorer.ui.theme.PurpleLight
import com.kidslab.moneyexplorer.ui.theme.TextDark
import com.kidslab.moneyexplorer.ui.theme.TextSoft
import com.kidslab.moneyexplorer.ui.theme.YellowCoin
import com.kidslab.moneyexplorer.ui.theme.YellowLight

@Composable
fun AwardsScreen(viewModel: AwardsViewModel) {
    val state by viewModel.uiState.collectAsState()

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 20.dp),
        contentPadding = PaddingValues(vertical = 20.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            ScreenHeader(
                emoji = "\uD83C\uDFC5",
                title = "Mis premios",
                subtitle = "Insignias conseguidas: ${state.earnedCount} de ${state.badges.size}"
            )
        }

        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = YellowLight)
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Text(
                        text = "Nivel ${state.level}",
                        style = MaterialTheme.typography.headlineMedium,
                        color = TextDark
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    KidProgressBar(progress = state.levelProgress, color = YellowCoin)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "${state.experience} puntos \u00B7 te faltan ${state.experienceToNext} para el nivel ${state.level + 1}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextSoft
                    )
                }
            }
        }

        items(state.badges, key = { it.badge.id }) { badgeUi ->
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = if (badgeUi.earned) GreenLight else PurpleLight
                )
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (badgeUi.earned) badgeUi.badge.emoji else "\uD83D\uDD12",
                        style = MaterialTheme.typography.headlineLarge
                    )
                    Spacer(modifier = Modifier.width(14.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = badgeUi.badge.name,
                            style = MaterialTheme.typography.titleMedium,
                            color = TextDark
                        )
                        Text(
                            text = badgeUi.badge.description,
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextSoft
                        )
                    }
                }
            }
        }
    }
}
