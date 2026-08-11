package com.kidslab.moneyexplorer

import android.app.Application
import com.kidslab.moneyexplorer.data.local.AppDatabase
import com.kidslab.moneyexplorer.data.repository.MoneyExplorerRepository

/**
 * Contenedor muy sencillo de dependencias.
 * Money Explorer funciona 100% offline: no hay red, ni cuentas, ni servidores.
 */
class MoneyExplorerApplication : Application() {

    val database: AppDatabase by lazy { AppDatabase.getInstance(this) }

    val repository: MoneyExplorerRepository by lazy { MoneyExplorerRepository(database) }
}
