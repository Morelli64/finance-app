package com.financeapp.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.financeapp.data.local.entity.CategoryEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface CategoryDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(categories: List<CategoryEntity>): List<Long>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(category: CategoryEntity): Long

    @Update
    suspend fun update(category: CategoryEntity): Int

    @Query("DELETE FROM categories WHERE id = :id")
    suspend fun deleteById(id: String): Int

    @Query("SELECT * FROM categories WHERE id = :id")
    suspend fun getById(id: String): CategoryEntity?

    @Query("SELECT * FROM categories WHERE isHidden = 0 ORDER BY sortOrder, name")
    fun observeAll(): Flow<List<CategoryEntity>>

    @Query("SELECT * FROM categories ORDER BY sortOrder, name")
    fun observeAllWithHidden(): Flow<List<CategoryEntity>>

    @Query("SELECT * FROM categories WHERE type = :type AND isHidden = 0 ORDER BY sortOrder, name")
    fun observeByType(type: String): Flow<List<CategoryEntity>>

    @Query("SELECT * FROM categories WHERE parentId = :parentId ORDER BY sortOrder, name")
    suspend fun getChildren(parentId: String): List<CategoryEntity>

    @Query("SELECT * FROM categories WHERE parentId IS NULL ORDER BY sortOrder, name")
    suspend fun getRootCategories(): List<CategoryEntity>

    @Query("SELECT * FROM categories WHERE isSystem = 1 ORDER BY sortOrder, name")
    suspend fun getDefaultCategories(): List<CategoryEntity>

    @Query("SELECT COUNT(*) FROM categories WHERE parentId = :parentId")
    suspend fun getChildrenCount(parentId: String): Int
}