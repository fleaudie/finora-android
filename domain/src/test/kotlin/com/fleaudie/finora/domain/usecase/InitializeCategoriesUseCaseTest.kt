package com.fleaudie.finora.domain.usecase

import com.fleaudie.finora.domain.testing.FakeCategoryRepository
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

class InitializeCategoriesUseCaseTest {
    @Test
    fun `initialization delegates to repository`() =
        runTest {
            val repository = FakeCategoryRepository()
            val useCase = InitializeCategoriesUseCase(repository)

            useCase()

            assertEquals(1, repository.initializationCount)
        }
}
