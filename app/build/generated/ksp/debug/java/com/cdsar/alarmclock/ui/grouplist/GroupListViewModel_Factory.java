package com.cdsar.alarmclock.ui.grouplist;

import android.content.Context;
import com.cdsar.alarmclock.domain.repository.AlarmGroupRepository;
import com.cdsar.alarmclock.domain.repository.SnoozedAlarmRepository;
import com.cdsar.alarmclock.domain.usecase.DeleteAlarmGroupUseCase;
import com.cdsar.alarmclock.domain.usecase.ToggleAlarmGroupUseCase;
import com.cdsar.alarmclock.domain.usecase.ToggleSingleAlarmUseCase;
import com.cdsar.alarmclock.scheduler.AlarmScheduler;
import dagger.internal.DaggerGenerated;
import dagger.internal.Factory;
import dagger.internal.Provider;
import dagger.internal.Providers;
import dagger.internal.QualifierMetadata;
import dagger.internal.ScopeMetadata;
import javax.annotation.processing.Generated;

@ScopeMetadata
@QualifierMetadata("dagger.hilt.android.qualifiers.ApplicationContext")
@DaggerGenerated
@Generated(
    value = "dagger.internal.codegen.ComponentProcessor",
    comments = "https://dagger.dev"
)
@SuppressWarnings({
    "unchecked",
    "rawtypes",
    "KotlinInternal",
    "KotlinInternalInJava",
    "cast",
    "deprecation",
    "nullness:initialization.field.uninitialized"
})
public final class GroupListViewModel_Factory implements Factory<GroupListViewModel> {
  private final Provider<Context> contextProvider;

  private final Provider<AlarmGroupRepository> repositoryProvider;

  private final Provider<SnoozedAlarmRepository> snoozedAlarmRepositoryProvider;

  private final Provider<ToggleAlarmGroupUseCase> toggleAlarmGroupProvider;

  private final Provider<ToggleSingleAlarmUseCase> toggleSingleAlarmProvider;

  private final Provider<DeleteAlarmGroupUseCase> deleteAlarmGroupProvider;

  private final Provider<AlarmScheduler> schedulerProvider;

  public GroupListViewModel_Factory(Provider<Context> contextProvider,
      Provider<AlarmGroupRepository> repositoryProvider,
      Provider<SnoozedAlarmRepository> snoozedAlarmRepositoryProvider,
      Provider<ToggleAlarmGroupUseCase> toggleAlarmGroupProvider,
      Provider<ToggleSingleAlarmUseCase> toggleSingleAlarmProvider,
      Provider<DeleteAlarmGroupUseCase> deleteAlarmGroupProvider,
      Provider<AlarmScheduler> schedulerProvider) {
    this.contextProvider = contextProvider;
    this.repositoryProvider = repositoryProvider;
    this.snoozedAlarmRepositoryProvider = snoozedAlarmRepositoryProvider;
    this.toggleAlarmGroupProvider = toggleAlarmGroupProvider;
    this.toggleSingleAlarmProvider = toggleSingleAlarmProvider;
    this.deleteAlarmGroupProvider = deleteAlarmGroupProvider;
    this.schedulerProvider = schedulerProvider;
  }

  @Override
  public GroupListViewModel get() {
    return newInstance(contextProvider.get(), repositoryProvider.get(), snoozedAlarmRepositoryProvider.get(), toggleAlarmGroupProvider.get(), toggleSingleAlarmProvider.get(), deleteAlarmGroupProvider.get(), schedulerProvider.get());
  }

  public static GroupListViewModel_Factory create(javax.inject.Provider<Context> contextProvider,
      javax.inject.Provider<AlarmGroupRepository> repositoryProvider,
      javax.inject.Provider<SnoozedAlarmRepository> snoozedAlarmRepositoryProvider,
      javax.inject.Provider<ToggleAlarmGroupUseCase> toggleAlarmGroupProvider,
      javax.inject.Provider<ToggleSingleAlarmUseCase> toggleSingleAlarmProvider,
      javax.inject.Provider<DeleteAlarmGroupUseCase> deleteAlarmGroupProvider,
      javax.inject.Provider<AlarmScheduler> schedulerProvider) {
    return new GroupListViewModel_Factory(Providers.asDaggerProvider(contextProvider), Providers.asDaggerProvider(repositoryProvider), Providers.asDaggerProvider(snoozedAlarmRepositoryProvider), Providers.asDaggerProvider(toggleAlarmGroupProvider), Providers.asDaggerProvider(toggleSingleAlarmProvider), Providers.asDaggerProvider(deleteAlarmGroupProvider), Providers.asDaggerProvider(schedulerProvider));
  }

  public static GroupListViewModel_Factory create(Provider<Context> contextProvider,
      Provider<AlarmGroupRepository> repositoryProvider,
      Provider<SnoozedAlarmRepository> snoozedAlarmRepositoryProvider,
      Provider<ToggleAlarmGroupUseCase> toggleAlarmGroupProvider,
      Provider<ToggleSingleAlarmUseCase> toggleSingleAlarmProvider,
      Provider<DeleteAlarmGroupUseCase> deleteAlarmGroupProvider,
      Provider<AlarmScheduler> schedulerProvider) {
    return new GroupListViewModel_Factory(contextProvider, repositoryProvider, snoozedAlarmRepositoryProvider, toggleAlarmGroupProvider, toggleSingleAlarmProvider, deleteAlarmGroupProvider, schedulerProvider);
  }

  public static GroupListViewModel newInstance(Context context, AlarmGroupRepository repository,
      SnoozedAlarmRepository snoozedAlarmRepository, ToggleAlarmGroupUseCase toggleAlarmGroup,
      ToggleSingleAlarmUseCase toggleSingleAlarm, DeleteAlarmGroupUseCase deleteAlarmGroup,
      AlarmScheduler scheduler) {
    return new GroupListViewModel(context, repository, snoozedAlarmRepository, toggleAlarmGroup, toggleSingleAlarm, deleteAlarmGroup, scheduler);
  }
}
