package com.cdsar.alarmclock.ui.groupdetail;

import androidx.lifecycle.SavedStateHandle;
import com.cdsar.alarmclock.domain.repository.AlarmGroupRepository;
import com.cdsar.alarmclock.domain.usecase.DeleteAlarmGroupUseCase;
import com.cdsar.alarmclock.domain.usecase.ToggleAlarmGroupUseCase;
import com.cdsar.alarmclock.scheduler.AlarmScheduler;
import dagger.internal.DaggerGenerated;
import dagger.internal.Factory;
import dagger.internal.Provider;
import dagger.internal.Providers;
import dagger.internal.QualifierMetadata;
import dagger.internal.ScopeMetadata;
import javax.annotation.processing.Generated;

@ScopeMetadata
@QualifierMetadata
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
public final class GroupDetailViewModel_Factory implements Factory<GroupDetailViewModel> {
  private final Provider<SavedStateHandle> savedStateHandleProvider;

  private final Provider<AlarmGroupRepository> repositoryProvider;

  private final Provider<ToggleAlarmGroupUseCase> toggleAlarmGroupProvider;

  private final Provider<DeleteAlarmGroupUseCase> deleteAlarmGroupProvider;

  private final Provider<AlarmScheduler> schedulerProvider;

  public GroupDetailViewModel_Factory(Provider<SavedStateHandle> savedStateHandleProvider,
      Provider<AlarmGroupRepository> repositoryProvider,
      Provider<ToggleAlarmGroupUseCase> toggleAlarmGroupProvider,
      Provider<DeleteAlarmGroupUseCase> deleteAlarmGroupProvider,
      Provider<AlarmScheduler> schedulerProvider) {
    this.savedStateHandleProvider = savedStateHandleProvider;
    this.repositoryProvider = repositoryProvider;
    this.toggleAlarmGroupProvider = toggleAlarmGroupProvider;
    this.deleteAlarmGroupProvider = deleteAlarmGroupProvider;
    this.schedulerProvider = schedulerProvider;
  }

  @Override
  public GroupDetailViewModel get() {
    return newInstance(savedStateHandleProvider.get(), repositoryProvider.get(), toggleAlarmGroupProvider.get(), deleteAlarmGroupProvider.get(), schedulerProvider.get());
  }

  public static GroupDetailViewModel_Factory create(
      javax.inject.Provider<SavedStateHandle> savedStateHandleProvider,
      javax.inject.Provider<AlarmGroupRepository> repositoryProvider,
      javax.inject.Provider<ToggleAlarmGroupUseCase> toggleAlarmGroupProvider,
      javax.inject.Provider<DeleteAlarmGroupUseCase> deleteAlarmGroupProvider,
      javax.inject.Provider<AlarmScheduler> schedulerProvider) {
    return new GroupDetailViewModel_Factory(Providers.asDaggerProvider(savedStateHandleProvider), Providers.asDaggerProvider(repositoryProvider), Providers.asDaggerProvider(toggleAlarmGroupProvider), Providers.asDaggerProvider(deleteAlarmGroupProvider), Providers.asDaggerProvider(schedulerProvider));
  }

  public static GroupDetailViewModel_Factory create(
      Provider<SavedStateHandle> savedStateHandleProvider,
      Provider<AlarmGroupRepository> repositoryProvider,
      Provider<ToggleAlarmGroupUseCase> toggleAlarmGroupProvider,
      Provider<DeleteAlarmGroupUseCase> deleteAlarmGroupProvider,
      Provider<AlarmScheduler> schedulerProvider) {
    return new GroupDetailViewModel_Factory(savedStateHandleProvider, repositoryProvider, toggleAlarmGroupProvider, deleteAlarmGroupProvider, schedulerProvider);
  }

  public static GroupDetailViewModel newInstance(SavedStateHandle savedStateHandle,
      AlarmGroupRepository repository, ToggleAlarmGroupUseCase toggleAlarmGroup,
      DeleteAlarmGroupUseCase deleteAlarmGroup, AlarmScheduler scheduler) {
    return new GroupDetailViewModel(savedStateHandle, repository, toggleAlarmGroup, deleteAlarmGroup, scheduler);
  }
}
