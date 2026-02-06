package uz.gita.groovifymusic.di

import uz.gita.groovifymusic.activity.navigation.AppNavigationDispatcher
import uz.gita.groovifymusic.activity.navigation.AppNavigator
import uz.gita.groovifymusic.activity.navigation.NavigationHandler
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@Module
@InstallIn(SingletonComponent::class)
interface NavigationModule {

    @Binds
    fun provideAppNavigator(impl: AppNavigationDispatcher): AppNavigator

    @Binds
    fun navigationHandler(impl: AppNavigationDispatcher): NavigationHandler
}