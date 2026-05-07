package com.memorra.util;

import android.content.Context;
import com.memorra.data.repository.MemoryRepository;
import dagger.internal.DaggerGenerated;
import dagger.internal.Factory;
import dagger.internal.QualifierMetadata;
import dagger.internal.ScopeMetadata;
import javax.annotation.processing.Generated;
import javax.inject.Provider;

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
    "cast"
})
public final class ContextualRecallHelper_Factory implements Factory<ContextualRecallHelper> {
  private final Provider<Context> contextProvider;

  private final Provider<LocationHelper> locationHelperProvider;

  private final Provider<MemoryRepository> repoProvider;

  public ContextualRecallHelper_Factory(Provider<Context> contextProvider,
      Provider<LocationHelper> locationHelperProvider, Provider<MemoryRepository> repoProvider) {
    this.contextProvider = contextProvider;
    this.locationHelperProvider = locationHelperProvider;
    this.repoProvider = repoProvider;
  }

  @Override
  public ContextualRecallHelper get() {
    return newInstance(contextProvider.get(), locationHelperProvider.get(), repoProvider.get());
  }

  public static ContextualRecallHelper_Factory create(Provider<Context> contextProvider,
      Provider<LocationHelper> locationHelperProvider, Provider<MemoryRepository> repoProvider) {
    return new ContextualRecallHelper_Factory(contextProvider, locationHelperProvider, repoProvider);
  }

  public static ContextualRecallHelper newInstance(Context context, LocationHelper locationHelper,
      MemoryRepository repo) {
    return new ContextualRecallHelper(context, locationHelper, repo);
  }
}
