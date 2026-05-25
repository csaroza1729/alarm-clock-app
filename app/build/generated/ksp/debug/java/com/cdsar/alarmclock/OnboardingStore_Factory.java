package com.cdsar.alarmclock;

import android.content.Context;
import dagger.internal.DaggerGenerated;
import dagger.internal.Factory;
import dagger.internal.Provider;
import dagger.internal.Providers;
import dagger.internal.QualifierMetadata;
import dagger.internal.ScopeMetadata;
import javax.annotation.processing.Generated;

@ScopeMetadata("javax.inject.Singleton")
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
public final class OnboardingStore_Factory implements Factory<OnboardingStore> {
  private final Provider<Context> contextProvider;

  public OnboardingStore_Factory(Provider<Context> contextProvider) {
    this.contextProvider = contextProvider;
  }

  @Override
  public OnboardingStore get() {
    return newInstance(contextProvider.get());
  }

  public static OnboardingStore_Factory create(javax.inject.Provider<Context> contextProvider) {
    return new OnboardingStore_Factory(Providers.asDaggerProvider(contextProvider));
  }

  public static OnboardingStore_Factory create(Provider<Context> contextProvider) {
    return new OnboardingStore_Factory(contextProvider);
  }

  public static OnboardingStore newInstance(Context context) {
    return new OnboardingStore(context);
  }
}
