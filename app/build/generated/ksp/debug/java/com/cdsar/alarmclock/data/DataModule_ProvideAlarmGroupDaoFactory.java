package com.cdsar.alarmclock.data;

import dagger.internal.DaggerGenerated;
import dagger.internal.Factory;
import dagger.internal.Preconditions;
import dagger.internal.Provider;
import dagger.internal.Providers;
import dagger.internal.QualifierMetadata;
import dagger.internal.ScopeMetadata;
import javax.annotation.processing.Generated;

@ScopeMetadata("javax.inject.Singleton")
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
public final class DataModule_ProvideAlarmGroupDaoFactory implements Factory<AlarmGroupDao> {
  private final Provider<AppDatabase> dbProvider;

  public DataModule_ProvideAlarmGroupDaoFactory(Provider<AppDatabase> dbProvider) {
    this.dbProvider = dbProvider;
  }

  @Override
  public AlarmGroupDao get() {
    return provideAlarmGroupDao(dbProvider.get());
  }

  public static DataModule_ProvideAlarmGroupDaoFactory create(
      javax.inject.Provider<AppDatabase> dbProvider) {
    return new DataModule_ProvideAlarmGroupDaoFactory(Providers.asDaggerProvider(dbProvider));
  }

  public static DataModule_ProvideAlarmGroupDaoFactory create(Provider<AppDatabase> dbProvider) {
    return new DataModule_ProvideAlarmGroupDaoFactory(dbProvider);
  }

  public static AlarmGroupDao provideAlarmGroupDao(AppDatabase db) {
    return Preconditions.checkNotNullFromProvides(DataModule.INSTANCE.provideAlarmGroupDao(db));
  }
}
