package com.memorra.worker;

import android.content.Context;
import androidx.work.WorkerParameters;
import dagger.internal.DaggerGenerated;
import dagger.internal.InstanceFactory;
import javax.annotation.processing.Generated;
import javax.inject.Provider;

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
    "cast"
})
public final class CapsuleReminderWorker_AssistedFactory_Impl implements CapsuleReminderWorker_AssistedFactory {
  private final CapsuleReminderWorker_Factory delegateFactory;

  CapsuleReminderWorker_AssistedFactory_Impl(CapsuleReminderWorker_Factory delegateFactory) {
    this.delegateFactory = delegateFactory;
  }

  @Override
  public CapsuleReminderWorker create(Context p0, WorkerParameters p1) {
    return delegateFactory.get(p0, p1);
  }

  public static Provider<CapsuleReminderWorker_AssistedFactory> create(
      CapsuleReminderWorker_Factory delegateFactory) {
    return InstanceFactory.create(new CapsuleReminderWorker_AssistedFactory_Impl(delegateFactory));
  }

  public static dagger.internal.Provider<CapsuleReminderWorker_AssistedFactory> createFactoryProvider(
      CapsuleReminderWorker_Factory delegateFactory) {
    return InstanceFactory.create(new CapsuleReminderWorker_AssistedFactory_Impl(delegateFactory));
  }
}
