package com.cdsar.alarmclock.ui.creategroup;

import com.cdsar.alarmclock.domain.repository.AlarmGroupRepository;
import com.cdsar.alarmclock.domain.usecase.CreateSingleAlarmUseCase;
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
public final class CreateSingleAlarmViewModel_Factory implements Factory<CreateSingleAlarmViewModel> {
  private final Provider<CreateSingleAlarmUseCase> createSingleAlarmProvider;

  private final Provider<AlarmGroupRepository> repositoryProvider;

  private final Provider<AlarmScheduler> schedulerProvider;

  public CreateSingleAlarmViewModel_Factory(
      Provider<CreateSingleAlarmUseCase> createSingleAlarmProvider,
      Provider<AlarmGroupRepository> repositoryProvider,
      Provider<AlarmScheduler> schedulerProvider) {
    this.createSingleAlarmProvider = createSingleAlarmProvider;
    this.repositoryProvider = repositoryProvider;
    this.schedulerProvider = schedulerProvider;
  }

  @Override
  public CreateSingleAlarmViewModel get() {
    return newInstance(createSingleAlarmProvider.get(), repositoryProvider.get(), schedulerProvider.get());
  }

  public static CreateSingleAlarmViewModel_Factory create(
      javax.inject.Provider<CreateSingleAlarmUseCase> createSingleAlarmProvider,
      javax.inject.Provider<AlarmGroupRepository> repositoryProvider,
      javax.inject.Provider<AlarmScheduler> schedulerProvider) {
    return new CreateSingleAlarmViewModel_Factory(Providers.asDaggerProvider(createSingleAlarmProvider), Providers.asDaggerProvider(repositoryProvider), Providers.asDaggerProvider(schedulerProvider));
  }

  public static CreateSingleAlarmViewModel_Factory create(
      Provider<CreateSingleAlarmUseCase> createSingleAlarmProvider,
      Provider<AlarmGroupRepository> repositoryProvider,
      Provider<AlarmScheduler> schedulerProvider) {
    return new CreateSingleAlarmViewModel_Factory(createSingleAlarmProvider, repositoryProvider, schedulerProvider);
  }

  public static CreateSingleAlarmViewModel newInstance(CreateSingleAlarmUseCase createSingleAlarm,
      AlarmGroupRepository repository, AlarmScheduler scheduler) {
    return new CreateSingleAlarmViewModel(createSingleAlarm, repository, scheduler);
  }
}
