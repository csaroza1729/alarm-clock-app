package com.cdsar.alarmclock.scheduler;

import com.cdsar.alarmclock.NotificationHelper;
import com.cdsar.alarmclock.domain.repository.AlarmGroupRepository;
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
public final class AlarmReceiver_MembersInjector implements MembersInjector<AlarmReceiver> {
  private final Provider<AlarmGroupRepository> repositoryProvider;

  private final Provider<SnoozedAlarmRepository> snoozedAlarmRepositoryProvider;

  private final Provider<NotificationHelper> notificationHelperProvider;

  public AlarmReceiver_MembersInjector(Provider<AlarmGroupRepository> repositoryProvider,
      Provider<SnoozedAlarmRepository> snoozedAlarmRepositoryProvider,
      Provider<NotificationHelper> notificationHelperProvider) {
    this.repositoryProvider = repositoryProvider;
    this.snoozedAlarmRepositoryProvider = snoozedAlarmRepositoryProvider;
    this.notificationHelperProvider = notificationHelperProvider;
  }

  public static MembersInjector<AlarmReceiver> create(
      Provider<AlarmGroupRepository> repositoryProvider,
      Provider<SnoozedAlarmRepository> snoozedAlarmRepositoryProvider,
      Provider<NotificationHelper> notificationHelperProvider) {
    return new AlarmReceiver_MembersInjector(repositoryProvider, snoozedAlarmRepositoryProvider, notificationHelperProvider);
  }

  public static MembersInjector<AlarmReceiver> create(
      javax.inject.Provider<AlarmGroupRepository> repositoryProvider,
      javax.inject.Provider<SnoozedAlarmRepository> snoozedAlarmRepositoryProvider,
      javax.inject.Provider<NotificationHelper> notificationHelperProvider) {
    return new AlarmReceiver_MembersInjector(Providers.asDaggerProvider(repositoryProvider), Providers.asDaggerProvider(snoozedAlarmRepositoryProvider), Providers.asDaggerProvider(notificationHelperProvider));
  }

  @Override
  public void injectMembers(AlarmReceiver instance) {
    injectRepository(instance, repositoryProvider.get());
    injectSnoozedAlarmRepository(instance, snoozedAlarmRepositoryProvider.get());
    injectNotificationHelper(instance, notificationHelperProvider.get());
  }

  @InjectedFieldSignature("com.cdsar.alarmclock.scheduler.AlarmReceiver.repository")
  public static void injectRepository(AlarmReceiver instance, AlarmGroupRepository repository) {
    instance.repository = repository;
  }

  @InjectedFieldSignature("com.cdsar.alarmclock.scheduler.AlarmReceiver.snoozedAlarmRepository")
  public static void injectSnoozedAlarmRepository(AlarmReceiver instance,
      SnoozedAlarmRepository snoozedAlarmRepository) {
    instance.snoozedAlarmRepository = snoozedAlarmRepository;
  }

  @InjectedFieldSignature("com.cdsar.alarmclock.scheduler.AlarmReceiver.notificationHelper")
  public static void injectNotificationHelper(AlarmReceiver instance,
      NotificationHelper notificationHelper) {
    instance.notificationHelper = notificationHelper;
  }
}
