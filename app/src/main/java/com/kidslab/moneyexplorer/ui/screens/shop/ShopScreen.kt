package com.kidslab.moneyexplorer.ui.screens.shop

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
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
import com.kidslab.moneyexplorer.data.local.entity.ShopItem
import com.kidslab.moneyexplorer.ui.components.EducationCapsuleCard
import com.kidslab.moneyexplorer.ui.components.FeedbackBanner
import com.kidslab.moneyexplorer.ui.components.ScreenHeader
import com.kidslab.moneyexplorer.ui.theme.GreenLight
import com.kidslab.moneyexplorer.ui.theme.GreenSave
import com.kidslab.moneyexplorer.ui.theme.PinkLight
import com.kidslab.moneyexplorer.ui.theme.TextDark
import com.kidslab.moneyexplorer.ui.theme.TextSoft
import com.kidslab.moneyexplorer.ui.theme.YellowLight

/** Pantalla 4: Tienda simulada con 20 productos ficticios. */
@Composable
fun ShopScreen(viewModel: ShopViewModel) {
    val state by viewModel.uiState.collectAsState()
    val feedback by viewModel.feedback.collectAsState()

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 20.dp),
        contentPadding = androidx.compose.foundation.layout.PaddingValues(vertical = 20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            ScreenHeader(
                emoji = "\uD83D\uDED2",
                title = "Tienda ficticia",
                subtitle = "Tienes ${state.available} Monedas Explorer"
            )
        }

        if (feedback != null) {
            item {
                Column {
                    FeedbackBanner(
                        emoji = if (feedback?.success == true) "\uD83D\uDCA1" else "\u26A0\uFE0F",
                        message = feedback?.message ?: "",
                        background = if (feedback?.success == true) YellowLight else PinkLight
                    )
                    val badges = feedback?.badgeNames ?: emptyList()
                    if (badges.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(8.dp))
                        FeedbackBanner(
                            emoji = "\uD83C\uDFC5",
                            message = "Nueva insignia: ${badges.joinToString(", ")}",
                            background = GreenLight
                        )
                    }
                }
            }
        }

        items(state.items, key = { it.id }) { item ->
            ShopRow(
                item = item,
                affordable = item.price <= state.available,
                onBuy = { viewModel.buy(item) }
            )
        }

        item {
            EducationCapsuleCard(capsule = viewModel.capsule)
        }
    }
}

@Composable
private fun ShopRow(
    item: ShopItem,
    affordable: Boolean,
    onBuy: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        )
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(text = item.emoji, style = MaterialTheme.typography.headlineLarge)
            Spacer(modifier = Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = item.name,
                    style = MaterialTheme.typography.titleMedium,
                    color = TextDark
                )
                Text(
                    text = "${item.price} monedas \u00B7 ${item.category}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextSoft
                )
            }
            Button(
                onClick = onBuy,
                enabled = affordable,
                colors = ButtonDefaults.buttonColors(containerColor = GreenSave)
            ) {
                Text(
                    text = if (affordable) "Comprar" else "No llega",
                    style = MaterialTheme.typography.labelLarge
                )
            }
        }
    }
}
