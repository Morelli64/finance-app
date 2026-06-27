package com.financeapp.data.repository

import com.financeapp.common.model.Id
import com.financeapp.common.model.Result
import com.financeapp.data.local.dao.CategoryDao
import com.financeapp.data.mapper.CategoryMapper
import com.financeapp.domain.model.Category
import com.financeapp.domain.model.CategoryWithChildren
import com.financeapp.domain.repository.CategoryRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

class CategoryRepositoryImpl(
    private val dao: CategoryDao
) : CategoryRepository {

    override suspend fun getById(id: Id<Category>): Result<Category?> {
        return try {
            val entity = dao.getById(id.value)
            Result.success(entity?.let(CategoryMapper::toDomain))
        } catch (e: Exception) {
            Result.failure(com.financeapp.common.model.AppError.database("Failed to get category", e))
        }
    }

    override suspend fun getAll(includeHidden: Boolean): Result<List<Category>> {
        return try {
            val entities = if (includeHidden) {
                dao.observeAllWithHidden().first()
            } else {
                dao.observeAll().first()
            }
            Result.success(entities.map(CategoryMapper::toDomain))
        } catch (e: Exception) {
            Result.failure(com.financeapp.common.model.AppError.database("Failed to get categories", e))
        }
    }

    override fun observeAll(includeHidden: Boolean): Flow<Result<List<Category>>> {
        val flow = if (includeHidden) dao.observeAllWithHidden() else dao.observeAll()
        return flow.map { entities ->
            try {
                Result.success(entities.map(CategoryMapper::toDomain))
            } catch (e: Exception) {
                Result.failure(com.financeapp.common.model.AppError.database("Failed to observe categories", e))
            }
        }
    }

    override suspend fun getTree(includeHidden: Boolean): Result<List<CategoryWithChildren>> {
        return try {
            val entities = if (includeHidden) {
                dao.observeAllWithHidden().first()
            } else {
                dao.observeAll().first()
            }
            val domainCategories = entities.map(CategoryMapper::toDomain)
            Result.success(buildTree(domainCategories))
        } catch (e: Exception) {
            Result.failure(com.financeapp.common.model.AppError.database("Failed to get category tree", e))
        }
    }

    override fun observeTree(includeHidden: Boolean): Flow<Result<List<CategoryWithChildren>>> {
        val flow = if (includeHidden) dao.observeAllWithHidden() else dao.observeAll()
        return flow.map { entities ->
            try {
                val domainCategories = entities.map(CategoryMapper::toDomain)
                Result.success(buildTree(domainCategories))
            } catch (e: Exception) {
                Result.failure(com.financeapp.common.model.AppError.database("Failed to observe category tree", e))
            }
        }
    }

    override suspend fun getByType(type: Category.CategoryType, includeHidden: Boolean): Result<List<Category>> {
        return try {
            val entities = dao.observeByType(type.name).first()
            Result.success(entities.map(CategoryMapper::toDomain))
        } catch (e: Exception) {
            Result.failure(com.financeapp.common.model.AppError.database("Failed to get categories by type", e))
        }
    }

    override suspend fun insert(category: Category): Result<Category> {
        return try {
            val entity = CategoryMapper.toEntity(category)
            dao.insert(entity)
            Result.success(category)
        } catch (e: Exception) {
            Result.failure(com.financeapp.common.model.AppError.database("Failed to insert category", e))
        }
    }

    override suspend fun update(category: Category): Result<Category> {
        return try {
            val entity = CategoryMapper.toEntity(category.copy(updatedAt = System.currentTimeMillis()))
            dao.update(entity)
            Result.success(category)
        } catch (e: Exception) {
            Result.failure(com.financeapp.common.model.AppError.database("Failed to update category", e))
        }
    }

    override suspend fun delete(id: Id<Category>): Result<Unit> {
        return try {
            val childrenCount = dao.getChildrenCount(id.value)
            if (childrenCount > 0) {
                return Result.failure(com.financeapp.common.model.AppError.validation(
                    "Cannot delete category with children",
                    mapOf("id" to listOf("Category has $childrenCount children"))
                ))
            }
            dao.deleteById(id.value)
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(com.financeapp.common.model.AppError.database("Failed to delete category", e))
        }
    }

    override suspend fun getChildren(parentId: Id<Category>): Result<List<Category>> {
        return try {
            val entities = dao.getChildren(parentId.value)
            Result.success(entities.map(CategoryMapper::toDomain))
        } catch (e: Exception) {
            Result.failure(com.financeapp.common.model.AppError.database("Failed to get children", e))
        }
    }

    override suspend fun getDefaultCategories(): Result<List<Category>> {
        return try {
            val entities = dao.getDefaultCategories()
            Result.success(entities.map(CategoryMapper::toDomain))
        } catch (e: Exception) {
            Result.failure(com.financeapp.common.model.AppError.database("Failed to get default categories", e))
        }
    }

    private fun buildTree(categories: List<Category>): List<CategoryWithChildren> {
        val categoryMap = categories.associateBy { it.id }
        val childrenMap = categories
            .filter { it.parentId != null }
            .groupBy { it.parentId!! }

        fun buildNode(category: Category): CategoryWithChildren {
            val children = childrenMap[category.id]?.map { buildNode(it) } ?: emptyList()
            return CategoryWithChildren(category, children)
        }

        return categories
            .filter { it.parentId == null }
            .map { buildNode(it) }
    }
}