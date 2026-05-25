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
public final class CreateSingleAlarmUseCase_Factory implements Factory<CreateSingleAlarmUseCase> {
  private final Provider<AlarmGroupRepository> repositoryProvider;

  public CreateSingleAlarmUseCase_Factory(Provider<AlarmGroupRepository> repositoryProvider) {
    this.repositoryProvider = repositoryProvider;
  }

  @Override
  public CreateSingleAlarmUseCase get() {
    return newInstance(repositoryProvider.get());
  }

  public static CreateSingleAlarmUseCase_Factory create(
      javax.inject.Provider<AlarmGroupRepository> repositoryProvider) {
    return new CreateSingleAlarmUseCase_Factory(Providers.asDaggerProvider(repositoryProvider));
  }

  public static CreateSingleAlarmUseCase_Factory create(
      Provider<AlarmGroupRepository> repositoryProvider) {
    return new CreateSingleAlarmUseCase_Factory(repositoryProvider);
  }

  public static CreateSingleAlarmUseCase newInstance(AlarmGroupRepository repository) {
    return new CreateSingleAlarmUseCase(repository);
  }
}
