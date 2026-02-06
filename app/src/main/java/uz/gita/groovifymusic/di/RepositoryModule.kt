package uz.gita.groovifymusic.di

import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import uz.gita.groovifymusic.data.repositoryimpl.AppRepositoryImpl
import uz.gita.groovifymusic.domain.repository.AppRepository


@Module
@InstallIn(SingletonComponent::class)
interface RepositoryModule {
    @Binds
    fun provideAppRepository(impl: AppRepositoryImpl): AppRepository
}