package com.memorra.data.repository;

import com.memorra.data.local.dao.CapsuleDao;
import com.memorra.data.local.dao.MemoryDao;
import dagger.internal.DaggerGenerated;
import dagger.internal.Factory;
import dagger.internal.QualifierMetadata;
import dagger.internal.ScopeMetadata;
import javax.annotation.processing.Generated;
import javax.inject.Provider;

@ScopeMetadata("javax.inject.Singleton")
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
public final class MemoryRepository_Factory implements Factory<MemoryRepository> {
  private final Provider<MemoryDao> memoryDaoProvider;

  private final Provider<CapsuleDao> capsuleDaoProvider;

  public MemoryRepository_Factory(Provider<MemoryDao> memoryDaoProvider,
      Provider<CapsuleDao> capsuleDaoProvider) {
    this.memoryDaoProvider = memoryDaoProvider;
    this.capsuleDaoProvider = capsuleDaoProvider;
  }

  @Override
  public MemoryRepository get() {
    return newInstance(memoryDaoProvider.get(), capsuleDaoProvider.get());
  }

  public static MemoryRepository_Factory create(Provider<MemoryDao> memoryDaoProvider,
      Provider<CapsuleDao> capsuleDaoProvider) {
    return new MemoryRepository_Factory(memoryDaoProvider, capsuleDaoProvider);
  }

  public static MemoryRepository newInstance(MemoryDao memoryDao, CapsuleDao capsuleDao) {
    return new MemoryRepository(memoryDao, capsuleDao);
  }
}
