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
public final class SnoozedAlarmRepositoryImpl_Factory implements Factory<SnoozedAlarmRepositoryImpl> {
  private final Provider<SnoozedAlarmDao> daoProvider;

  public SnoozedAlarmRepositoryImpl_Factory(Provider<SnoozedAlarmDao> daoProvider) {
    this.daoProvider = daoProvider;
  }

  @Override
  public SnoozedAlarmRepositoryImpl get() {
    return newInstance(daoProvider.get());
  }

  public static SnoozedAlarmRepositoryImpl_Factory create(
      javax.inject.Provider<SnoozedAlarmDao> daoProvider) {
    return new SnoozedAlarmRepositoryImpl_Factory(Providers.asDaggerProvider(daoProvider));
  }

  public static SnoozedAlarmRepositoryImpl_Factory create(Provider<SnoozedAlarmDao> daoProvider) {
    return new SnoozedAlarmRepositoryImpl_Factory(daoProvider);
  }

  public static SnoozedAlarmRepositoryImpl newInstance(SnoozedAlarmDao dao) {
    return new SnoozedAlarmRepositoryImpl(dao);
  }
}
