package com.financeapp.data.mapper

import com.financeapp.common.model.Id
import com.financeapp.data.local.entity.CategoryEntity
import com.financeapp.domain.model.Category

object CategoryMapper {

    fun toDomain(entity: CategoryEntity): Category {
        return Category(
            id = Id.fromString(entity.id),
            name = entity.name,
            icon = entity.icon,
            color = entity.color,
            type = Category.CategoryType.valueOf(entity.type),
            parentId = entity.parentId?.let { Id.fromString(it) },
            isSystem = entity.isSystem,
            isHidden = entity.isHidden,
            sortOrder = entity.sortOrder,
            createdAt = entity.createdAt,
            updatedAt = entity.updatedAt
        )
    }

    fun toEntity(domain: Category): CategoryEntity {
        return CategoryEntity(
            id = domain.id.value,
            name = domain.name,
            icon = domain.icon,
            color = domain.color,
            type = domain.type.name,
            parentId = domain.parentId?.value,
            isSystem = domain.isSystem,
            isHidden = domain.isHidden,
            sortOrder = domain.sortOrder,
            createdAt = domain.createdAt,
            updatedAt = domain.updatedAt
        )
    }
}