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
public final class ToggleSingleAlarmUseCase_Factory implements Factory<ToggleSingleAlarmUseCase> {
  private final Provider<AlarmGroupRepository> repositoryProvider;

  public ToggleSingleAlarmUseCase_Factory(Provider<AlarmGroupRepository> repositoryProvider) {
    this.repositoryProvider = repositoryProvider;
  }

  @Override
  public ToggleSingleAlarmUseCase get() {
    return newInstance(repositoryProvider.get());
  }

  public static ToggleSingleAlarmUseCase_Factory create(
      javax.inject.Provider<AlarmGroupRepository> repositoryProvider) {
    return new ToggleSingleAlarmUseCase_Factory(Providers.asDaggerProvider(repositoryProvider));
  }

  public static ToggleSingleAlarmUseCase_Factory create(
      Provider<AlarmGroupRepository> repositoryProvider) {
    return new ToggleSingleAlarmUseCase_Factory(repositoryProvider);
  }

  public static ToggleSingleAlarmUseCase newInstance(AlarmGroupRepository repository) {
    return new ToggleSingleAlarmUseCase(repository);
  }
}
