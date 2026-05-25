package com.cdsar.alarmclock.ui.creategroup;

import com.cdsar.alarmclock.domain.repository.AlarmGroupRepository;
import com.cdsar.alarmclock.domain.usecase.CreateAlarmGroupUseCase;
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
public final class CreateGroupViewModel_Factory implements Factory<CreateGroupViewModel> {
  private final Provider<CreateAlarmGroupUseCase> createAlarmGroupProvider;

  private final Provider<AlarmGroupRepository> repositoryProvider;

  private final Provider<AlarmScheduler> schedulerProvider;

  public CreateGroupViewModel_Factory(Provider<CreateAlarmGroupUseCase> createAlarmGroupProvider,
      Provider<AlarmGroupRepository> repositoryProvider,
      Provider<AlarmScheduler> schedulerProvider) {
    this.createAlarmGroupProvider = createAlarmGroupProvider;
    this.repositoryProvider = repositoryProvider;
    this.schedulerProvider = schedulerProvider;
  }

  @Override
  public CreateGroupViewModel get() {
    return newInstance(createAlarmGroupProvider.get(), repositoryProvider.get(), schedulerProvider.get());
  }

  public static CreateGroupViewModel_Factory create(
      javax.inject.Provider<CreateAlarmGroupUseCase> createAlarmGroupProvider,
      javax.inject.Provider<AlarmGroupRepository> repositoryProvider,
      javax.inject.Provider<AlarmScheduler> schedulerProvider) {
    return new CreateGroupViewModel_Factory(Providers.asDaggerProvider(createAlarmGroupProvider), Providers.asDaggerProvider(repositoryProvider), Providers.asDaggerProvider(schedulerProvider));
  }

  public static CreateGroupViewModel_Factory create(
      Provider<CreateAlarmGroupUseCase> createAlarmGroupProvider,
      Provider<AlarmGroupRepository> repositoryProvider,
      Provider<AlarmScheduler> schedulerProvider) {
    return new CreateGroupViewModel_Factory(createAlarmGroupProvider, repositoryProvider, schedulerProvider);
  }

  public static CreateGroupViewModel newInstance(CreateAlarmGroupUseCase createAlarmGroup,
      AlarmGroupRepository repository, AlarmScheduler scheduler) {
    return new CreateGroupViewModel(createAlarmGroup, repository, scheduler);
  }
}
