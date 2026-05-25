package com.cdsar.alarmclock;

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
public final class AlarmClockApplication_MembersInjector implements MembersInjector<AlarmClockApplication> {
  private final Provider<NotificationHelper> notificationHelperProvider;

  public AlarmClockApplication_MembersInjector(
      Provider<NotificationHelper> notificationHelperProvider) {
    this.notificationHelperProvider = notificationHelperProvider;
  }

  public static MembersInjector<AlarmClockApplication> create(
      Provider<NotificationHelper> notificationHelperProvider) {
    return new AlarmClockApplication_MembersInjector(notificationHelperProvider);
  }

  public static MembersInjector<AlarmClockApplication> create(
      javax.inject.Provider<NotificationHelper> notificationHelperProvider) {
    return new AlarmClockApplication_MembersInjector(Providers.asDaggerProvider(notificationHelperProvider));
  }

  @Override
  public void injectMembers(AlarmClockApplication instance) {
    injectNotificationHelper(instance, notificationHelperProvider.get());
  }

  @InjectedFieldSignature("com.cdsar.alarmclock.AlarmClockApplication.notificationHelper")
  public static void injectNotificationHelper(AlarmClockApplication instance,
      NotificationHelper notificationHelper) {
    instance.notificationHelper = notificationHelper;
  }
}
