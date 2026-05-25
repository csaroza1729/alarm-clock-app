package com.cdsar.alarmclock.domain.usecase;

import com.cdsar.alarmclock.domain.repository.AlarmGroupRepository;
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
public final class ToggleAlarmGroupUseCase_Factory implements Factory<ToggleAlarmGroupUseCase> {
  private final Provider<AlarmGroupRepository> repositoryProvider;

  public ToggleAlarmGroupUseCase_Factory(Provider<AlarmGroupRepository> repositoryProvider) {
    this.repositoryProvider = repositoryProvider;
  }

  @Override
  public ToggleAlarmGroupUseCase get() {
    return newInstance(repositoryProvider.get());
  }

  public static ToggleAlarmGroupUseCase_Factory create(
      javax.inject.Provider<AlarmGroupRepository> repositoryProvider) {
    return new ToggleAlarmGroupUseCase_Factory(Providers.asDaggerProvider(repositoryProvider));
  }

  public static ToggleAlarmGroupUseCase_Factory create(
      Provider<AlarmGroupRepository> repositoryProvider) {
    return new ToggleAlarmGroupUseCase_Factory(repositoryProvider);
  }

  public static ToggleAlarmGroupUseCase newInstance(AlarmGroupRepository repository) {
    return new ToggleAlarmGroupUseCase(repository);
  }
}
