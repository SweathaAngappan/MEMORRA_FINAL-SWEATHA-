package com.memorra.di;

import com.memorra.data.local.AppDatabase;
import com.memorra.data.local.dao.CapsuleDao;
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
public final class AppModule_ProvideCapsuleDaoFactory implements Factory<CapsuleDao> {
  private final Provider<AppDatabase> dbProvider;

  public AppModule_ProvideCapsuleDaoFactory(Provider<AppDatabase> dbProvider) {
    this.dbProvider = dbProvider;
  }

  @Override
  public CapsuleDao get() {
    return provideCapsuleDao(dbProvider.get());
  }

  public static AppModule_ProvideCapsuleDaoFactory create(Provider<AppDatabase> dbProvider) {
    return new AppModule_ProvideCapsuleDaoFactory(dbProvider);
  }

  public static CapsuleDao provideCapsuleDao(AppDatabase db) {
    return Preconditions.checkNotNullFromProvides(AppModule.INSTANCE.provideCapsuleDao(db));
  }
}
