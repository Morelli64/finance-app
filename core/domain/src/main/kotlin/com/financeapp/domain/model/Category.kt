package com.financeapp.domain.model

import com.financeapp.common.model.Id
import kotlinx.serialization.Serializable

@Serializable
data class Category(
    val id: Id<Category> = Id.generate(),
    val name: String,
    val icon: String,
    val color: Int,
    val type: CategoryType,
    val parentId: Id<Category>? = null,
    val isSystem: Boolean = false,
    val isHidden: Boolean = false,
    val sortOrder: Int = 0,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
) {
    enum class CategoryType {
        EXPENSE, INCOME, TRANSFER, BOTH
    }

    val fullName: String
        get() = if (parentId != null) "$name (sub)" else name
}

@Serializable
data class CategoryWithChildren(
    val category: Category,
    val children: List<CategoryWithChildren> = emptyList()
) {
    val allIds: List<Id<Category>>
        get() = listOf(category.id) + children.flatMap { it.allIds }
}