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
public final class DataModule_ProvideSnoozedAlarmDaoFactory implements Factory<SnoozedAlarmDao> {
  private final Provider<AppDatabase> dbProvider;

  public DataModule_ProvideSnoozedAlarmDaoFactory(Provider<AppDatabase> dbProvider) {
    this.dbProvider = dbProvider;
  }

  @Override
  public SnoozedAlarmDao get() {
    return provideSnoozedAlarmDao(dbProvider.get());
  }

  public static DataModule_ProvideSnoozedAlarmDaoFactory create(
      javax.inject.Provider<AppDatabase> dbProvider) {
    return new DataModule_ProvideSnoozedAlarmDaoFactory(Providers.asDaggerProvider(dbProvider));
  }

  public static DataModule_ProvideSnoozedAlarmDaoFactory create(Provider<AppDatabase> dbProvider) {
    return new DataModule_ProvideSnoozedAlarmDaoFactory(dbProvider);
  }

  public static SnoozedAlarmDao provideSnoozedAlarmDao(AppDatabase db) {
    return Preconditions.checkNotNullFromProvides(DataModule.INSTANCE.provideSnoozedAlarmDao(db));
  }
}
