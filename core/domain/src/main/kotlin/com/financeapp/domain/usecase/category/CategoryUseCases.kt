package com.financeapp.domain.usecase.category

import com.financeapp.common.model.Id
import com.financeapp.common.model.Result
import com.financeapp.domain.model.Category
import com.financeapp.domain.model.CategoryWithChildren
import com.financeapp.domain.repository.CategoryRepository
import com.financeapp.domain.usecase.FlowUseCase
import com.financeapp.domain.usecase.UseCase
import kotlinx.coroutines.flow.Flow

class GetCategoriesUseCase(
    private val repository: CategoryRepository
) : FlowUseCase<GetCategoriesUseCase.Params, List<Category>>() {
    override operator fun invoke(params: Params): Flow<Result<List<Category>>> {
        return repository.observeAll(params.includeHidden)
    }

    data class Params(val includeHidden: Boolean = false)
}

class GetCategoryTreeUseCase(
    private val repository: CategoryRepository
) : FlowUseCase<GetCategoryTreeUseCase.Params, List<CategoryWithChildren>>() {
    override operator fun invoke(params: Params): Flow<Result<List<CategoryWithChildren>>> {
        return repository.observeTree(params.includeHidden)
    }

    data class Params(val includeHidden: Boolean = false)
}

class GetCategoryUseCase(
    private val repository: CategoryRepository
) : UseCase<Id<Category>, Category?>() {
    override suspend operator fun invoke(id: Id<Category>): Result<Category?> {
        return repository.getById(id)
    }
}

class CreateCategoryUseCase(
    private val repository: CategoryRepository
) : UseCase<Category, Category>() {
    override suspend operator fun invoke(category: Category): Result<Category> {
        return repository.insert(category)
    }
}

class UpdateCategoryUseCase(
    private val repository: CategoryRepository
) : UseCase<Category, Category>() {
    override suspend operator fun invoke(category: Category): Result<Category> {
        return repository.update(category)
    }
}

class DeleteCategoryUseCase(
    private val repository: CategoryRepository
) : UseCase<Id<Category>, Unit>() {
    override suspend operator fun invoke(id: Id<Category>): Result<Unit> {
        return repository.delete(id)
    }
}

class GetDefaultCategoriesUseCase(
    private val repository: CategoryRepository
) : UseCase<UseCase.NoParams, List<Category>>() {
    override suspend operator fun invoke(params: UseCase.NoParams): Result<List<Category>> {
        return repository.getDefaultCategories()
    }
}