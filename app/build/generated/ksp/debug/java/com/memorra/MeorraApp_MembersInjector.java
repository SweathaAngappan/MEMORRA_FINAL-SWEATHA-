package com.memorra;

import androidx.hilt.work.HiltWorkerFactory;
import dagger.MembersInjector;
import dagger.internal.DaggerGenerated;
import dagger.internal.InjectedFieldSignature;
import dagger.internal.QualifierMetadata;
import javax.annotation.processing.Generated;
import javax.inject.Provider;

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
    "cast"
})
public final class MeorraApp_MembersInjector implements MembersInjector<MeorraApp> {
  private final Provider<HiltWorkerFactory> workerFactoryProvider;

  public MeorraApp_MembersInjector(Provider<HiltWorkerFactory> workerFactoryProvider) {
    this.workerFactoryProvider = workerFactoryProvider;
  }

  public static MembersInjector<MeorraApp> create(
      Provider<HiltWorkerFactory> workerFactoryProvider) {
    return new MeorraApp_MembersInjector(workerFactoryProvider);
  }

  @Override
  public void injectMembers(MeorraApp instance) {
    injectWorkerFactory(instance, workerFactoryProvider.get());
  }

  @InjectedFieldSignature("com.memorra.MeorraApp.workerFactory")
  public static void injectWorkerFactory(MeorraApp instance, HiltWorkerFactory workerFactory) {
    instance.workerFactory = workerFactory;
  }
}
