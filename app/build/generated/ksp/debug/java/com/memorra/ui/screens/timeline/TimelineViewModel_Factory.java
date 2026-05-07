package com.memorra.ui.screens.timeline;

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
public final class TimelineViewModel_Factory implements Factory<TimelineViewModel> {
  private final Provider<MemoryRepository> repoProvider;

  public TimelineViewModel_Factory(Provider<MemoryRepository> repoProvider) {
    this.repoProvider = repoProvider;
  }

  @Override
  public TimelineViewModel get() {
    return newInstance(repoProvider.get());
  }

  public static TimelineViewModel_Factory create(Provider<MemoryRepository> repoProvider) {
    return new TimelineViewModel_Factory(repoProvider);
  }

  public static TimelineViewModel newInstance(MemoryRepository repo) {
    return new TimelineViewModel(repo);
  }
}
