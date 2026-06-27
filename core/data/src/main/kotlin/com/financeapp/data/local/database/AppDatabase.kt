package com.financeapp.data.local.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters as RoomTypeConverters
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.financeapp.data.local.converter.TypeConverters as AppTypeConverters
import com.financeapp.data.local.dao.AccountDao
import com.financeapp.data.local.dao.BudgetDao
import com.financeapp.data.local.dao.CategoryDao
import com.financeapp.data.local.dao.GoalDao
import com.financeapp.data.local.dao.TransactionDao
import com.financeapp.data.local.entity.AccountBalanceHistoryEntity
import com.financeapp.data.local.entity.AccountEntity
import com.financeapp.data.local.entity.BudgetEntity
import com.financeapp.data.local.entity.CategoryEntity
import com.financeapp.data.local.entity.GoalContributionEntity
import com.financeapp.data.local.entity.GoalEntity
import com.financeapp.data.local.entity.ReconciliationEntity
import com.financeapp.data.local.entity.TransactionEntity

@Database(
    entities = [
        TransactionEntity::class,
        CategoryEntity::class,
        AccountEntity::class,
        BudgetEntity::class,
        GoalEntity::class,
        GoalContributionEntity::class,
        AccountBalanceHistoryEntity::class,
        ReconciliationEntity::class,
    ],
    version = 1,
    exportSchema = true
)
@RoomTypeConverters(AppTypeConverters::class)
abstract class AppDatabase : RoomDatabase() {

    abstract fun transactionDao(): TransactionDao
    abstract fun categoryDao(): CategoryDao
    abstract fun accountDao(): AccountDao
    abstract fun budgetDao(): BudgetDao
    abstract fun goalDao(): GoalDao

    companion object {
        const val DATABASE_NAME = "finance_app.db"

        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "finance_app.db"
                )
                    .addMigrations(MIGRATION_1_2)
                    .fallbackToDestructiveMigration()
                    .build()
                INSTANCE = instance
                instance
            }
        }

        private val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(database: SupportSQLiteDatabase) {
                // Future migrations will go here
            }
        }
    }
}