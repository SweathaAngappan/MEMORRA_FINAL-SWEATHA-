package com.memorra.ui.screens.record;

import android.content.Context;
import com.memorra.data.repository.MemoryRepository;
import com.memorra.util.LocationHelper;
import com.memorra.util.PinHelper;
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

  private final Provider<PinHelper> pinHelperProvider;

  public RecordViewModel_Factory(Provider<Context> contextProvider,
      Provider<MemoryRepository> repoProvider, Provider<LocationHelper> locationHelperProvider,
      Provider<PinHelper> pinHelperProvider) {
    this.contextProvider = contextProvider;
    this.repoProvider = repoProvider;
    this.locationHelperProvider = locationHelperProvider;
    this.pinHelperProvider = pinHelperProvider;
  }

  @Override
  public RecordViewModel get() {
    return newInstance(contextProvider.get(), repoProvider.get(), locationHelperProvider.get(), pinHelperProvider.get());
  }

  public static RecordViewModel_Factory create(Provider<Context> contextProvider,
      Provider<MemoryRepository> repoProvider, Provider<LocationHelper> locationHelperProvider,
      Provider<PinHelper> pinHelperProvider) {
    return new RecordViewModel_Factory(contextProvider, repoProvider, locationHelperProvider, pinHelperProvider);
  }

  public static RecordViewModel newInstance(Context context, MemoryRepository repo,
      LocationHelper locationHelper, PinHelper pinHelper) {
    return new RecordViewModel(context, repo, locationHelper, pinHelper);
  }
}
