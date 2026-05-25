package com.cdsar.alarmclock.scheduler;

import com.cdsar.alarmclock.domain.repository.AlarmGroupRepository;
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
public final class BootReceiver_MembersInjector implements MembersInjector<BootReceiver> {
  private final Provider<AlarmGroupRepository> repositoryProvider;

  private final Provider<AlarmScheduler> schedulerProvider;

  public BootReceiver_MembersInjector(Provider<AlarmGroupRepository> repositoryProvider,
      Provider<AlarmScheduler> schedulerProvider) {
    this.repositoryProvider = repositoryProvider;
    this.schedulerProvider = schedulerProvider;
  }

  public static MembersInjector<BootReceiver> create(
      Provider<AlarmGroupRepository> repositoryProvider,
      Provider<AlarmScheduler> schedulerProvider) {
    return new BootReceiver_MembersInjector(repositoryProvider, schedulerProvider);
  }

  public static MembersInjector<BootReceiver> create(
      javax.inject.Provider<AlarmGroupRepository> repositoryProvider,
      javax.inject.Provider<AlarmScheduler> schedulerProvider) {
    return new BootReceiver_MembersInjector(Providers.asDaggerProvider(repositoryProvider), Providers.asDaggerProvider(schedulerProvider));
  }

  @Override
  public void injectMembers(BootReceiver instance) {
    injectRepository(instance, repositoryProvider.get());
    injectScheduler(instance, schedulerProvider.get());
  }

  @InjectedFieldSignature("com.cdsar.alarmclock.scheduler.BootReceiver.repository")
  public static void injectRepository(BootReceiver instance, AlarmGroupRepository repository) {
    instance.repository = repository;
  }

  @InjectedFieldSignature("com.cdsar.alarmclock.scheduler.BootReceiver.scheduler")
  public static void injectScheduler(BootReceiver instance, AlarmScheduler scheduler) {
    instance.scheduler = scheduler;
  }
}
