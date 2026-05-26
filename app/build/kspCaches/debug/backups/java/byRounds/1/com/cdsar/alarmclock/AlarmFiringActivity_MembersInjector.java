package com.cdsar.alarmclock;

import com.cdsar.alarmclock.data.ThemeRepository;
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

  private final Provider<ThemeRepository> themeRepositoryProvider;

  public AlarmFiringActivity_MembersInjector(
      Provider<SnoozedAlarmRepository> snoozedAlarmRepositoryProvider,
      Provider<ThemeRepository> themeRepositoryProvider) {
    this.snoozedAlarmRepositoryProvider = snoozedAlarmRepositoryProvider;
    this.themeRepositoryProvider = themeRepositoryProvider;
  }

  public static MembersInjector<AlarmFiringActivity> create(
      Provider<SnoozedAlarmRepository> snoozedAlarmRepositoryProvider,
      Provider<ThemeRepository> themeRepositoryProvider) {
    return new AlarmFiringActivity_MembersInjector(snoozedAlarmRepositoryProvider, themeRepositoryProvider);
  }

  public static MembersInjector<AlarmFiringActivity> create(
      javax.inject.Provider<SnoozedAlarmRepository> snoozedAlarmRepositoryProvider,
      javax.inject.Provider<ThemeRepository> themeRepositoryProvider) {
    return new AlarmFiringActivity_MembersInjector(Providers.asDaggerProvider(snoozedAlarmRepositoryProvider), Providers.asDaggerProvider(themeRepositoryProvider));
  }

  @Override
  public void injectMembers(AlarmFiringActivity instance) {
    injectSnoozedAlarmRepository(instance, snoozedAlarmRepositoryProvider.get());
    injectThemeRepository(instance, themeRepositoryProvider.get());
  }

  @InjectedFieldSignature("com.cdsar.alarmclock.AlarmFiringActivity.snoozedAlarmRepository")
  public static void injectSnoozedAlarmRepository(AlarmFiringActivity instance,
      SnoozedAlarmRepository snoozedAlarmRepository) {
    instance.snoozedAlarmRepository = snoozedAlarmRepository;
  }

  @InjectedFieldSignature("com.cdsar.alarmclock.AlarmFiringActivity.themeRepository")
  public static void injectThemeRepository(AlarmFiringActivity instance,
      ThemeRepository themeRepository) {
    instance.themeRepository = themeRepository;
  }
}
