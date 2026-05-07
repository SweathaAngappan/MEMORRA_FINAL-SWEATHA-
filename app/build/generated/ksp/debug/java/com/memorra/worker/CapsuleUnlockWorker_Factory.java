package com.memorra.worker;

import android.content.Context;
import androidx.work.WorkerParameters;
import com.memorra.data.repository.MemoryRepository;
import dagger.internal.DaggerGenerated;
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
public final class CapsuleUnlockWorker_Factory {
  private final Provider<MemoryRepository> repoProvider;

  public CapsuleUnlockWorker_Factory(Provider<MemoryRepository> repoProvider) {
    this.repoProvider = repoProvider;
  }

  public CapsuleUnlockWorker get(Context appContext, WorkerParameters params) {
    return newInstance(appContext, params, repoProvider.get());
  }

  public static CapsuleUnlockWorker_Factory create(Provider<MemoryRepository> repoProvider) {
    return new CapsuleUnlockWorker_Factory(repoProvider);
  }

  public static CapsuleUnlockWorker newInstance(Context appContext, WorkerParameters params,
      MemoryRepository repo) {
    return new CapsuleUnlockWorker(appContext, params, repo);
  }
}
