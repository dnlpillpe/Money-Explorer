package com.kidslab.moneyexplorer.ui.screens.history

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
import com.kidslab.moneyexplorer.data.local.entity.Transaction
import com.kidslab.moneyexplorer.data.local.entity.TransactionType
import com.kidslab.moneyexplorer.ui.components.EducationCapsuleCard
import com.kidslab.moneyexplorer.ui.components.EmptyState
import com.kidslab.moneyexplorer.ui.components.ScreenHeader
import com.kidslab.moneyexplorer.ui.components.StatTile
import com.kidslab.moneyexplorer.ui.theme.BlueLight
import com.kidslab.moneyexplorer.ui.theme.GreenLight
import com.kidslab.moneyexplorer.ui.theme.GreenSave
import com.kidslab.moneyexplorer.ui.theme.OrangeLight
import com.kidslab.moneyexplorer.ui.theme.OrangeSpend
import com.kidslab.moneyexplorer.ui.theme.PurpleMain
import com.kidslab.moneyexplorer.ui.theme.TextDark
import com.kidslab.moneyexplorer.ui.theme.TextSoft
import com.kidslab.moneyexplorer.ui.theme.YellowLight
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun HistoryScreen(viewModel: HistoryViewModel) {
    val state by viewModel.uiState.collectAsState()
    val formatter = SimpleDateFormat("dd/MM HH:mm", Locale.getDefault())

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 20.dp),
        contentPadding = PaddingValues(vertical = 20.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            ScreenHeader(
                emoji = "\uD83D\uDCDC",
                title = "Mi historial",
                subtitle = "Todo lo que ha pasado con tus monedas"
            )
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                StatTile(
                    emoji = "\uD83D\uDCB0",
                    label = "Ganado",
                    value = state.summary.earned.toString(),
                    background = YellowLight,
                    modifier = Modifier.weight(1f)
                )
                StatTile(
                    emoji = "\uD83D\uDED2",
                    label = "Gastado",
                    value = state.summary.spent.toString(),
                    background = OrangeLight,
                    modifier = Modifier.weight(1f)
                )
                StatTile(
                    emoji = "\uD83D\uDC37",
                    label = "Ahorrado",
                    value = state.summary.saved.toString(),
                    background = GreenLight,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        item {
            Text(
                text = "Resumen de los ultimos 7 dias",
                style = MaterialTheme.typography.bodyMedium,
                color = TextSoft
            )
        }

        if (state.transactions.isEmpty()) {
            item {
                EmptyState(emoji = "\uD83D\uDD0D", message = "Todavia no hay movimientos")
            }
        }

        items(state.transactions, key = { it.id }) { transaction ->
            TransactionRow(
                transaction = transaction,
                dateLabel = formatter.format(Date(transaction.createdAt))
            )
        }

        item {
            EducationCapsuleCard(capsule = viewModel.capsule)
        }
    }
}

@Composable
private fun TransactionRow(transaction: Transaction, dateLabel: String) {
    val background = when (transaction.type) {
        TransactionType.INCOME -> YellowLight
        TransactionType.PURCHASE -> OrangeLight
        TransactionType.SAVING -> GreenLight
        TransactionType.WITHDRAWAL -> BlueLight
        TransactionType.SHARE -> BlueLight
    }
    val sign = when (transaction.type) {
        TransactionType.INCOME -> "+"
        TransactionType.WITHDRAWAL -> "+"
        else -> "-"
    }
    val amountColor = when (transaction.type) {
        TransactionType.INCOME -> GreenSave
        TransactionType.WITHDRAWAL -> PurpleMain
        else -> OrangeSpend
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = background)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(text = transaction.emoji, style = MaterialTheme.typography.headlineMedium)
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = transaction.description,
                    style = MaterialTheme.typography.titleMedium,
                    color = TextDark
                )
                Text(
                    text = "${transaction.type.label} \u00B7 $dateLabel",
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextSoft
                )
            }
            Text(
                text = "$sign${transaction.amount}",
                style = MaterialTheme.typography.titleLarge,
                color = amountColor
            )
        }
    }
}
