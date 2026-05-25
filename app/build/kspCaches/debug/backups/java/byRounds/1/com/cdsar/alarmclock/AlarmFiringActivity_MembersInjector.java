package com.cdsar.alarmclock;

import com.cdsar.alarmclock.domain.repository.SnoozedAlarmRepository;
import dagger.MembersInjector;
import dagger.internal.DaggerGenerated;
import dagger.internal.InjectedFieldSignature;
import dagger.internal.Provider;
import dagger.internal.Providers;
import dagger.internal.QualifierMetadata;
import javax.annotation.processing.Generated;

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
public final class AlarmFiringActivity_MembersInjector implements MembersInjector<AlarmFiringActivity> {
  private final Provider<SnoozedAlarmRepository> snoozedAlarmRepositoryProvider;

  public AlarmFiringActivity_MembersInjector(
      Provider<SnoozedAlarmRepository> snoozedAlarmRepositoryProvider) {
    this.snoozedAlarmRepositoryProvider = snoozedAlarmRepositoryProvider;
  }

  public static MembersInjector<AlarmFiringActivity> create(
      Provider<SnoozedAlarmRepository> snoozedAlarmRepositoryProvider) {
    return new AlarmFiringActivity_MembersInjector(snoozedAlarmRepositoryProvider);
  }

  public static MembersInjector<AlarmFiringActivity> create(
      javax.inject.Provider<SnoozedAlarmRepository> snoozedAlarmRepositoryProvider) {
    return new AlarmFiringActivity_MembersInjector(Providers.asDaggerProvider(snoozedAlarmRepositoryProvider));
  }

  @Override
  public void injectMembers(AlarmFiringActivity instance) {
    injectSnoozedAlarmRepository(instance, snoozedAlarmRepositoryProvider.get());
  }

  @InjectedFieldSignature("com.cdsar.alarmclock.AlarmFiringActivity.snoozedAlarmRepository")
  public static void injectSnoozedAlarmRepository(AlarmFiringActivity instance,
      SnoozedAlarmRepository snoozedAlarmRepository) {
    instance.snoozedAlarmRepository = snoozedAlarmRepository;
  }
}
