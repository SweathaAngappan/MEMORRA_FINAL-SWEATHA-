package com.memorra.ui.screens.capsule;

import android.content.Context;
import com.memorra.data.repository.MemoryRepository;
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
public final class CapsuleViewModel_Factory implements Factory<CapsuleViewModel> {
  private final Provider<Context> contextProvider;

  private final Provider<MemoryRepository> repoProvider;

  public CapsuleViewModel_Factory(Provider<Context> contextProvider,
      Provider<MemoryRepository> repoProvider) {
    this.contextProvider = contextProvider;
    this.repoProvider = repoProvider;
  }

  @Override
  public CapsuleViewModel get() {
    return newInstance(contextProvider.get(), repoProvider.get());
  }

  public static CapsuleViewModel_Factory create(Provider<Context> contextProvider,
      Provider<MemoryRepository> repoProvider) {
    return new CapsuleViewModel_Factory(contextProvider, repoProvider);
  }

  public static CapsuleViewModel newInstance(Context context, MemoryRepository repo) {
    return new CapsuleViewModel(context, repo);
  }
}
