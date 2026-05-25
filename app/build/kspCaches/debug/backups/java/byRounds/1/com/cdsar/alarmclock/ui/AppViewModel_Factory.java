package com.cdsar.alarmclock.ui;

import com.cdsar.alarmclock.OnboardingStore;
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
public final class AppViewModel_Factory implements Factory<AppViewModel> {
  private final Provider<OnboardingStore> onboardingStoreProvider;

  public AppViewModel_Factory(Provider<OnboardingStore> onboardingStoreProvider) {
    this.onboardingStoreProvider = onboardingStoreProvider;
  }

  @Override
  public AppViewModel get() {
    return newInstance(onboardingStoreProvider.get());
  }

  public static AppViewModel_Factory create(
      javax.inject.Provider<OnboardingStore> onboardingStoreProvider) {
    return new AppViewModel_Factory(Providers.asDaggerProvider(onboardingStoreProvider));
  }

  public static AppViewModel_Factory create(Provider<OnboardingStore> onboardingStoreProvider) {
    return new AppViewModel_Factory(onboardingStoreProvider);
  }

  public static AppViewModel newInstance(OnboardingStore onboardingStore) {
    return new AppViewModel(onboardingStore);
  }
}
