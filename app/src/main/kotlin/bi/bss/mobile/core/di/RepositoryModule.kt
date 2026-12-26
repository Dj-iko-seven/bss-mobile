package bi.bss.mobile.core.di

import bi.bss.mobile.core.network.ApiErrorParser
import bi.bss.mobile.core.network.api.BssApiService
import bi.bss.mobile.feature.account.AccountRepository
import bi.bss.mobile.feature.account.RealAccountRepository
import bi.bss.mobile.feature.business.BusinessAccountRepository
import bi.bss.mobile.feature.business.RealBusinessAccountRepository
import bi.bss.mobile.feature.cms.CmsRepository
import bi.bss.mobile.feature.cms.RealCmsRepository
import bi.bss.mobile.feature.map.MapRepository
import bi.bss.mobile.feature.map.RealMapRepository
import bi.bss.mobile.feature.market.MarketRepository
import bi.bss.mobile.feature.market.RealMarketRepository
import bi.bss.mobile.feature.notifications.NotificationsRepository
import bi.bss.mobile.feature.notifications.RealNotificationsRepository
import bi.bss.mobile.feature.opportunities.OpportunitiesRepository
import bi.bss.mobile.feature.opportunities.RealOpportunitiesRepository
import bi.bss.mobile.feature.publicservices.PublicServicesRepository
import bi.bss.mobile.feature.publicservices.RealPublicServicesRepository
import bi.bss.mobile.feature.publicadmin.PublicAdminRepository
import bi.bss.mobile.feature.publicadmin.RealPublicAdminRepository
import bi.bss.mobile.feature.subscriptions.RealSubscriptionsRepository
import bi.bss.mobile.feature.subscriptions.SubscriptionsRepository
import bi.bss.mobile.feature.support.RealSupportRepository
import bi.bss.mobile.feature.support.SupportRepository
import bi.bss.mobile.feature.superadmin.AdminRepository
import bi.bss.mobile.feature.superadmin.RealAdminRepository
import bi.bss.mobile.feature.tenders.RealTendersRepository
import bi.bss.mobile.feature.tenders.TendersRepository
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object RepositoryModule {
    @Provides @Singleton
    fun provideAccountRepository(api: BssApiService, errors: ApiErrorParser): AccountRepository =
        RealAccountRepository(api, errors)

    @Provides @Singleton
    fun provideBusinessAccountRepository(api: BssApiService, errors: ApiErrorParser): BusinessAccountRepository =
        RealBusinessAccountRepository(api, errors)

    @Provides @Singleton
    fun provideCmsRepository(api: BssApiService, errors: ApiErrorParser): CmsRepository =
        RealCmsRepository(api, errors)

    @Provides @Singleton
    fun providePublicAdminRepository(api: BssApiService, errors: ApiErrorParser): PublicAdminRepository =
        RealPublicAdminRepository(api, errors)

    @Provides @Singleton
    fun providePublicServicesRepository(api: BssApiService, errors: ApiErrorParser): PublicServicesRepository =
        RealPublicServicesRepository(api, errors)

    @Provides @Singleton
    fun provideMarketRepository(api: BssApiService, errors: ApiErrorParser): MarketRepository =
        RealMarketRepository(api, errors)

    @Provides @Singleton
    fun provideOpportunitiesRepository(api: BssApiService, errors: ApiErrorParser): OpportunitiesRepository =
        RealOpportunitiesRepository(api, errors)

    @Provides @Singleton
    fun provideNotificationsRepository(api: BssApiService, errors: ApiErrorParser): NotificationsRepository =
        RealNotificationsRepository(api, errors)

    @Provides @Singleton
    fun provideSupportRepository(api: BssApiService, errors: ApiErrorParser): SupportRepository =
        RealSupportRepository(api, errors)

    @Provides @Singleton
    fun provideSubscriptionsRepository(api: BssApiService, errors: ApiErrorParser): SubscriptionsRepository =
        RealSubscriptionsRepository(api, errors)

    @Provides @Singleton
    fun provideTendersRepository(api: BssApiService, errors: ApiErrorParser): TendersRepository =
        RealTendersRepository(api, errors)

    @Provides @Singleton
    fun provideAdminRepository(api: BssApiService, errors: ApiErrorParser): AdminRepository =
        RealAdminRepository(api, errors)

    @Provides @Singleton
    fun provideMapRepository(api: BssApiService, errors: ApiErrorParser): MapRepository =
        RealMapRepository(api, errors)
}
