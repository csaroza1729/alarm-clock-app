package com.cdsar.alarmclock.data;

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
public final class AlarmGroupRepositoryImpl_Factory implements Factory<AlarmGroupRepositoryImpl> {
  private final Provider<AlarmGroupDao> daoProvider;

  public AlarmGroupRepositoryImpl_Factory(Provider<AlarmGroupDao> daoProvider) {
    this.daoProvider = daoProvider;
  }

  @Override
  public AlarmGroupRepositoryImpl get() {
    return newInstance(daoProvider.get());
  }

  public static AlarmGroupRepositoryImpl_Factory create(
      javax.inject.Provider<AlarmGroupDao> daoProvider) {
    return new AlarmGroupRepositoryImpl_Factory(Providers.asDaggerProvider(daoProvider));
  }

  public static AlarmGroupRepositoryImpl_Factory create(Provider<AlarmGroupDao> daoProvider) {
    return new AlarmGroupRepositoryImpl_Factory(daoProvider);
  }

  public static AlarmGroupRepositoryImpl newInstance(AlarmGroupDao dao) {
    return new AlarmGroupRepositoryImpl(dao);
  }
}
