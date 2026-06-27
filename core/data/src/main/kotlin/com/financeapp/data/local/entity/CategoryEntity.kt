package com.financeapp.data.local.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import com.financeapp.domain.model.Category
import kotlinx.serialization.Serializable

@Entity(
    tableName = "categories",
    indices = [
        Index(value = ["parentId"]),
        Index(value = ["type"]),
        Index(value = ["isSystem"]),
        Index(value = ["sortOrder"]),
    ]
)
@Serializable
data class CategoryEntity(
    @PrimaryKey
    val id: String,
    val name: String,
    val icon: String,
    val color: Int,
    val type: String,
    val parentId: String? = null,
    val isSystem: Boolean = false,
    val isHidden: Boolean = false,
    val sortOrder: Int = 0,
    val createdAt: Long,
    val updatedAt: Long
) {
    companion object {
        fun fromDomain(category: Category): CategoryEntity {
            return CategoryEntity(
                id = category.id.value,
                name = category.name,
                icon = category.icon,
                color = category.color,
                type = category.type.name,
                parentId = category.parentId?.value,
                isSystem = category.isSystem,
                isHidden = category.isHidden,
                sortOrder = category.sortOrder,
                createdAt = category.createdAt,
                updatedAt = category.updatedAt
            )
        }
    }

    fun toDomain(): Category {
        return Category(
            id = com.financeapp.common.model.Id.fromString(id),
            name = name,
            icon = icon,
            color = color,
            type = Category.CategoryType.valueOf(type),
            parentId = parentId?.let { com.financeapp.common.model.Id.fromString(it) },
            isSystem = isSystem,
            isHidden = isHidden,
            sortOrder = sortOrder,
            createdAt = createdAt,
            updatedAt = updatedAt
        )
    }
}