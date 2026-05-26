package com.cdsar.alarmclock;

import android.app.Activity;
import android.app.Service;
import android.view.View;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.SavedStateHandle;
import androidx.lifecycle.ViewModel;
import com.cdsar.alarmclock.data.AlarmGroupDao;
import com.cdsar.alarmclock.data.AlarmGroupRepositoryImpl;
import com.cdsar.alarmclock.data.AppDatabase;
import com.cdsar.alarmclock.data.DataModule_ProvideAlarmGroupDaoFactory;
import com.cdsar.alarmclock.data.DataModule_ProvideDatabaseFactory;
import com.cdsar.alarmclock.data.DataModule_ProvideSnoozedAlarmDaoFactory;
import com.cdsar.alarmclock.data.SnoozedAlarmDao;
import com.cdsar.alarmclock.data.SnoozedAlarmRepositoryImpl;
import com.cdsar.alarmclock.data.ThemeRepository;
import com.cdsar.alarmclock.domain.repository.AlarmGroupRepository;
import com.cdsar.alarmclock.domain.repository.SnoozedAlarmRepository;
import com.cdsar.alarmclock.domain.usecase.CreateAlarmGroupUseCase;
import com.cdsar.alarmclock.domain.usecase.CreateSingleAlarmUseCase;
import com.cdsar.alarmclock.domain.usecase.DeleteAlarmGroupUseCase;
import com.cdsar.alarmclock.domain.usecase.ToggleAlarmGroupUseCase;
import com.cdsar.alarmclock.domain.usecase.ToggleSingleAlarmUseCase;
import com.cdsar.alarmclock.domain.usecase.UpdateAlarmGroupUseCase;
import com.cdsar.alarmclock.scheduler.AlarmReceiver;
import com.cdsar.alarmclock.scheduler.AlarmReceiver_MembersInjector;
import com.cdsar.alarmclock.scheduler.AlarmScheduler;
import com.cdsar.alarmclock.scheduler.AlarmSchedulerImpl;
import com.cdsar.alarmclock.scheduler.BootReceiver;
import com.cdsar.alarmclock.scheduler.BootReceiver_MembersInjector;
import com.cdsar.alarmclock.scheduler.MidnightResetReceiver;
import com.cdsar.alarmclock.scheduler.MidnightResetReceiver_MembersInjector;
import com.cdsar.alarmclock.ui.AppViewModel;
import com.cdsar.alarmclock.ui.AppViewModel_HiltModules;
import com.cdsar.alarmclock.ui.AppViewModel_HiltModules_BindsModule_Binds_LazyMapKey;
import com.cdsar.alarmclock.ui.AppViewModel_HiltModules_KeyModule_Provide_LazyMapKey;
import com.cdsar.alarmclock.ui.creategroup.CreateGroupViewModel;
import com.cdsar.alarmclock.ui.creategroup.CreateGroupViewModel_HiltModules;
import com.cdsar.alarmclock.ui.creategroup.CreateGroupViewModel_HiltModules_BindsModule_Binds_LazyMapKey;
import com.cdsar.alarmclock.ui.creategroup.CreateGroupViewModel_HiltModules_KeyModule_Provide_LazyMapKey;
import com.cdsar.alarmclock.ui.creategroup.CreateSingleAlarmViewModel;
import com.cdsar.alarmclock.ui.creategroup.CreateSingleAlarmViewModel_HiltModules;
import com.cdsar.alarmclock.ui.creategroup.CreateSingleAlarmViewModel_HiltModules_BindsModule_Binds_LazyMapKey;
import com.cdsar.alarmclock.ui.creategroup.CreateSingleAlarmViewModel_HiltModules_KeyModule_Provide_LazyMapKey;
import com.cdsar.alarmclock.ui.editgroup.EditGroupViewModel;
import com.cdsar.alarmclock.ui.editgroup.EditGroupViewModel_HiltModules;
import com.cdsar.alarmclock.ui.editgroup.EditGroupViewModel_HiltModules_BindsModule_Binds_LazyMapKey;
import com.cdsar.alarmclock.ui.editgroup.EditGroupViewModel_HiltModules_KeyModule_Provide_LazyMapKey;
import com.cdsar.alarmclock.ui.groupdetail.GroupDetailViewModel;
import com.cdsar.alarmclock.ui.groupdetail.GroupDetailViewModel_HiltModules;
import com.cdsar.alarmclock.ui.groupdetail.GroupDetailViewModel_HiltModules_BindsModule_Binds_LazyMapKey;
import com.cdsar.alarmclock.ui.groupdetail.GroupDetailViewModel_HiltModules_KeyModule_Provide_LazyMapKey;
import com.cdsar.alarmclock.ui.grouplist.GroupListViewModel;
import com.cdsar.alarmclock.ui.grouplist.GroupListViewModel_HiltModules;
import com.cdsar.alarmclock.ui.grouplist.GroupListViewModel_HiltModules_BindsModule_Binds_LazyMapKey;
import com.cdsar.alarmclock.ui.grouplist.GroupListViewModel_HiltModules_KeyModule_Provide_LazyMapKey;
import com.cdsar.alarmclock.ui.onboarding.OnboardingViewModel;
import com.cdsar.alarmclock.ui.onboarding.OnboardingViewModel_HiltModules;
import com.cdsar.alarmclock.ui.onboarding.OnboardingViewModel_HiltModules_BindsModule_Binds_LazyMapKey;
import com.cdsar.alarmclock.ui.onboarding.OnboardingViewModel_HiltModules_KeyModule_Provide_LazyMapKey;
import com.cdsar.alarmclock.ui.settings.SettingsViewModel;
import com.cdsar.alarmclock.ui.settings.SettingsViewModel_HiltModules;
import com.cdsar.alarmclock.ui.settings.SettingsViewModel_HiltModules_BindsModule_Binds_LazyMapKey;
import com.cdsar.alarmclock.ui.settings.SettingsViewModel_HiltModules_KeyModule_Provide_LazyMapKey;
import dagger.hilt.android.ActivityRetainedLifecycle;
import dagger.hilt.android.ViewModelLifecycle;
import dagger.hilt.android.internal.builders.ActivityComponentBuilder;
import dagger.hilt.android.internal.builders.ActivityRetainedComponentBuilder;
import dagger.hilt.android.internal.builders.FragmentComponentBuilder;
import dagger.hilt.android.internal.builders.ServiceComponentBuilder;
import dagger.hilt.android.internal.builders.ViewComponentBuilder;
import dagger.hilt.android.internal.builders.ViewModelComponentBuilder;
import dagger.hilt.android.internal.builders.ViewWithFragmentComponentBuilder;
import dagger.hilt.android.internal.lifecycle.DefaultViewModelFactories;
import dagger.hilt.android.internal.lifecycle.DefaultViewModelFactories_InternalFactoryFactory_Factory;
import dagger.hilt.android.internal.managers.ActivityRetainedComponentManager_LifecycleModule_ProvideActivityRetainedLifecycleFactory;
import dagger.hilt.android.internal.managers.SavedStateHandleHolder;
import dagger.hilt.android.internal.modules.ApplicationContextModule;
import dagger.hilt.android.internal.modules.ApplicationContextModule_ProvideContextFactory;
import dagger.internal.DaggerGenerated;
import dagger.internal.DoubleCheck;
import dagger.internal.LazyClassKeyMap;
import dagger.internal.MapBuilder;
import dagger.internal.Preconditions;
import dagger.internal.Provider;
import java.util.Collections;
import java.util.Map;
import java.util.Set;
import javax.annotation.processing.Generated;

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
public final class DaggerAlarmClockApplication_HiltComponents_SingletonC {
  private DaggerAlarmClockApplication_HiltComponents_SingletonC() {
  }

  public static Builder builder() {
    return new Builder();
  }

  public static final class Builder {
    private ApplicationContextModule applicationContextModule;

    private Builder() {
    }

    public Builder applicationContextModule(ApplicationContextModule applicationContextModule) {
      this.applicationContextModule = Preconditions.checkNotNull(applicationContextModule);
      return this;
    }

    public AlarmClockApplication_HiltComponents.SingletonC build() {
      Preconditions.checkBuilderRequirement(applicationContextModule, ApplicationContextModule.class);
      return new SingletonCImpl(applicationContextModule);
    }
  }

  private static final class ActivityRetainedCBuilder implements AlarmClockApplication_HiltComponents.ActivityRetainedC.Builder {
    private final SingletonCImpl singletonCImpl;

    private SavedStateHandleHolder savedStateHandleHolder;

    private ActivityRetainedCBuilder(SingletonCImpl singletonCImpl) {
      this.singletonCImpl = singletonCImpl;
    }

    @Override
    public ActivityRetainedCBuilder savedStateHandleHolder(
        SavedStateHandleHolder savedStateHandleHolder) {
      this.savedStateHandleHolder = Preconditions.checkNotNull(savedStateHandleHolder);
      return this;
    }

    @Override
    public AlarmClockApplication_HiltComponents.ActivityRetainedC build() {
      Preconditions.checkBuilderRequirement(savedStateHandleHolder, SavedStateHandleHolder.class);
      return new ActivityRetainedCImpl(singletonCImpl, savedStateHandleHolder);
    }
  }

  private static final class ActivityCBuilder implements AlarmClockApplication_HiltComponents.ActivityC.Builder {
    private final SingletonCImpl singletonCImpl;

    private final ActivityRetainedCImpl activityRetainedCImpl;

    private Activity activity;

    private ActivityCBuilder(SingletonCImpl singletonCImpl,
        ActivityRetainedCImpl activityRetainedCImpl) {
      this.singletonCImpl = singletonCImpl;
      this.activityRetainedCImpl = activityRetainedCImpl;
    }

    @Override
    public ActivityCBuilder activity(Activity activity) {
      this.activity = Preconditions.checkNotNull(activity);
      return this;
    }

    @Override
    public AlarmClockApplication_HiltComponents.ActivityC build() {
      Preconditions.checkBuilderRequirement(activity, Activity.class);
      return new ActivityCImpl(singletonCImpl, activityRetainedCImpl, activity);
    }
  }

  private static final class FragmentCBuilder implements AlarmClockApplication_HiltComponents.FragmentC.Builder {
    private final SingletonCImpl singletonCImpl;

    private final ActivityRetainedCImpl activityRetainedCImpl;

    private final ActivityCImpl activityCImpl;

    private Fragment fragment;

    private FragmentCBuilder(SingletonCImpl singletonCImpl,
        ActivityRetainedCImpl activityRetainedCImpl, ActivityCImpl activityCImpl) {
      this.singletonCImpl = singletonCImpl;
      this.activityRetainedCImpl = activityRetainedCImpl;
      this.activityCImpl = activityCImpl;
    }

    @Override
    public FragmentCBuilder fragment(Fragment fragment) {
      this.fragment = Preconditions.checkNotNull(fragment);
      return this;
    }

    @Override
    public AlarmClockApplication_HiltComponents.FragmentC build() {
      Preconditions.checkBuilderRequirement(fragment, Fragment.class);
      return new FragmentCImpl(singletonCImpl, activityRetainedCImpl, activityCImpl, fragment);
    }
  }

  private static final class ViewWithFragmentCBuilder implements AlarmClockApplication_HiltComponents.ViewWithFragmentC.Builder {
    private final SingletonCImpl singletonCImpl;

    private final ActivityRetainedCImpl activityRetainedCImpl;

    private final ActivityCImpl activityCImpl;

    private final FragmentCImpl fragmentCImpl;

    private View view;

    private ViewWithFragmentCBuilder(SingletonCImpl singletonCImpl,
        ActivityRetainedCImpl activityRetainedCImpl, ActivityCImpl activityCImpl,
        FragmentCImpl fragmentCImpl) {
      this.singletonCImpl = singletonCImpl;
      this.activityRetainedCImpl = activityRetainedCImpl;
      this.activityCImpl = activityCImpl;
      this.fragmentCImpl = fragmentCImpl;
    }

    @Override
    public ViewWithFragmentCBuilder view(View view) {
      this.view = Preconditions.checkNotNull(view);
      return this;
    }

    @Override
    public AlarmClockApplication_HiltComponents.ViewWithFragmentC build() {
      Preconditions.checkBuilderRequirement(view, View.class);
      return new ViewWithFragmentCImpl(singletonCImpl, activityRetainedCImpl, activityCImpl, fragmentCImpl, view);
    }
  }

  private static final class ViewCBuilder implements AlarmClockApplication_HiltComponents.ViewC.Builder {
    private final SingletonCImpl singletonCImpl;

    private final ActivityRetainedCImpl activityRetainedCImpl;

    private final ActivityCImpl activityCImpl;

    private View view;

    private ViewCBuilder(SingletonCImpl singletonCImpl, ActivityRetainedCImpl activityRetainedCImpl,
        ActivityCImpl activityCImpl) {
      this.singletonCImpl = singletonCImpl;
      this.activityRetainedCImpl = activityRetainedCImpl;
      this.activityCImpl = activityCImpl;
    }

    @Override
    public ViewCBuilder view(View view) {
      this.view = Preconditions.checkNotNull(view);
      return this;
    }

    @Override
    public AlarmClockApplication_HiltComponents.ViewC build() {
      Preconditions.checkBuilderRequirement(view, View.class);
      return new ViewCImpl(singletonCImpl, activityRetainedCImpl, activityCImpl, view);
    }
  }

  private static final class ViewModelCBuilder implements AlarmClockApplication_HiltComponents.ViewModelC.Builder {
    private final SingletonCImpl singletonCImpl;

    private final ActivityRetainedCImpl activityRetainedCImpl;

    private SavedStateHandle savedStateHandle;

    private ViewModelLifecycle viewModelLifecycle;

    private ViewModelCBuilder(SingletonCImpl singletonCImpl,
        ActivityRetainedCImpl activityRetainedCImpl) {
      this.singletonCImpl = singletonCImpl;
      this.activityRetainedCImpl = activityRetainedCImpl;
    }

    @Override
    public ViewModelCBuilder savedStateHandle(SavedStateHandle handle) {
      this.savedStateHandle = Preconditions.checkNotNull(handle);
      return this;
    }

    @Override
    public ViewModelCBuilder viewModelLifecycle(ViewModelLifecycle viewModelLifecycle) {
      this.viewModelLifecycle = Preconditions.checkNotNull(viewModelLifecycle);
      return this;
    }

    @Override
    public AlarmClockApplication_HiltComponents.ViewModelC build() {
      Preconditions.checkBuilderRequirement(savedStateHandle, SavedStateHandle.class);
      Preconditions.checkBuilderRequirement(viewModelLifecycle, ViewModelLifecycle.class);
      return new ViewModelCImpl(singletonCImpl, activityRetainedCImpl, savedStateHandle, viewModelLifecycle);
    }
  }

  private static final class ServiceCBuilder implements AlarmClockApplication_HiltComponents.ServiceC.Builder {
    private final SingletonCImpl singletonCImpl;

    private Service service;

    private ServiceCBuilder(SingletonCImpl singletonCImpl) {
      this.singletonCImpl = singletonCImpl;
    }

    @Override
    public ServiceCBuilder service(Service service) {
      this.service = Preconditions.checkNotNull(service);
      return this;
    }

    @Override
    public AlarmClockApplication_HiltComponents.ServiceC build() {
      Preconditions.checkBuilderRequirement(service, Service.class);
      return new ServiceCImpl(singletonCImpl, service);
    }
  }

  private static final class ViewWithFragmentCImpl extends AlarmClockApplication_HiltComponents.ViewWithFragmentC {
    private final SingletonCImpl singletonCImpl;

    private final ActivityRetainedCImpl activityRetainedCImpl;

    private final ActivityCImpl activityCImpl;

    private final FragmentCImpl fragmentCImpl;

    private final ViewWithFragmentCImpl viewWithFragmentCImpl = this;

    private ViewWithFragmentCImpl(SingletonCImpl singletonCImpl,
        ActivityRetainedCImpl activityRetainedCImpl, ActivityCImpl activityCImpl,
        FragmentCImpl fragmentCImpl, View viewParam) {
      this.singletonCImpl = singletonCImpl;
      this.activityRetainedCImpl = activityRetainedCImpl;
      this.activityCImpl = activityCImpl;
      this.fragmentCImpl = fragmentCImpl;


    }
  }

  private static final class FragmentCImpl extends AlarmClockApplication_HiltComponents.FragmentC {
    private final SingletonCImpl singletonCImpl;

    private final ActivityRetainedCImpl activityRetainedCImpl;

    private final ActivityCImpl activityCImpl;

    private final FragmentCImpl fragmentCImpl = this;

    private FragmentCImpl(SingletonCImpl singletonCImpl,
        ActivityRetainedCImpl activityRetainedCImpl, ActivityCImpl activityCImpl,
        Fragment fragmentParam) {
      this.singletonCImpl = singletonCImpl;
      this.activityRetainedCImpl = activityRetainedCImpl;
      this.activityCImpl = activityCImpl;


    }

    @Override
    public DefaultViewModelFactories.InternalFactoryFactory getHiltInternalFactoryFactory() {
      return activityCImpl.getHiltInternalFactoryFactory();
    }

    @Override
    public ViewWithFragmentComponentBuilder viewWithFragmentComponentBuilder() {
      return new ViewWithFragmentCBuilder(singletonCImpl, activityRetainedCImpl, activityCImpl, fragmentCImpl);
    }
  }

  private static final class ViewCImpl extends AlarmClockApplication_HiltComponents.ViewC {
    private final SingletonCImpl singletonCImpl;

    private final ActivityRetainedCImpl activityRetainedCImpl;

    private final ActivityCImpl activityCImpl;

    private final ViewCImpl viewCImpl = this;

    private ViewCImpl(SingletonCImpl singletonCImpl, ActivityRetainedCImpl activityRetainedCImpl,
        ActivityCImpl activityCImpl, View viewParam) {
      this.singletonCImpl = singletonCImpl;
      this.activityRetainedCImpl = activityRetainedCImpl;
      this.activityCImpl = activityCImpl;


    }
  }

  private static final class ActivityCImpl extends AlarmClockApplication_HiltComponents.ActivityC {
    private final SingletonCImpl singletonCImpl;

    private final ActivityRetainedCImpl activityRetainedCImpl;

    private final ActivityCImpl activityCImpl = this;

    private ActivityCImpl(SingletonCImpl singletonCImpl,
        ActivityRetainedCImpl activityRetainedCImpl, Activity activityParam) {
      this.singletonCImpl = singletonCImpl;
      this.activityRetainedCImpl = activityRetainedCImpl;


    }

    @Override
    public void injectAlarmFiringActivity(AlarmFiringActivity alarmFiringActivity) {
      injectAlarmFiringActivity2(alarmFiringActivity);
    }

    @Override
    public void injectMainActivity(MainActivity mainActivity) {
      injectMainActivity2(mainActivity);
    }

    @Override
    public DefaultViewModelFactories.InternalFactoryFactory getHiltInternalFactoryFactory() {
      return DefaultViewModelFactories_InternalFactoryFactory_Factory.newInstance(getViewModelKeys(), new ViewModelCBuilder(singletonCImpl, activityRetainedCImpl));
    }

    @Override
    public Map<Class<?>, Boolean> getViewModelKeys() {
      return LazyClassKeyMap.<Boolean>of(MapBuilder.<String, Boolean>newMapBuilder(8).put(AppViewModel_HiltModules_KeyModule_Provide_LazyMapKey.lazyClassKeyName, AppViewModel_HiltModules.KeyModule.provide()).put(CreateGroupViewModel_HiltModules_KeyModule_Provide_LazyMapKey.lazyClassKeyName, CreateGroupViewModel_HiltModules.KeyModule.provide()).put(CreateSingleAlarmViewModel_HiltModules_KeyModule_Provide_LazyMapKey.lazyClassKeyName, CreateSingleAlarmViewModel_HiltModules.KeyModule.provide()).put(EditGroupViewModel_HiltModules_KeyModule_Provide_LazyMapKey.lazyClassKeyName, EditGroupViewModel_HiltModules.KeyModule.provide()).put(GroupDetailViewModel_HiltModules_KeyModule_Provide_LazyMapKey.lazyClassKeyName, GroupDetailViewModel_HiltModules.KeyModule.provide()).put(GroupListViewModel_HiltModules_KeyModule_Provide_LazyMapKey.lazyClassKeyName, GroupListViewModel_HiltModules.KeyModule.provide()).put(OnboardingViewModel_HiltModules_KeyModule_Provide_LazyMapKey.lazyClassKeyName, OnboardingViewModel_HiltModules.KeyModule.provide()).put(SettingsViewModel_HiltModules_KeyModule_Provide_LazyMapKey.lazyClassKeyName, SettingsViewModel_HiltModules.KeyModule.provide()).build());
    }

    @Override
    public ViewModelComponentBuilder getViewModelComponentBuilder() {
      return new ViewModelCBuilder(singletonCImpl, activityRetainedCImpl);
    }

    @Override
    public FragmentComponentBuilder fragmentComponentBuilder() {
      return new FragmentCBuilder(singletonCImpl, activityRetainedCImpl, activityCImpl);
    }

    @Override
    public ViewComponentBuilder viewComponentBuilder() {
      return new ViewCBuilder(singletonCImpl, activityRetainedCImpl, activityCImpl);
    }

    private AlarmFiringActivity injectAlarmFiringActivity2(AlarmFiringActivity instance) {
      AlarmFiringActivity_MembersInjector.injectSnoozedAlarmRepository(instance, singletonCImpl.bindSnoozedAlarmRepositoryProvider.get());
      AlarmFiringActivity_MembersInjector.injectThemeRepository(instance, singletonCImpl.themeRepositoryProvider.get());
      return instance;
    }

    private MainActivity injectMainActivity2(MainActivity instance2) {
      MainActivity_MembersInjector.injectThemeRepository(instance2, singletonCImpl.themeRepositoryProvider.get());
      return instance2;
    }
  }

  private static final class ViewModelCImpl extends AlarmClockApplication_HiltComponents.ViewModelC {
    private final SavedStateHandle savedStateHandle;

    private final SingletonCImpl singletonCImpl;

    private final ActivityRetainedCImpl activityRetainedCImpl;

    private final ViewModelCImpl viewModelCImpl = this;

    private Provider<AppViewModel> appViewModelProvider;

    private Provider<CreateGroupViewModel> createGroupViewModelProvider;

    private Provider<CreateSingleAlarmViewModel> createSingleAlarmViewModelProvider;

    private Provider<EditGroupViewModel> editGroupViewModelProvider;

    private Provider<GroupDetailViewModel> groupDetailViewModelProvider;

    private Provider<GroupListViewModel> groupListViewModelProvider;

    private Provider<OnboardingViewModel> onboardingViewModelProvider;

    private Provider<SettingsViewModel> settingsViewModelProvider;

    private ViewModelCImpl(SingletonCImpl singletonCImpl,
        ActivityRetainedCImpl activityRetainedCImpl, SavedStateHandle savedStateHandleParam,
        ViewModelLifecycle viewModelLifecycleParam) {
      this.singletonCImpl = singletonCImpl;
      this.activityRetainedCImpl = activityRetainedCImpl;
      this.savedStateHandle = savedStateHandleParam;
      initialize(savedStateHandleParam, viewModelLifecycleParam);

    }

    private CreateAlarmGroupUseCase createAlarmGroupUseCase() {
      return new CreateAlarmGroupUseCase(singletonCImpl.bindAlarmGroupRepositoryProvider.get());
    }

    private CreateSingleAlarmUseCase createSingleAlarmUseCase() {
      return new CreateSingleAlarmUseCase(singletonCImpl.bindAlarmGroupRepositoryProvider.get());
    }

    private UpdateAlarmGroupUseCase updateAlarmGroupUseCase() {
      return new UpdateAlarmGroupUseCase(singletonCImpl.bindAlarmGroupRepositoryProvider.get());
    }

    private ToggleAlarmGroupUseCase toggleAlarmGroupUseCase() {
      return new ToggleAlarmGroupUseCase(singletonCImpl.bindAlarmGroupRepositoryProvider.get());
    }

    private DeleteAlarmGroupUseCase deleteAlarmGroupUseCase() {
      return new DeleteAlarmGroupUseCase(singletonCImpl.bindAlarmGroupRepositoryProvider.get());
    }

    private ToggleSingleAlarmUseCase toggleSingleAlarmUseCase() {
      return new ToggleSingleAlarmUseCase(singletonCImpl.bindAlarmGroupRepositoryProvider.get());
    }

    @SuppressWarnings("unchecked")
    private void initialize(final SavedStateHandle savedStateHandleParam,
        final ViewModelLifecycle viewModelLifecycleParam) {
      this.appViewModelProvider = new SwitchingProvider<>(singletonCImpl, activityRetainedCImpl, viewModelCImpl, 0);
      this.createGroupViewModelProvider = new SwitchingProvider<>(singletonCImpl, activityRetainedCImpl, viewModelCImpl, 1);
      this.createSingleAlarmViewModelProvider = new SwitchingProvider<>(singletonCImpl, activityRetainedCImpl, viewModelCImpl, 2);
      this.editGroupViewModelProvider = new SwitchingProvider<>(singletonCImpl, activityRetainedCImpl, viewModelCImpl, 3);
      this.groupDetailViewModelProvider = new SwitchingProvider<>(singletonCImpl, activityRetainedCImpl, viewModelCImpl, 4);
      this.groupListViewModelProvider = new SwitchingProvider<>(singletonCImpl, activityRetainedCImpl, viewModelCImpl, 5);
      this.onboardingViewModelProvider = new SwitchingProvider<>(singletonCImpl, activityRetainedCImpl, viewModelCImpl, 6);
      this.settingsViewModelProvider = new SwitchingProvider<>(singletonCImpl, activityRetainedCImpl, viewModelCImpl, 7);
    }

    @Override
    public Map<Class<?>, javax.inject.Provider<ViewModel>> getHiltViewModelMap() {
      return LazyClassKeyMap.<javax.inject.Provider<ViewModel>>of(MapBuilder.<String, javax.inject.Provider<ViewModel>>newMapBuilder(8).put(AppViewModel_HiltModules_BindsModule_Binds_LazyMapKey.lazyClassKeyName, ((Provider) appViewModelProvider)).put(CreateGroupViewModel_HiltModules_BindsModule_Binds_LazyMapKey.lazyClassKeyName, ((Provider) createGroupViewModelProvider)).put(CreateSingleAlarmViewModel_HiltModules_BindsModule_Binds_LazyMapKey.lazyClassKeyName, ((Provider) createSingleAlarmViewModelProvider)).put(EditGroupViewModel_HiltModules_BindsModule_Binds_LazyMapKey.lazyClassKeyName, ((Provider) editGroupViewModelProvider)).put(GroupDetailViewModel_HiltModules_BindsModule_Binds_LazyMapKey.lazyClassKeyName, ((Provider) groupDetailViewModelProvider)).put(GroupListViewModel_HiltModules_BindsModule_Binds_LazyMapKey.lazyClassKeyName, ((Provider) groupListViewModelProvider)).put(OnboardingViewModel_HiltModules_BindsModule_Binds_LazyMapKey.lazyClassKeyName, ((Provider) onboardingViewModelProvider)).put(SettingsViewModel_HiltModules_BindsModule_Binds_LazyMapKey.lazyClassKeyName, ((Provider) settingsViewModelProvider)).build());
    }

    @Override
    public Map<Class<?>, Object> getHiltViewModelAssistedMap() {
      return Collections.<Class<?>, Object>emptyMap();
    }

    private static final class SwitchingProvider<T> implements Provider<T> {
      private final SingletonCImpl singletonCImpl;

      private final ActivityRetainedCImpl activityRetainedCImpl;

      private final ViewModelCImpl viewModelCImpl;

      private final int id;

      SwitchingProvider(SingletonCImpl singletonCImpl, ActivityRetainedCImpl activityRetainedCImpl,
          ViewModelCImpl viewModelCImpl, int id) {
        this.singletonCImpl = singletonCImpl;
        this.activityRetainedCImpl = activityRetainedCImpl;
        this.viewModelCImpl = viewModelCImpl;
        this.id = id;
      }

      @SuppressWarnings("unchecked")
      @Override
      public T get() {
        switch (id) {
          case 0: // com.cdsar.alarmclock.ui.AppViewModel 
          return (T) new AppViewModel(singletonCImpl.onboardingStoreProvider.get());

          case 1: // com.cdsar.alarmclock.ui.creategroup.CreateGroupViewModel 
          return (T) new CreateGroupViewModel(viewModelCImpl.createAlarmGroupUseCase(), singletonCImpl.bindAlarmGroupRepositoryProvider.get(), singletonCImpl.bindAlarmSchedulerProvider.get());

          case 2: // com.cdsar.alarmclock.ui.creategroup.CreateSingleAlarmViewModel 
          return (T) new CreateSingleAlarmViewModel(viewModelCImpl.createSingleAlarmUseCase(), singletonCImpl.bindAlarmGroupRepositoryProvider.get(), singletonCImpl.bindAlarmSchedulerProvider.get());

          case 3: // com.cdsar.alarmclock.ui.editgroup.EditGroupViewModel 
          return (T) new EditGroupViewModel(viewModelCImpl.savedStateHandle, singletonCImpl.bindAlarmGroupRepositoryProvider.get(), viewModelCImpl.updateAlarmGroupUseCase(), singletonCImpl.bindAlarmSchedulerProvider.get());

          case 4: // com.cdsar.alarmclock.ui.groupdetail.GroupDetailViewModel 
          return (T) new GroupDetailViewModel(viewModelCImpl.savedStateHandle, singletonCImpl.bindAlarmGroupRepositoryProvider.get(), viewModelCImpl.toggleAlarmGroupUseCase(), viewModelCImpl.deleteAlarmGroupUseCase(), singletonCImpl.bindAlarmSchedulerProvider.get());

          case 5: // com.cdsar.alarmclock.ui.grouplist.GroupListViewModel 
          return (T) new GroupListViewModel(ApplicationContextModule_ProvideContextFactory.provideContext(singletonCImpl.applicationContextModule), singletonCImpl.bindAlarmGroupRepositoryProvider.get(), singletonCImpl.bindSnoozedAlarmRepositoryProvider.get(), viewModelCImpl.toggleAlarmGroupUseCase(), viewModelCImpl.toggleSingleAlarmUseCase(), viewModelCImpl.deleteAlarmGroupUseCase(), singletonCImpl.bindAlarmSchedulerProvider.get());

          case 6: // com.cdsar.alarmclock.ui.onboarding.OnboardingViewModel 
          return (T) new OnboardingViewModel(ApplicationContextModule_ProvideContextFactory.provideContext(singletonCImpl.applicationContextModule), singletonCImpl.permissionHelperProvider.get(), singletonCImpl.onboardingStoreProvider.get());

          case 7: // com.cdsar.alarmclock.ui.settings.SettingsViewModel 
          return (T) new SettingsViewModel(singletonCImpl.themeRepositoryProvider.get());

          default: throw new AssertionError(id);
        }
      }
    }
  }

  private static final class ActivityRetainedCImpl extends AlarmClockApplication_HiltComponents.ActivityRetainedC {
    private final SingletonCImpl singletonCImpl;

    private final ActivityRetainedCImpl activityRetainedCImpl = this;

    private Provider<ActivityRetainedLifecycle> provideActivityRetainedLifecycleProvider;

    private ActivityRetainedCImpl(SingletonCImpl singletonCImpl,
        SavedStateHandleHolder savedStateHandleHolderParam) {
      this.singletonCImpl = singletonCImpl;

      initialize(savedStateHandleHolderParam);

    }

    @SuppressWarnings("unchecked")
    private void initialize(final SavedStateHandleHolder savedStateHandleHolderParam) {
      this.provideActivityRetainedLifecycleProvider = DoubleCheck.provider(new SwitchingProvider<ActivityRetainedLifecycle>(singletonCImpl, activityRetainedCImpl, 0));
    }

    @Override
    public ActivityComponentBuilder activityComponentBuilder() {
      return new ActivityCBuilder(singletonCImpl, activityRetainedCImpl);
    }

    @Override
    public ActivityRetainedLifecycle getActivityRetainedLifecycle() {
      return provideActivityRetainedLifecycleProvider.get();
    }

    private static final class SwitchingProvider<T> implements Provider<T> {
      private final SingletonCImpl singletonCImpl;

      private final ActivityRetainedCImpl activityRetainedCImpl;

      private final int id;

      SwitchingProvider(SingletonCImpl singletonCImpl, ActivityRetainedCImpl activityRetainedCImpl,
          int id) {
        this.singletonCImpl = singletonCImpl;
        this.activityRetainedCImpl = activityRetainedCImpl;
        this.id = id;
      }

      @SuppressWarnings("unchecked")
      @Override
      public T get() {
        switch (id) {
          case 0: // dagger.hilt.android.ActivityRetainedLifecycle 
          return (T) ActivityRetainedComponentManager_LifecycleModule_ProvideActivityRetainedLifecycleFactory.provideActivityRetainedLifecycle();

          default: throw new AssertionError(id);
        }
      }
    }
  }

  private static final class ServiceCImpl extends AlarmClockApplication_HiltComponents.ServiceC {
    private final SingletonCImpl singletonCImpl;

    private final ServiceCImpl serviceCImpl = this;

    private ServiceCImpl(SingletonCImpl singletonCImpl, Service serviceParam) {
      this.singletonCImpl = singletonCImpl;


    }
  }

  private static final class SingletonCImpl extends AlarmClockApplication_HiltComponents.SingletonC {
    private final ApplicationContextModule applicationContextModule;

    private final SingletonCImpl singletonCImpl = this;

    private Provider<NotificationHelper> notificationHelperProvider;

    private Provider<AppDatabase> provideDatabaseProvider;

    private Provider<AlarmGroupDao> provideAlarmGroupDaoProvider;

    private Provider<AlarmGroupRepositoryImpl> alarmGroupRepositoryImplProvider;

    private Provider<AlarmGroupRepository> bindAlarmGroupRepositoryProvider;

    private Provider<SnoozedAlarmDao> provideSnoozedAlarmDaoProvider;

    private Provider<SnoozedAlarmRepositoryImpl> snoozedAlarmRepositoryImplProvider;

    private Provider<SnoozedAlarmRepository> bindSnoozedAlarmRepositoryProvider;

    private Provider<AlarmSchedulerImpl> alarmSchedulerImplProvider;

    private Provider<AlarmScheduler> bindAlarmSchedulerProvider;

    private Provider<ThemeRepository> themeRepositoryProvider;

    private Provider<OnboardingStore> onboardingStoreProvider;

    private Provider<PermissionHelper> permissionHelperProvider;

    private SingletonCImpl(ApplicationContextModule applicationContextModuleParam) {
      this.applicationContextModule = applicationContextModuleParam;
      initialize(applicationContextModuleParam);

    }

    @SuppressWarnings("unchecked")
    private void initialize(final ApplicationContextModule applicationContextModuleParam) {
      this.notificationHelperProvider = DoubleCheck.provider(new SwitchingProvider<NotificationHelper>(singletonCImpl, 0));
      this.provideDatabaseProvider = DoubleCheck.provider(new SwitchingProvider<AppDatabase>(singletonCImpl, 3));
      this.provideAlarmGroupDaoProvider = DoubleCheck.provider(new SwitchingProvider<AlarmGroupDao>(singletonCImpl, 2));
      this.alarmGroupRepositoryImplProvider = new SwitchingProvider<>(singletonCImpl, 1);
      this.bindAlarmGroupRepositoryProvider = DoubleCheck.provider((Provider) alarmGroupRepositoryImplProvider);
      this.provideSnoozedAlarmDaoProvider = DoubleCheck.provider(new SwitchingProvider<SnoozedAlarmDao>(singletonCImpl, 5));
      this.snoozedAlarmRepositoryImplProvider = new SwitchingProvider<>(singletonCImpl, 4);
      this.bindSnoozedAlarmRepositoryProvider = DoubleCheck.provider((Provider) snoozedAlarmRepositoryImplProvider);
      this.alarmSchedulerImplProvider = new SwitchingProvider<>(singletonCImpl, 6);
      this.bindAlarmSchedulerProvider = DoubleCheck.provider((Provider) alarmSchedulerImplProvider);
      this.themeRepositoryProvider = DoubleCheck.provider(new SwitchingProvider<ThemeRepository>(singletonCImpl, 7));
      this.onboardingStoreProvider = DoubleCheck.provider(new SwitchingProvider<OnboardingStore>(singletonCImpl, 8));
      this.permissionHelperProvider = DoubleCheck.provider(new SwitchingProvider<PermissionHelper>(singletonCImpl, 9));
    }

    @Override
    public void injectAlarmClockApplication(AlarmClockApplication alarmClockApplication) {
      injectAlarmClockApplication2(alarmClockApplication);
    }

    @Override
    public void injectAlarmReceiver(AlarmReceiver alarmReceiver) {
      injectAlarmReceiver2(alarmReceiver);
    }

    @Override
    public void injectBootReceiver(BootReceiver bootReceiver) {
      injectBootReceiver2(bootReceiver);
    }

    @Override
    public void injectMidnightResetReceiver(MidnightResetReceiver midnightResetReceiver) {
      injectMidnightResetReceiver2(midnightResetReceiver);
    }

    @Override
    public Set<Boolean> getDisableFragmentGetContextFix() {
      return Collections.<Boolean>emptySet();
    }

    @Override
    public ActivityRetainedComponentBuilder retainedComponentBuilder() {
      return new ActivityRetainedCBuilder(singletonCImpl);
    }

    @Override
    public ServiceComponentBuilder serviceComponentBuilder() {
      return new ServiceCBuilder(singletonCImpl);
    }

    private AlarmClockApplication injectAlarmClockApplication2(AlarmClockApplication instance) {
      AlarmClockApplication_MembersInjector.injectNotificationHelper(instance, notificationHelperProvider.get());
      return instance;
    }

    private AlarmReceiver injectAlarmReceiver2(AlarmReceiver instance2) {
      AlarmReceiver_MembersInjector.injectRepository(instance2, bindAlarmGroupRepositoryProvider.get());
      AlarmReceiver_MembersInjector.injectSnoozedAlarmRepository(instance2, bindSnoozedAlarmRepositoryProvider.get());
      AlarmReceiver_MembersInjector.injectNotificationHelper(instance2, notificationHelperProvider.get());
      return instance2;
    }

    private BootReceiver injectBootReceiver2(BootReceiver instance3) {
      BootReceiver_MembersInjector.injectRepository(instance3, bindAlarmGroupRepositoryProvider.get());
      BootReceiver_MembersInjector.injectScheduler(instance3, bindAlarmSchedulerProvider.get());
      return instance3;
    }

    private MidnightResetReceiver injectMidnightResetReceiver2(MidnightResetReceiver instance4) {
      MidnightResetReceiver_MembersInjector.injectRepository(instance4, bindAlarmGroupRepositoryProvider.get());
      MidnightResetReceiver_MembersInjector.injectScheduler(instance4, bindAlarmSchedulerProvider.get());
      return instance4;
    }

    private static final class SwitchingProvider<T> implements Provider<T> {
      private final SingletonCImpl singletonCImpl;

      private final int id;

      SwitchingProvider(SingletonCImpl singletonCImpl, int id) {
        this.singletonCImpl = singletonCImpl;
        this.id = id;
      }

      @SuppressWarnings("unchecked")
      @Override
      public T get() {
        switch (id) {
          case 0: // com.cdsar.alarmclock.NotificationHelper 
          return (T) new NotificationHelper(ApplicationContextModule_ProvideContextFactory.provideContext(singletonCImpl.applicationContextModule));

          case 1: // com.cdsar.alarmclock.data.AlarmGroupRepositoryImpl 
          return (T) new AlarmGroupRepositoryImpl(singletonCImpl.provideAlarmGroupDaoProvider.get());

          case 2: // com.cdsar.alarmclock.data.AlarmGroupDao 
          return (T) DataModule_ProvideAlarmGroupDaoFactory.provideAlarmGroupDao(singletonCImpl.provideDatabaseProvider.get());

          case 3: // com.cdsar.alarmclock.data.AppDatabase 
          return (T) DataModule_ProvideDatabaseFactory.provideDatabase(ApplicationContextModule_ProvideContextFactory.provideContext(singletonCImpl.applicationContextModule));

          case 4: // com.cdsar.alarmclock.data.SnoozedAlarmRepositoryImpl 
          return (T) new SnoozedAlarmRepositoryImpl(singletonCImpl.provideSnoozedAlarmDaoProvider.get());

          case 5: // com.cdsar.alarmclock.data.SnoozedAlarmDao 
          return (T) DataModule_ProvideSnoozedAlarmDaoFactory.provideSnoozedAlarmDao(singletonCImpl.provideDatabaseProvider.get());

          case 6: // com.cdsar.alarmclock.scheduler.AlarmSchedulerImpl 
          return (T) new AlarmSchedulerImpl(ApplicationContextModule_ProvideContextFactory.provideContext(singletonCImpl.applicationContextModule));

          case 7: // com.cdsar.alarmclock.data.ThemeRepository 
          return (T) new ThemeRepository(ApplicationContextModule_ProvideContextFactory.provideContext(singletonCImpl.applicationContextModule));

          case 8: // com.cdsar.alarmclock.OnboardingStore 
          return (T) new OnboardingStore(ApplicationContextModule_ProvideContextFactory.provideContext(singletonCImpl.applicationContextModule));

          case 9: // com.cdsar.alarmclock.PermissionHelper 
          return (T) new PermissionHelper(ApplicationContextModule_ProvideContextFactory.provideContext(singletonCImpl.applicationContextModule));

          default: throw new AssertionError(id);
        }
      }
    }
  }
}
