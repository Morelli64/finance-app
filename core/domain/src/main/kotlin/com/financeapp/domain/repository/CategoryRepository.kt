package com.financeapp.domain.repository

import com.financeapp.common.model.Id
import com.financeapp.common.model.Result
import com.financeapp.domain.model.Category
import com.financeapp.domain.model.CategoryWithChildren
import kotlinx.coroutines.flow.Flow

interface CategoryRepository {
    suspend fun getById(id: Id<Category>): Result<Category?>
    suspend fun getAll(includeHidden: Boolean = false): Result<List<Category>>
    fun observeAll(includeHidden: Boolean = false): Flow<Result<List<Category>>>
    suspend fun getTree(includeHidden: Boolean = false): Result<List<CategoryWithChildren>>
    fun observeTree(includeHidden: Boolean = false): Flow<Result<List<CategoryWithChildren>>>
    suspend fun getByType(type: Category.CategoryType, includeHidden: Boolean = false): Result<List<Category>>
    suspend fun insert(category: Category): Result<Category>
    suspend fun update(category: Category): Result<Category>
    suspend fun delete(id: Id<Category>): Result<Unit>
    suspend fun getChildren(parentId: Id<Category>): Result<List<Category>>
    suspend fun getDefaultCategories(): Result<List<Category>>
}