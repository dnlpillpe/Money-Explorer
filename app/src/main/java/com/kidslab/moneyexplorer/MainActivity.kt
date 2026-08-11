package com.kidslab.moneyexplorer

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import com.kidslab.moneyexplorer.ui.navigation.MoneyExplorerApp
import com.kidslab.moneyexplorer.ui.theme.MoneyExplorerTheme

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val repository = (application as MoneyExplorerApplication).repository
        setContent {
            MoneyExplorerTheme {
                MoneyExplorerApp(repository = repository)
            }
        }
    }
}
