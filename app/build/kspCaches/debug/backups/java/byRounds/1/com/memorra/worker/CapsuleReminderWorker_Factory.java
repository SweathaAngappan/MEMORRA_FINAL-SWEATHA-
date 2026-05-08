package com.memorra.worker;

import android.content.Context;
import androidx.work.WorkerParameters;
import dagger.internal.DaggerGenerated;
import dagger.internal.QualifierMetadata;
import dagger.internal.ScopeMetadata;
import javax.annotation.processing.Generated;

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
public final class CapsuleReminderWorker_Factory {
  public CapsuleReminderWorker_Factory() {
  }

  public CapsuleReminderWorker get(Context appContext, WorkerParameters params) {
    return newInstance(appContext, params);
  }

  public static CapsuleReminderWorker_Factory create() {
    return new CapsuleReminderWorker_Factory();
  }

  public static CapsuleReminderWorker newInstance(Context appContext, WorkerParameters params) {
    return new CapsuleReminderWorker(appContext, params);
  }
}
