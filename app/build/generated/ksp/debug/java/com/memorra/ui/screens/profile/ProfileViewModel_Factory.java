package com.memorra.ui.screens.profile;

import com.memorra.data.repository.MemoryRepository;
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
public final class ProfileViewModel_Factory implements Factory<ProfileViewModel> {
  private final Provider<MemoryRepository> repoProvider;

  public ProfileViewModel_Factory(Provider<MemoryRepository> repoProvider) {
    this.repoProvider = repoProvider;
  }

  @Override
  public ProfileViewModel get() {
    return newInstance(repoProvider.get());
  }

  public static ProfileViewModel_Factory create(Provider<MemoryRepository> repoProvider) {
    return new ProfileViewModel_Factory(repoProvider);
  }

  public static ProfileViewModel newInstance(MemoryRepository repo) {
    return new ProfileViewModel(repo);
  }
}
