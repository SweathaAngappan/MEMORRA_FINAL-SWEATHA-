package com.memorra.data.local.dao;

import android.database.Cursor;
import android.os.CancellationSignal;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.room.CoroutinesRoom;
import androidx.room.EntityDeletionOrUpdateAdapter;
import androidx.room.EntityInsertionAdapter;
import androidx.room.RoomDatabase;
import androidx.room.RoomSQLiteQuery;
import androidx.room.SharedSQLiteStatement;
import androidx.room.util.CursorUtil;
import androidx.room.util.DBUtil;
import androidx.sqlite.db.SupportSQLiteStatement;
import com.memorra.data.local.entity.Capsule;
import java.lang.Class;
import java.lang.Exception;
import java.lang.Long;
import java.lang.Object;
import java.lang.Override;
import java.lang.String;
import java.lang.SuppressWarnings;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.Callable;
import javax.annotation.processing.Generated;
import kotlin.Unit;
import kotlin.coroutines.Continuation;
import kotlinx.coroutines.flow.Flow;

@Generated("androidx.room.RoomProcessor")
@SuppressWarnings({"unchecked", "deprecation"})
public final class CapsuleDao_Impl implements CapsuleDao {
  private final RoomDatabase __db;

  private final EntityInsertionAdapter<Capsule> __insertionAdapterOfCapsule;

  private final EntityDeletionOrUpdateAdapter<Capsule> __deletionAdapterOfCapsule;

  private final SharedSQLiteStatement __preparedStmtOfUnlockCapsule;

  public CapsuleDao_Impl(@NonNull final RoomDatabase __db) {
    this.__db = __db;
    this.__insertionAdapterOfCapsule = new EntityInsertionAdapter<Capsule>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "INSERT OR REPLACE INTO `capsules` (`id`,`memoryId`,`unlockAt`,`isUnlocked`) VALUES (nullif(?, 0),?,?,?)";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final Capsule entity) {
        statement.bindLong(1, entity.getId());
        statement.bindLong(2, entity.getMemoryId());
        statement.bindLong(3, entity.getUnlockAt());
        final int _tmp = entity.isUnlocked() ? 1 : 0;
        statement.bindLong(4, _tmp);
      }
    };
    this.__deletionAdapterOfCapsule = new EntityDeletionOrUpdateAdapter<Capsule>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "DELETE FROM `capsules` WHERE `id` = ?";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final Capsule entity) {
        statement.bindLong(1, entity.getId());
      }
    };
    this.__preparedStmtOfUnlockCapsule = new SharedSQLiteStatement(__db) {
      @Override
      @NonNull
      public String createQuery() {
        final String _query = "UPDATE capsules SET isUnlocked = 1 WHERE id = ?";
        return _query;
      }
    };
  }

  @Override
  public Object insertCapsule(final Capsule capsule, final Continuation<? super Long> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Long>() {
      @Override
      @NonNull
      public Long call() throws Exception {
        __db.beginTransaction();
        try {
          final Long _result = __insertionAdapterOfCapsule.insertAndReturnId(capsule);
          __db.setTransactionSuccessful();
          return _result;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object deleteCapsule(final Capsule capsule, final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        __db.beginTransaction();
        try {
          __deletionAdapterOfCapsule.handle(capsule);
          __db.setTransactionSuccessful();
          return Unit.INSTANCE;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object unlockCapsule(final long id, final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        final SupportSQLiteStatement _stmt = __preparedStmtOfUnlockCapsule.acquire();
        int _argIndex = 1;
        _stmt.bindLong(_argIndex, id);
        try {
          __db.beginTransaction();
          try {
            _stmt.executeUpdateDelete();
            __db.setTransactionSuccessful();
            return Unit.INSTANCE;
          } finally {
            __db.endTransaction();
          }
        } finally {
          __preparedStmtOfUnlockCapsule.release(_stmt);
        }
      }
    }, $completion);
  }

  @Override
  public Flow<List<Capsule>> getAllCapsules() {
    final String _sql = "SELECT * FROM capsules ORDER BY unlockAt ASC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    return CoroutinesRoom.createFlow(__db, false, new String[] {"capsules"}, new Callable<List<Capsule>>() {
      @Override
      @NonNull
      public List<Capsule> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfMemoryId = CursorUtil.getColumnIndexOrThrow(_cursor, "memoryId");
          final int _cursorIndexOfUnlockAt = CursorUtil.getColumnIndexOrThrow(_cursor, "unlockAt");
          final int _cursorIndexOfIsUnlocked = CursorUtil.getColumnIndexOrThrow(_cursor, "isUnlocked");
          final List<Capsule> _result = new ArrayList<Capsule>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final Capsule _item;
            final long _tmpId;
            _tmpId = _cursor.getLong(_cursorIndexOfId);
            final long _tmpMemoryId;
            _tmpMemoryId = _cursor.getLong(_cursorIndexOfMemoryId);
            final long _tmpUnlockAt;
            _tmpUnlockAt = _cursor.getLong(_cursorIndexOfUnlockAt);
            final boolean _tmpIsUnlocked;
            final int _tmp;
            _tmp = _cursor.getInt(_cursorIndexOfIsUnlocked);
            _tmpIsUnlocked = _tmp != 0;
            _item = new Capsule(_tmpId,_tmpMemoryId,_tmpUnlockAt,_tmpIsUnlocked);
            _result.add(_item);
          }
          return _result;
        } finally {
          _cursor.close();
        }
      }

      @Override
      protected void finalize() {
        _statement.release();
      }
    });
  }

  @Override
  public Object getCapsuleForMemory(final long memoryId,
      final Continuation<? super Capsule> $completion) {
    final String _sql = "SELECT * FROM capsules WHERE memoryId = ? LIMIT 1";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindLong(_argIndex, memoryId);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<Capsule>() {
      @Override
      @Nullable
      public Capsule call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfMemoryId = CursorUtil.getColumnIndexOrThrow(_cursor, "memoryId");
          final int _cursorIndexOfUnlockAt = CursorUtil.getColumnIndexOrThrow(_cursor, "unlockAt");
          final int _cursorIndexOfIsUnlocked = CursorUtil.getColumnIndexOrThrow(_cursor, "isUnlocked");
          final Capsule _result;
          if (_cursor.moveToFirst()) {
            final long _tmpId;
            _tmpId = _cursor.getLong(_cursorIndexOfId);
            final long _tmpMemoryId;
            _tmpMemoryId = _cursor.getLong(_cursorIndexOfMemoryId);
            final long _tmpUnlockAt;
            _tmpUnlockAt = _cursor.getLong(_cursorIndexOfUnlockAt);
            final boolean _tmpIsUnlocked;
            final int _tmp;
            _tmp = _cursor.getInt(_cursorIndexOfIsUnlocked);
            _tmpIsUnlocked = _tmp != 0;
            _result = new Capsule(_tmpId,_tmpMemoryId,_tmpUnlockAt,_tmpIsUnlocked);
          } else {
            _result = null;
          }
          return _result;
        } finally {
          _cursor.close();
          _statement.release();
        }
      }
    }, $completion);
  }

  @Override
  public Object getDueCapsules(final long now,
      final Continuation<? super List<Capsule>> $completion) {
    final String _sql = "SELECT * FROM capsules WHERE unlockAt <= ? AND isUnlocked = 0";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindLong(_argIndex, now);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<List<Capsule>>() {
      @Override
      @NonNull
      public List<Capsule> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfMemoryId = CursorUtil.getColumnIndexOrThrow(_cursor, "memoryId");
          final int _cursorIndexOfUnlockAt = CursorUtil.getColumnIndexOrThrow(_cursor, "unlockAt");
          final int _cursorIndexOfIsUnlocked = CursorUtil.getColumnIndexOrThrow(_cursor, "isUnlocked");
          final List<Capsule> _result = new ArrayList<Capsule>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final Capsule _item;
            final long _tmpId;
            _tmpId = _cursor.getLong(_cursorIndexOfId);
            final long _tmpMemoryId;
            _tmpMemoryId = _cursor.getLong(_cursorIndexOfMemoryId);
            final long _tmpUnlockAt;
            _tmpUnlockAt = _cursor.getLong(_cursorIndexOfUnlockAt);
            final boolean _tmpIsUnlocked;
            final int _tmp;
            _tmp = _cursor.getInt(_cursorIndexOfIsUnlocked);
            _tmpIsUnlocked = _tmp != 0;
            _item = new Capsule(_tmpId,_tmpMemoryId,_tmpUnlockAt,_tmpIsUnlocked);
            _result.add(_item);
          }
          return _result;
        } finally {
          _cursor.close();
          _statement.release();
        }
      }
    }, $completion);
  }

  @NonNull
  public static List<Class<?>> getRequiredConverters() {
    return Collections.emptyList();
  }
}
