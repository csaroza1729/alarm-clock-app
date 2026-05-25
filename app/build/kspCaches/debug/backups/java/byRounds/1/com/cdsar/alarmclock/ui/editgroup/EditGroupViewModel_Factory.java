package com.cdsar.alarmclock.ui.editgroup;

import androidx.lifecycle.SavedStateHandle;
import com.cdsar.alarmclock.domain.repository.AlarmGroupRepository;
import com.cdsar.alarmclock.domain.usecase.UpdateAlarmGroupUseCase;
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
public final class EditGroupViewModel_Factory implements Factory<EditGroupViewModel> {
  private final Provider<SavedStateHandle> savedStateHandleProvider;

  private final Provider<AlarmGroupRepository> repositoryProvider;

  private final Provider<UpdateAlarmGroupUseCase> updateAlarmGroupProvider;

  private final Provider<AlarmScheduler> schedulerProvider;

  public EditGroupViewModel_Factory(Provider<SavedStateHandle> savedStateHandleProvider,
      Provider<AlarmGroupRepository> repositoryProvider,
      Provider<UpdateAlarmGroupUseCase> updateAlarmGroupProvider,
      Provider<AlarmScheduler> schedulerProvider) {
    this.savedStateHandleProvider = savedStateHandleProvider;
    this.repositoryProvider = repositoryProvider;
    this.updateAlarmGroupProvider = updateAlarmGroupProvider;
    this.schedulerProvider = schedulerProvider;
  }

  @Override
  public EditGroupViewModel get() {
    return newInstance(savedStateHandleProvider.get(), repositoryProvider.get(), updateAlarmGroupProvider.get(), schedulerProvider.get());
  }

  public static EditGroupViewModel_Factory create(
      javax.inject.Provider<SavedStateHandle> savedStateHandleProvider,
      javax.inject.Provider<AlarmGroupRepository> repositoryProvider,
      javax.inject.Provider<UpdateAlarmGroupUseCase> updateAlarmGroupProvider,
      javax.inject.Provider<AlarmScheduler> schedulerProvider) {
    return new EditGroupViewModel_Factory(Providers.asDaggerProvider(savedStateHandleProvider), Providers.asDaggerProvider(repositoryProvider), Providers.asDaggerProvider(updateAlarmGroupProvider), Providers.asDaggerProvider(schedulerProvider));
  }

  public static EditGroupViewModel_Factory create(
      Provider<SavedStateHandle> savedStateHandleProvider,
      Provider<AlarmGroupRepository> repositoryProvider,
      Provider<UpdateAlarmGroupUseCase> updateAlarmGroupProvider,
      Provider<AlarmScheduler> schedulerProvider) {
    return new EditGroupViewModel_Factory(savedStateHandleProvider, repositoryProvider, updateAlarmGroupProvider, schedulerProvider);
  }

  public static EditGroupViewModel newInstance(SavedStateHandle savedStateHandle,
      AlarmGroupRepository repository, UpdateAlarmGroupUseCase updateAlarmGroup,
      AlarmScheduler scheduler) {
    return new EditGroupViewModel(savedStateHandle, repository, updateAlarmGroup, scheduler);
  }
}
