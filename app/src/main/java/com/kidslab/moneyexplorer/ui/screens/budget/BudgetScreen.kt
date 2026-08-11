package com.kidslab.moneyexplorer.ui.screens.budget

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.kidslab.moneyexplorer.domain.BudgetBucket
import com.kidslab.moneyexplorer.domain.BudgetCalculator
import com.kidslab.moneyexplorer.ui.components.BigActionButton
import com.kidslab.moneyexplorer.ui.components.EducationCapsuleCard
import com.kidslab.moneyexplorer.ui.components.FeedbackBanner
import com.kidslab.moneyexplorer.ui.components.KidProgressBar
import com.kidslab.moneyexplorer.ui.components.ScreenHeader
import com.kidslab.moneyexplorer.ui.components.StepButton
import com.kidslab.moneyexplorer.ui.theme.BlueLight
import com.kidslab.moneyexplorer.ui.theme.BlueShare
import com.kidslab.moneyexplorer.ui.theme.GreenLight
import com.kidslab.moneyexplorer.ui.theme.GreenSave
import com.kidslab.moneyexplorer.ui.theme.OrangeLight
import com.kidslab.moneyexplorer.ui.theme.OrangeSpend
import com.kidslab.moneyexplorer.ui.theme.PinkLight
import com.kidslab.moneyexplorer.ui.theme.PurpleMain
import com.kidslab.moneyexplorer.ui.theme.TextDark
import com.kidslab.moneyexplorer.ui.theme.TextSoft

/** Pantalla 3: Mi presupuesto. Solo botones + y -, nunca hay que escribir numeros. */
@Composable
fun BudgetScreen(viewModel: BudgetViewModel) {
    val state by viewModel.uiState.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp)
    ) {
        ScreenHeader(
            emoji = "\uD83E\uDDE9",
            title = "Mi presupuesto",
            subtitle = "Reparte tus monedas en tres partes"
        )

        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = GreenLight)
        ) {
            Column(modifier = Modifier.padding(18.dp)) {
                Text(
                    text = "Te quedan por repartir",
                    style = MaterialTheme.typography.titleMedium,
                    color = TextDark
                )
                Text(
                    text = "${state.remaining} de ${state.available} monedas",
                    style = MaterialTheme.typography.headlineMedium,
                    color = TextDark
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        BucketRow(
            bucket = BudgetBucket.SAVE,
            value = state.split.save,
            fraction = BudgetCalculator.fraction(state.split, BudgetBucket.SAVE),
            color = GreenSave,
            background = GreenLight,
            canIncrease = state.remaining >= BudgetCalculator.STEP,
            onIncrease = { viewModel.increase(BudgetBucket.SAVE) },
            onDecrease = { viewModel.decrease(BudgetBucket.SAVE) }
        )
        Spacer(modifier = Modifier.height(12.dp))
        BucketRow(
            bucket = BudgetBucket.SPEND,
            value = state.split.spend,
            fraction = BudgetCalculator.fraction(state.split, BudgetBucket.SPEND),
            color = OrangeSpend,
            background = OrangeLight,
            canIncrease = state.remaining >= BudgetCalculator.STEP,
            onIncrease = { viewModel.increase(BudgetBucket.SPEND) },
            onDecrease = { viewModel.decrease(BudgetBucket.SPEND) }
        )
        Spacer(modifier = Modifier.height(12.dp))
        BucketRow(
            bucket = BudgetBucket.SHARE,
            value = state.split.share,
            fraction = BudgetCalculator.fraction(state.split, BudgetBucket.SHARE),
            color = BlueShare,
            background = BlueLight,
            canIncrease = state.remaining >= BudgetCalculator.STEP,
            onIncrease = { viewModel.increase(BudgetBucket.SHARE) },
            onDecrease = { viewModel.decrease(BudgetBucket.SHARE) }
        )

        Spacer(modifier = Modifier.height(20.dp))
        if (state.message != null) {
            FeedbackBanner(
                emoji = if (state.success) "\uD83C\uDF89" else "\u26A0\uFE0F",
                message = state.message ?: "",
                background = if (state.success) GreenLight else PinkLight
            )
            Spacer(modifier = Modifier.height(12.dp))
        }

        BigActionButton(
            emoji = "\u2705",
            text = "Confirmar reparto",
            enabled = state.canApply,
            container = GreenSave,
            onClick = { viewModel.apply() }
        )
        Spacer(modifier = Modifier.height(12.dp))
        BigActionButton(
            emoji = "\uD83E\uDDE0",
            text = "Sugerencia rapida",
            container = PurpleMain,
            onClick = { viewModel.suggest() }
        )

        Spacer(modifier = Modifier.height(20.dp))
        EducationCapsuleCard(capsule = viewModel.capsule)
        Spacer(modifier = Modifier.height(24.dp))
    }
}

@Composable
private fun BucketRow(
    bucket: BudgetBucket,
    value: Int,
    fraction: Float,
    color: Color,
    background: Color,
    canIncrease: Boolean,
    onIncrease: () -> Unit,
    onDecrease: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = background)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(text = bucket.emoji, style = MaterialTheme.typography.headlineMedium)
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                    text = bucket.label,
                    style = MaterialTheme.typography.titleMedium,
                    color = TextDark
                )
            }
            Spacer(modifier = Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                StepButton(
                    symbol = "-",
                    onClick = onDecrease,
                    enabled = value > 0,
                    color = color
                )
                Text(
                    text = "$value",
                    style = MaterialTheme.typography.headlineMedium,
                    color = TextDark
                )
                StepButton(
                    symbol = "+",
                    onClick = onIncrease,
                    enabled = canIncrease,
                    color = color
                )
            }
            Spacer(modifier = Modifier.height(10.dp))
            KidProgressBar(progress = fraction, color = color, height = 12)
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "${(fraction * 100).toInt()}% de tu reparto",
                style = MaterialTheme.typography.bodyMedium,
                color = TextSoft
            )
        }
    }
}
