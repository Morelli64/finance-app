package com.financeapp.di

import com.financeapp.data.repository.AccountRepositoryImpl
import com.financeapp.data.repository.BudgetRepositoryImpl
import com.financeapp.data.repository.CategoryRepositoryImpl
import com.financeapp.data.repository.GoalRepositoryImpl
import com.financeapp.data.repository.SettingsRepositoryImpl
import com.financeapp.data.repository.TransactionRepositoryImpl
import com.financeapp.data.local.dao.AccountDao
import com.financeapp.data.local.dao.BudgetDao
import com.financeapp.data.local.dao.CategoryDao
import com.financeapp.data.local.dao.GoalDao
import com.financeapp.data.local.dao.TransactionDao
import com.financeapp.domain.repository.AccountRepository
import com.financeapp.domain.repository.BudgetRepository
import com.financeapp.domain.repository.CategoryRepository
import com.financeapp.domain.repository.GoalRepository
import com.financeapp.domain.repository.SettingsRepository
import com.financeapp.domain.repository.TransactionRepository
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object RepositoryModule {

    @Provides
    @Singleton
    fun provideTransactionRepository(dao: TransactionDao): TransactionRepository {
        return TransactionRepositoryImpl(dao)
    }

    @Provides
    @Singleton
    fun provideAccountRepository(dao: AccountDao): AccountRepository {
        return AccountRepositoryImpl(dao)
    }

    @Provides
    @Singleton
    fun provideCategoryRepository(dao: CategoryDao): CategoryRepository {
        return CategoryRepositoryImpl(dao)
    }

    @Provides
    @Singleton
    fun provideBudgetRepository(dao: BudgetDao): BudgetRepository {
        return BudgetRepositoryImpl(dao)
    }

    @Provides
    @Singleton
    fun provideGoalRepository(dao: GoalDao): GoalRepository {
        return GoalRepositoryImpl(dao)
    }

    @Provides
    @Singleton
    fun provideSettingsRepository(userPreferences: com.financeapp.data.local.UserPreferences): SettingsRepository {
        return SettingsRepositoryImpl(userPreferences)
    }
}
