package com.coleywilladsen.fishfinderauto.repository

import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {
    @Binds
    @Singleton
    abstract fun bindFishingConditionsRepository(
        implementation: FishingConditionsRepositoryImpl,
    ): FishingConditionsRepository
}
