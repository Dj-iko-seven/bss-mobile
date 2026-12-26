package bi.bss.mobile.core.di

import android.content.Context
import bi.bss.mobile.core.network.ApiClient
import bi.bss.mobile.core.network.ApiErrorParser
import bi.bss.mobile.core.network.api.BssApiService
import bi.bss.mobile.core.security.SecureTokenStore
import bi.bss.mobile.core.security.SessionManager
import bi.bss.mobile.core.security.TokenStore
import bi.bss.mobile.data.repository.AuthRepositoryImpl
import bi.bss.mobile.domain.repository.AuthRepository
import bi.bss.mobile.domain.usecase.LoginUseCase
import bi.bss.mobile.domain.usecase.LogoutUseCase
import bi.bss.mobile.domain.usecase.RegisterUseCase
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AppContainer {
    @Provides
    @Singleton
    fun provideTokenStore(@ApplicationContext context: Context): TokenStore =
        SecureTokenStore(context)

    @Provides
    @Singleton
    fun provideSessionManager(
        @ApplicationContext context: Context,
        tokenStore: TokenStore
    ): SessionManager = SessionManager(context, tokenStore)

    @Provides
    @Singleton
    fun provideApiClient(tokenStore: TokenStore, sessionManager: SessionManager): ApiClient =
        ApiClient(tokenStore, onUnauthorized = { sessionManager.signOut() })

    @Provides
    @Singleton
    fun provideApiService(client: ApiClient): BssApiService = BssApiService(client)

    @Provides
    @Singleton
    fun provideApiErrorParser(client: ApiClient): ApiErrorParser = client.errorParser

    @Provides
    @Singleton
    fun provideAuthRepository(
        api: BssApiService,
        tokenStore: TokenStore,
        client: ApiClient
    ): AuthRepository = AuthRepositoryImpl(api, tokenStore, client.errorParser)

    @Provides
    fun provideLoginUseCase(repository: AuthRepository) = LoginUseCase(repository)

    @Provides
    fun provideRegisterUseCase(repository: AuthRepository) = RegisterUseCase(repository)

    @Provides
    fun provideLogoutUseCase(repository: AuthRepository) = LogoutUseCase(repository)
}
