package com.cdsar.alarmclock.ui.onboarding;

import android.content.Context;
import com.cdsar.alarmclock.OnboardingStore;
import com.cdsar.alarmclock.PermissionHelper;
import dagger.internal.DaggerGenerated;
import dagger.internal.Factory;
import dagger.internal.Provider;
import dagger.internal.Providers;
import dagger.internal.QualifierMetadata;
import dagger.internal.ScopeMetadata;
import javax.annotation.processing.Generated;

@ScopeMetadata
@QualifierMetadata("dagger.hilt.android.qualifiers.ApplicationContext")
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
public final class OnboardingViewModel_Factory implements Factory<OnboardingViewModel> {
  private final Provider<Context> contextProvider;

  private final Provider<PermissionHelper> permissionHelperProvider;

  private final Provider<OnboardingStore> onboardingStoreProvider;

  public OnboardingViewModel_Factory(Provider<Context> contextProvider,
      Provider<PermissionHelper> permissionHelperProvider,
      Provider<OnboardingStore> onboardingStoreProvider) {
    this.contextProvider = contextProvider;
    this.permissionHelperProvider = permissionHelperProvider;
    this.onboardingStoreProvider = onboardingStoreProvider;
  }

  @Override
  public OnboardingViewModel get() {
    return newInstance(contextProvider.get(), permissionHelperProvider.get(), onboardingStoreProvider.get());
  }

  public static OnboardingViewModel_Factory create(javax.inject.Provider<Context> contextProvider,
      javax.inject.Provider<PermissionHelper> permissionHelperProvider,
      javax.inject.Provider<OnboardingStore> onboardingStoreProvider) {
    return new OnboardingViewModel_Factory(Providers.asDaggerProvider(contextProvider), Providers.asDaggerProvider(permissionHelperProvider), Providers.asDaggerProvider(onboardingStoreProvider));
  }

  public static OnboardingViewModel_Factory create(Provider<Context> contextProvider,
      Provider<PermissionHelper> permissionHelperProvider,
      Provider<OnboardingStore> onboardingStoreProvider) {
    return new OnboardingViewModel_Factory(contextProvider, permissionHelperProvider, onboardingStoreProvider);
  }

  public static OnboardingViewModel newInstance(Context context, PermissionHelper permissionHelper,
      OnboardingStore onboardingStore) {
    return new OnboardingViewModel(context, permissionHelper, onboardingStore);
  }
}
