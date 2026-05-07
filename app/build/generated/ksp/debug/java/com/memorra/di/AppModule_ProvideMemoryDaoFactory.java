package com.memorra.di;

import com.memorra.data.local.AppDatabase;
import com.memorra.data.local.dao.MemoryDao;
import dagger.internal.DaggerGenerated;
import dagger.internal.Factory;
import dagger.internal.Preconditions;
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
public final class AppModule_ProvideMemoryDaoFactory implements Factory<MemoryDao> {
  private final Provider<AppDatabase> dbProvider;

  public AppModule_ProvideMemoryDaoFactory(Provider<AppDatabase> dbProvider) {
    this.dbProvider = dbProvider;
  }

  @Override
  public MemoryDao get() {
    return provideMemoryDao(dbProvider.get());
  }

  public static AppModule_ProvideMemoryDaoFactory create(Provider<AppDatabase> dbProvider) {
    return new AppModule_ProvideMemoryDaoFactory(dbProvider);
  }

  public static MemoryDao provideMemoryDao(AppDatabase db) {
    return Preconditions.checkNotNullFromProvides(AppModule.INSTANCE.provideMemoryDao(db));
  }
}
