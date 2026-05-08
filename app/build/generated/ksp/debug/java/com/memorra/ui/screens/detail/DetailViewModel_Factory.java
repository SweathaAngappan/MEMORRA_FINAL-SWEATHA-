package com.memorra.ui.screens.detail;

import android.content.Context;
import androidx.lifecycle.SavedStateHandle;
import com.memorra.data.repository.MemoryRepository;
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
public final class DetailViewModel_Factory implements Factory<DetailViewModel> {
  private final Provider<Context> contextProvider;

  private final Provider<MemoryRepository> repoProvider;

  private final Provider<PinHelper> pinHelperProvider;

  private final Provider<SavedStateHandle> savedStateHandleProvider;

  public DetailViewModel_Factory(Provider<Context> contextProvider,
      Provider<MemoryRepository> repoProvider, Provider<PinHelper> pinHelperProvider,
      Provider<SavedStateHandle> savedStateHandleProvider) {
    this.contextProvider = contextProvider;
    this.repoProvider = repoProvider;
    this.pinHelperProvider = pinHelperProvider;
    this.savedStateHandleProvider = savedStateHandleProvider;
  }

  @Override
  public DetailViewModel get() {
    return newInstance(contextProvider.get(), repoProvider.get(), pinHelperProvider.get(), savedStateHandleProvider.get());
  }

  public static DetailViewModel_Factory create(Provider<Context> contextProvider,
      Provider<MemoryRepository> repoProvider, Provider<PinHelper> pinHelperProvider,
      Provider<SavedStateHandle> savedStateHandleProvider) {
    return new DetailViewModel_Factory(contextProvider, repoProvider, pinHelperProvider, savedStateHandleProvider);
  }

  public static DetailViewModel newInstance(Context context, MemoryRepository repo,
      PinHelper pinHelper, SavedStateHandle savedStateHandle) {
    return new DetailViewModel(context, repo, pinHelper, savedStateHandle);
  }
}
