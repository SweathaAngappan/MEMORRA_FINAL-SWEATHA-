package com.memorra;

import com.memorra.util.PinHelper;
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
public final class MainActivity_MembersInjector implements MembersInjector<MainActivity> {
  private final Provider<PinHelper> pinHelperProvider;

  public MainActivity_MembersInjector(Provider<PinHelper> pinHelperProvider) {
    this.pinHelperProvider = pinHelperProvider;
  }

  public static MembersInjector<MainActivity> create(Provider<PinHelper> pinHelperProvider) {
    return new MainActivity_MembersInjector(pinHelperProvider);
  }

  @Override
  public void injectMembers(MainActivity instance) {
    injectPinHelper(instance, pinHelperProvider.get());
  }

  @InjectedFieldSignature("com.memorra.MainActivity.pinHelper")
  public static void injectPinHelper(MainActivity instance, PinHelper pinHelper) {
    instance.pinHelper = pinHelper;
  }
}
