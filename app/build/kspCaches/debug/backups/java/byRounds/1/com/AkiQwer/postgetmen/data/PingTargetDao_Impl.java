package com.AkiQwer.postgetmen.data;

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
public final class PingTargetDao_Impl implements PingTargetDao {
  private final RoomDatabase __db;

  private final EntityInsertionAdapter<PingTargetEntity> __insertionAdapterOfPingTargetEntity;

  private final EntityDeletionOrUpdateAdapter<PingTargetEntity> __updateAdapterOfPingTargetEntity;

  private final SharedSQLiteStatement __preparedStmtOfDeleteById;

  public PingTargetDao_Impl(@NonNull final RoomDatabase __db) {
    this.__db = __db;
    this.__insertionAdapterOfPingTargetEntity = new EntityInsertionAdapter<PingTargetEntity>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "INSERT OR ABORT INTO `ping_targets` (`id`,`url`,`intervalMinutes`,`enabled`,`lastStatus`,`lastCheckedAt`,`lastFailureAt`) VALUES (nullif(?, 0),?,?,?,?,?,?)";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final PingTargetEntity entity) {
        statement.bindLong(1, entity.getId());
        statement.bindString(2, entity.getUrl());
        statement.bindLong(3, entity.getIntervalMinutes());
        final int _tmp = entity.getEnabled() ? 1 : 0;
        statement.bindLong(4, _tmp);
        if (entity.getLastStatus() == null) {
          statement.bindNull(5);
        } else {
          statement.bindString(5, entity.getLastStatus());
        }
        if (entity.getLastCheckedAt() == null) {
          statement.bindNull(6);
        } else {
          statement.bindLong(6, entity.getLastCheckedAt());
        }
        if (entity.getLastFailureAt() == null) {
          statement.bindNull(7);
        } else {
          statement.bindLong(7, entity.getLastFailureAt());
        }
      }
    };
    this.__updateAdapterOfPingTargetEntity = new EntityDeletionOrUpdateAdapter<PingTargetEntity>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "UPDATE OR ABORT `ping_targets` SET `id` = ?,`url` = ?,`intervalMinutes` = ?,`enabled` = ?,`lastStatus` = ?,`lastCheckedAt` = ?,`lastFailureAt` = ? WHERE `id` = ?";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final PingTargetEntity entity) {
        statement.bindLong(1, entity.getId());
        statement.bindString(2, entity.getUrl());
        statement.bindLong(3, entity.getIntervalMinutes());
        final int _tmp = entity.getEnabled() ? 1 : 0;
        statement.bindLong(4, _tmp);
        if (entity.getLastStatus() == null) {
          statement.bindNull(5);
        } else {
          statement.bindString(5, entity.getLastStatus());
        }
        if (entity.getLastCheckedAt() == null) {
          statement.bindNull(6);
        } else {
          statement.bindLong(6, entity.getLastCheckedAt());
        }
        if (entity.getLastFailureAt() == null) {
          statement.bindNull(7);
        } else {
          statement.bindLong(7, entity.getLastFailureAt());
        }
        statement.bindLong(8, entity.getId());
      }
    };
    this.__preparedStmtOfDeleteById = new SharedSQLiteStatement(__db) {
      @Override
      @NonNull
      public String createQuery() {
        final String _query = "DELETE FROM ping_targets WHERE id = ?";
        return _query;
      }
    };
  }

  @Override
  public Object insert(final PingTargetEntity target,
      final Continuation<? super Long> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Long>() {
      @Override
      @NonNull
      public Long call() throws Exception {
        __db.beginTransaction();
        try {
          final Long _result = __insertionAdapterOfPingTargetEntity.insertAndReturnId(target);
          __db.setTransactionSuccessful();
          return _result;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object update(final PingTargetEntity target,
      final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        __db.beginTransaction();
        try {
          __updateAdapterOfPingTargetEntity.handle(target);
          __db.setTransactionSuccessful();
          return Unit.INSTANCE;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object deleteById(final long id, final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        final SupportSQLiteStatement _stmt = __preparedStmtOfDeleteById.acquire();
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
          __preparedStmtOfDeleteById.release(_stmt);
        }
      }
    }, $completion);
  }

  @Override
  public Flow<List<PingTargetEntity>> observeAll() {
    final String _sql = "SELECT * FROM ping_targets ORDER BY id DESC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    return CoroutinesRoom.createFlow(__db, false, new String[] {"ping_targets"}, new Callable<List<PingTargetEntity>>() {
      @Override
      @NonNull
      public List<PingTargetEntity> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfUrl = CursorUtil.getColumnIndexOrThrow(_cursor, "url");
          final int _cursorIndexOfIntervalMinutes = CursorUtil.getColumnIndexOrThrow(_cursor, "intervalMinutes");
          final int _cursorIndexOfEnabled = CursorUtil.getColumnIndexOrThrow(_cursor, "enabled");
          final int _cursorIndexOfLastStatus = CursorUtil.getColumnIndexOrThrow(_cursor, "lastStatus");
          final int _cursorIndexOfLastCheckedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "lastCheckedAt");
          final int _cursorIndexOfLastFailureAt = CursorUtil.getColumnIndexOrThrow(_cursor, "lastFailureAt");
          final List<PingTargetEntity> _result = new ArrayList<PingTargetEntity>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final PingTargetEntity _item;
            final long _tmpId;
            _tmpId = _cursor.getLong(_cursorIndexOfId);
            final String _tmpUrl;
            _tmpUrl = _cursor.getString(_cursorIndexOfUrl);
            final long _tmpIntervalMinutes;
            _tmpIntervalMinutes = _cursor.getLong(_cursorIndexOfIntervalMinutes);
            final boolean _tmpEnabled;
            final int _tmp;
            _tmp = _cursor.getInt(_cursorIndexOfEnabled);
            _tmpEnabled = _tmp != 0;
            final String _tmpLastStatus;
            if (_cursor.isNull(_cursorIndexOfLastStatus)) {
              _tmpLastStatus = null;
            } else {
              _tmpLastStatus = _cursor.getString(_cursorIndexOfLastStatus);
            }
            final Long _tmpLastCheckedAt;
            if (_cursor.isNull(_cursorIndexOfLastCheckedAt)) {
              _tmpLastCheckedAt = null;
            } else {
              _tmpLastCheckedAt = _cursor.getLong(_cursorIndexOfLastCheckedAt);
            }
            final Long _tmpLastFailureAt;
            if (_cursor.isNull(_cursorIndexOfLastFailureAt)) {
              _tmpLastFailureAt = null;
            } else {
              _tmpLastFailureAt = _cursor.getLong(_cursorIndexOfLastFailureAt);
            }
            _item = new PingTargetEntity(_tmpId,_tmpUrl,_tmpIntervalMinutes,_tmpEnabled,_tmpLastStatus,_tmpLastCheckedAt,_tmpLastFailureAt);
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
  public Object getEnabled(final Continuation<? super List<PingTargetEntity>> $completion) {
    final String _sql = "SELECT * FROM ping_targets WHERE enabled = 1";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<List<PingTargetEntity>>() {
      @Override
      @NonNull
      public List<PingTargetEntity> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfUrl = CursorUtil.getColumnIndexOrThrow(_cursor, "url");
          final int _cursorIndexOfIntervalMinutes = CursorUtil.getColumnIndexOrThrow(_cursor, "intervalMinutes");
          final int _cursorIndexOfEnabled = CursorUtil.getColumnIndexOrThrow(_cursor, "enabled");
          final int _cursorIndexOfLastStatus = CursorUtil.getColumnIndexOrThrow(_cursor, "lastStatus");
          final int _cursorIndexOfLastCheckedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "lastCheckedAt");
          final int _cursorIndexOfLastFailureAt = CursorUtil.getColumnIndexOrThrow(_cursor, "lastFailureAt");
          final List<PingTargetEntity> _result = new ArrayList<PingTargetEntity>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final PingTargetEntity _item;
            final long _tmpId;
            _tmpId = _cursor.getLong(_cursorIndexOfId);
            final String _tmpUrl;
            _tmpUrl = _cursor.getString(_cursorIndexOfUrl);
            final long _tmpIntervalMinutes;
            _tmpIntervalMinutes = _cursor.getLong(_cursorIndexOfIntervalMinutes);
            final boolean _tmpEnabled;
            final int _tmp;
            _tmp = _cursor.getInt(_cursorIndexOfEnabled);
            _tmpEnabled = _tmp != 0;
            final String _tmpLastStatus;
            if (_cursor.isNull(_cursorIndexOfLastStatus)) {
              _tmpLastStatus = null;
            } else {
              _tmpLastStatus = _cursor.getString(_cursorIndexOfLastStatus);
            }
            final Long _tmpLastCheckedAt;
            if (_cursor.isNull(_cursorIndexOfLastCheckedAt)) {
              _tmpLastCheckedAt = null;
            } else {
              _tmpLastCheckedAt = _cursor.getLong(_cursorIndexOfLastCheckedAt);
            }
            final Long _tmpLastFailureAt;
            if (_cursor.isNull(_cursorIndexOfLastFailureAt)) {
              _tmpLastFailureAt = null;
            } else {
              _tmpLastFailureAt = _cursor.getLong(_cursorIndexOfLastFailureAt);
            }
            _item = new PingTargetEntity(_tmpId,_tmpUrl,_tmpIntervalMinutes,_tmpEnabled,_tmpLastStatus,_tmpLastCheckedAt,_tmpLastFailureAt);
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

  @Override
  public Object getById(final long id, final Continuation<? super PingTargetEntity> $completion) {
    final String _sql = "SELECT * FROM ping_targets WHERE id = ? LIMIT 1";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindLong(_argIndex, id);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<PingTargetEntity>() {
      @Override
      @Nullable
      public PingTargetEntity call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfUrl = CursorUtil.getColumnIndexOrThrow(_cursor, "url");
          final int _cursorIndexOfIntervalMinutes = CursorUtil.getColumnIndexOrThrow(_cursor, "intervalMinutes");
          final int _cursorIndexOfEnabled = CursorUtil.getColumnIndexOrThrow(_cursor, "enabled");
          final int _cursorIndexOfLastStatus = CursorUtil.getColumnIndexOrThrow(_cursor, "lastStatus");
          final int _cursorIndexOfLastCheckedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "lastCheckedAt");
          final int _cursorIndexOfLastFailureAt = CursorUtil.getColumnIndexOrThrow(_cursor, "lastFailureAt");
          final PingTargetEntity _result;
          if (_cursor.moveToFirst()) {
            final long _tmpId;
            _tmpId = _cursor.getLong(_cursorIndexOfId);
            final String _tmpUrl;
            _tmpUrl = _cursor.getString(_cursorIndexOfUrl);
            final long _tmpIntervalMinutes;
            _tmpIntervalMinutes = _cursor.getLong(_cursorIndexOfIntervalMinutes);
            final boolean _tmpEnabled;
            final int _tmp;
            _tmp = _cursor.getInt(_cursorIndexOfEnabled);
            _tmpEnabled = _tmp != 0;
            final String _tmpLastStatus;
            if (_cursor.isNull(_cursorIndexOfLastStatus)) {
              _tmpLastStatus = null;
            } else {
              _tmpLastStatus = _cursor.getString(_cursorIndexOfLastStatus);
            }
            final Long _tmpLastCheckedAt;
            if (_cursor.isNull(_cursorIndexOfLastCheckedAt)) {
              _tmpLastCheckedAt = null;
            } else {
              _tmpLastCheckedAt = _cursor.getLong(_cursorIndexOfLastCheckedAt);
            }
            final Long _tmpLastFailureAt;
            if (_cursor.isNull(_cursorIndexOfLastFailureAt)) {
              _tmpLastFailureAt = null;
            } else {
              _tmpLastFailureAt = _cursor.getLong(_cursorIndexOfLastFailureAt);
            }
            _result = new PingTargetEntity(_tmpId,_tmpUrl,_tmpIntervalMinutes,_tmpEnabled,_tmpLastStatus,_tmpLastCheckedAt,_tmpLastFailureAt);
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

  @NonNull
  public static List<Class<?>> getRequiredConverters() {
    return Collections.emptyList();
  }
}
