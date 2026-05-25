package com.cdsar.alarmclock.data

import com.cdsar.alarmclock.domain.repository.AlarmGroupRepository
import com.cdsar.alarmclock.domain.repository.SnoozedAlarmRepository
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
    abstract fun bindAlarmGroupRepository(
        impl: AlarmGroupRepositoryImpl,
    ): AlarmGroupRepository

    @Binds
    @Singleton
    abstract fun bindSnoozedAlarmRepository(
        impl: SnoozedAlarmRepositoryImpl,
    ): SnoozedAlarmRepository
}
