package com.memorra.ui.screens.record;

import android.content.Context;
import com.memorra.data.repository.MemoryRepository;
import com.memorra.util.LocationHelper;
import dagger.internal.DaggerGenerated;
import dagger.internal.Factory;
import dagger.internal.QualifierMetadata;
import dagger.internal.ScopeMetadata;
import javax.annotation.processing.Generated;
import javax.inject.Provider;

@ScopeMetadata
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
public final class RecordViewModel_Factory implements Factory<RecordViewModel> {
  private final Provider<Context> contextProvider;

  private final Provider<MemoryRepository> repoProvider;

  private final Provider<LocationHelper> locationHelperProvider;

  public RecordViewModel_Factory(Provider<Context> contextProvider,
      Provider<MemoryRepository> repoProvider, Provider<LocationHelper> locationHelperProvider) {
    this.contextProvider = contextProvider;
    this.repoProvider = repoProvider;
    this.locationHelperProvider = locationHelperProvider;
  }

  @Override
  public RecordViewModel get() {
    return newInstance(contextProvider.get(), repoProvider.get(), locationHelperProvider.get());
  }

  public static RecordViewModel_Factory create(Provider<Context> contextProvider,
      Provider<MemoryRepository> repoProvider, Provider<LocationHelper> locationHelperProvider) {
    return new RecordViewModel_Factory(contextProvider, repoProvider, locationHelperProvider);
  }

  public static RecordViewModel newInstance(Context context, MemoryRepository repo,
      LocationHelper locationHelper) {
    return new RecordViewModel(context, repo, locationHelper);
  }
}
