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
public final class CapsuleUnlockWorker_AssistedFactory_Impl implements CapsuleUnlockWorker_AssistedFactory {
  private final CapsuleUnlockWorker_Factory delegateFactory;

  CapsuleUnlockWorker_AssistedFactory_Impl(CapsuleUnlockWorker_Factory delegateFactory) {
    this.delegateFactory = delegateFactory;
  }

  @Override
  public CapsuleUnlockWorker create(Context p0, WorkerParameters p1) {
    return delegateFactory.get(p0, p1);
  }

  public static Provider<CapsuleUnlockWorker_AssistedFactory> create(
      CapsuleUnlockWorker_Factory delegateFactory) {
    return InstanceFactory.create(new CapsuleUnlockWorker_AssistedFactory_Impl(delegateFactory));
  }

  public static dagger.internal.Provider<CapsuleUnlockWorker_AssistedFactory> createFactoryProvider(
      CapsuleUnlockWorker_Factory delegateFactory) {
    return InstanceFactory.create(new CapsuleUnlockWorker_AssistedFactory_Impl(delegateFactory));
  }
}
