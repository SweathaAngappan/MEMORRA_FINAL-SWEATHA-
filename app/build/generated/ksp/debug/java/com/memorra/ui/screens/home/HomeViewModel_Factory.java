package com.memorra.ui.screens.home;

import com.memorra.data.repository.MemoryRepository;
import com.memorra.util.PinHelper;
import dagger.internal.DaggerGenerated;
import dagger.internal.Factory;
import dagger.internal.QualifierMetadata;
import dagger.internal.ScopeMetadata;
import javax.annotation.processing.Generated;
import javax.inject.Provider;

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
    "cast"
})
public final class HomeViewModel_Factory implements Factory<HomeViewModel> {
  private final Provider<MemoryRepository> repoProvider;

  private final Provider<PinHelper> pinHelperProvider;

  public HomeViewModel_Factory(Provider<MemoryRepository> repoProvider,
      Provider<PinHelper> pinHelperProvider) {
    this.repoProvider = repoProvider;
    this.pinHelperProvider = pinHelperProvider;
  }

  @Override
  public HomeViewModel get() {
    return newInstance(repoProvider.get(), pinHelperProvider.get());
  }

  public static HomeViewModel_Factory create(Provider<MemoryRepository> repoProvider,
      Provider<PinHelper> pinHelperProvider) {
    return new HomeViewModel_Factory(repoProvider, pinHelperProvider);
  }

  public static HomeViewModel newInstance(MemoryRepository repo, PinHelper pinHelper) {
    return new HomeViewModel(repo, pinHelper);
  }
}
