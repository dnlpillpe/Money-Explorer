package com.kidslab.moneyexplorer.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import androidx.sqlite.db.SupportSQLiteDatabase
import com.kidslab.moneyexplorer.data.local.dao.BadgeDao
import com.kidslab.moneyexplorer.data.local.dao.BudgetDao
import com.kidslab.moneyexplorer.data.local.dao.QuizDao
import com.kidslab.moneyexplorer.data.local.dao.SavingsGoalDao
import com.kidslab.moneyexplorer.data.local.dao.ShopItemDao
import com.kidslab.moneyexplorer.data.local.dao.TransactionDao
import com.kidslab.moneyexplorer.data.local.dao.UserProfileDao
import com.kidslab.moneyexplorer.data.local.dao.WalletDao
import com.kidslab.moneyexplorer.data.local.entity.Badge
import com.kidslab.moneyexplorer.data.local.entity.Budget
import com.kidslab.moneyexplorer.data.local.entity.GoalContribution
import com.kidslab.moneyexplorer.data.local.entity.QuizAttempt
import com.kidslab.moneyexplorer.data.local.entity.QuizQuestion
import com.kidslab.moneyexplorer.data.local.entity.SavingsGoal
import com.kidslab.moneyexplorer.data.local.entity.ShopItem
import com.kidslab.moneyexplorer.data.local.entity.Transaction
import com.kidslab.moneyexplorer.data.local.entity.UserBadge
import com.kidslab.moneyexplorer.data.local.entity.UserProfile
import com.kidslab.moneyexplorer.data.local.entity.Wallet

@Database(
    entities = [
        UserProfile::class,
        Wallet::class,
        Transaction::class,
        SavingsGoal::class,
        GoalContribution::class,
        Budget::class,
        QuizQuestion::class,
        QuizAttempt::class,
        Badge::class,
        UserBadge::class,
        ShopItem::class
    ],
    version = 1,
    exportSchema = false
)
@TypeConverters(Converters::class)
abstract class AppDatabase : RoomDatabase() {

    abstract fun userProfileDao(): UserProfileDao
    abstract fun walletDao(): WalletDao
    abstract fun transactionDao(): TransactionDao
    abstract fun savingsGoalDao(): SavingsGoalDao
    abstract fun budgetDao(): BudgetDao
    abstract fun quizDao(): QuizDao
    abstract fun badgeDao(): BadgeDao
    abstract fun shopItemDao(): ShopItemDao

    companion object {
        const val DATABASE_NAME = "money_explorer.db"

        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    DATABASE_NAME
                )
                    .addCallback(seedCallback())
                    .fallbackToDestructiveMigration()
                    .build()
                INSTANCE = instance
                instance
            }
        }

        /** Callback que carga los datos semilla la primera vez que se crea la base de datos. */
        fun seedCallback(): RoomDatabase.Callback = object : RoomDatabase.Callback() {
            override fun onCreate(db: SupportSQLiteDatabase) {
                super.onCreate(db)
                SeedData.seed(db, System.currentTimeMillis())
            }
        }
    }
}
