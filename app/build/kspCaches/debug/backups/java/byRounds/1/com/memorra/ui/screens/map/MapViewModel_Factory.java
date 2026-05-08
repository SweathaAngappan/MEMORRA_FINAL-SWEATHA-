package com.memorra.ui.screens.map;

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
public final class MapViewModel_Factory implements Factory<MapViewModel> {
  private final Provider<MemoryRepository> repoProvider;

  public MapViewModel_Factory(Provider<MemoryRepository> repoProvider) {
    this.repoProvider = repoProvider;
  }

  @Override
  public MapViewModel get() {
    return newInstance(repoProvider.get());
  }

  public static MapViewModel_Factory create(Provider<MemoryRepository> repoProvider) {
    return new MapViewModel_Factory(repoProvider);
  }

  public static MapViewModel newInstance(MemoryRepository repo) {
    return new MapViewModel(repo);
  }
}
