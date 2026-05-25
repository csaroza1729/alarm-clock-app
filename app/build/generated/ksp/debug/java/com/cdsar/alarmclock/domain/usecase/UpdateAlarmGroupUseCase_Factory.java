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
public final class UpdateAlarmGroupUseCase_Factory implements Factory<UpdateAlarmGroupUseCase> {
  private final Provider<AlarmGroupRepository> repositoryProvider;

  public UpdateAlarmGroupUseCase_Factory(Provider<AlarmGroupRepository> repositoryProvider) {
    this.repositoryProvider = repositoryProvider;
  }

  @Override
  public UpdateAlarmGroupUseCase get() {
    return newInstance(repositoryProvider.get());
  }

  public static UpdateAlarmGroupUseCase_Factory create(
      javax.inject.Provider<AlarmGroupRepository> repositoryProvider) {
    return new UpdateAlarmGroupUseCase_Factory(Providers.asDaggerProvider(repositoryProvider));
  }

  public static UpdateAlarmGroupUseCase_Factory create(
      Provider<AlarmGroupRepository> repositoryProvider) {
    return new UpdateAlarmGroupUseCase_Factory(repositoryProvider);
  }

  public static UpdateAlarmGroupUseCase newInstance(AlarmGroupRepository repository) {
    return new UpdateAlarmGroupUseCase(repository);
  }
}
