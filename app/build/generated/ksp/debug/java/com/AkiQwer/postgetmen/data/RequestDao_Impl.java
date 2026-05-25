package com.AkiQwer.postgetmen.data;

import android.database.Cursor;
import android.os.CancellationSignal;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.room.CoroutinesRoom;
import androidx.room.EntityInsertionAdapter;
import androidx.room.RoomDatabase;
import androidx.room.RoomSQLiteQuery;
import androidx.room.SharedSQLiteStatement;
import androidx.room.util.CursorUtil;
import androidx.room.util.DBUtil;
import androidx.sqlite.db.SupportSQLiteStatement;
import java.lang.Class;
import java.lang.Exception;
import java.lang.Integer;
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
public final class RequestDao_Impl implements RequestDao {
  private final RoomDatabase __db;

  private final EntityInsertionAdapter<RequestEntity> __insertionAdapterOfRequestEntity;

  private final SharedSQLiteStatement __preparedStmtOfDeleteById;

  private final SharedSQLiteStatement __preparedStmtOfClear;

  public RequestDao_Impl(@NonNull final RoomDatabase __db) {
    this.__db = __db;
    this.__insertionAdapterOfRequestEntity = new EntityInsertionAdapter<RequestEntity>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "INSERT OR ABORT INTO `request_history` (`id`,`method`,`url`,`body`,`isJson`,`statusCode`,`responsePreview`,`durationMs`,`timestamp`,`scheduledIntervalSec`) VALUES (nullif(?, 0),?,?,?,?,?,?,?,?,?)";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final RequestEntity entity) {
        statement.bindLong(1, entity.getId());
        statement.bindString(2, entity.getMethod());
        statement.bindString(3, entity.getUrl());
        if (entity.getBody() == null) {
          statement.bindNull(4);
        } else {
          statement.bindString(4, entity.getBody());
        }
        final int _tmp = entity.isJson() ? 1 : 0;
        statement.bindLong(5, _tmp);
        if (entity.getStatusCode() == null) {
          statement.bindNull(6);
        } else {
          statement.bindLong(6, entity.getStatusCode());
        }
        if (entity.getResponsePreview() == null) {
          statement.bindNull(7);
        } else {
          statement.bindString(7, entity.getResponsePreview());
        }
        if (entity.getDurationMs() == null) {
          statement.bindNull(8);
        } else {
          statement.bindLong(8, entity.getDurationMs());
        }
        statement.bindLong(9, entity.getTimestamp());
        if (entity.getScheduledIntervalSec() == null) {
          statement.bindNull(10);
        } else {
          statement.bindLong(10, entity.getScheduledIntervalSec());
        }
      }
    };
    this.__preparedStmtOfDeleteById = new SharedSQLiteStatement(__db) {
      @Override
      @NonNull
      public String createQuery() {
        final String _query = "DELETE FROM request_history WHERE id = ?";
        return _query;
      }
    };
    this.__preparedStmtOfClear = new SharedSQLiteStatement(__db) {
      @Override
      @NonNull
      public String createQuery() {
        final String _query = "DELETE FROM request_history";
        return _query;
      }
    };
  }

  @Override
  public Object insert(final RequestEntity entity, final Continuation<? super Long> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Long>() {
      @Override
      @NonNull
      public Long call() throws Exception {
        __db.beginTransaction();
        try {
          final Long _result = __insertionAdapterOfRequestEntity.insertAndReturnId(entity);
          __db.setTransactionSuccessful();
          return _result;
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
  public Object clear(final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        final SupportSQLiteStatement _stmt = __preparedStmtOfClear.acquire();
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
          __preparedStmtOfClear.release(_stmt);
        }
      }
    }, $completion);
  }

  @Override
  public Flow<List<RequestEntity>> observeAll() {
    final String _sql = "SELECT * FROM request_history ORDER BY timestamp DESC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    return CoroutinesRoom.createFlow(__db, false, new String[] {"request_history"}, new Callable<List<RequestEntity>>() {
      @Override
      @NonNull
      public List<RequestEntity> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfMethod = CursorUtil.getColumnIndexOrThrow(_cursor, "method");
          final int _cursorIndexOfUrl = CursorUtil.getColumnIndexOrThrow(_cursor, "url");
          final int _cursorIndexOfBody = CursorUtil.getColumnIndexOrThrow(_cursor, "body");
          final int _cursorIndexOfIsJson = CursorUtil.getColumnIndexOrThrow(_cursor, "isJson");
          final int _cursorIndexOfStatusCode = CursorUtil.getColumnIndexOrThrow(_cursor, "statusCode");
          final int _cursorIndexOfResponsePreview = CursorUtil.getColumnIndexOrThrow(_cursor, "responsePreview");
          final int _cursorIndexOfDurationMs = CursorUtil.getColumnIndexOrThrow(_cursor, "durationMs");
          final int _cursorIndexOfTimestamp = CursorUtil.getColumnIndexOrThrow(_cursor, "timestamp");
          final int _cursorIndexOfScheduledIntervalSec = CursorUtil.getColumnIndexOrThrow(_cursor, "scheduledIntervalSec");
          final List<RequestEntity> _result = new ArrayList<RequestEntity>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final RequestEntity _item;
            final long _tmpId;
            _tmpId = _cursor.getLong(_cursorIndexOfId);
            final String _tmpMethod;
            _tmpMethod = _cursor.getString(_cursorIndexOfMethod);
            final String _tmpUrl;
            _tmpUrl = _cursor.getString(_cursorIndexOfUrl);
            final String _tmpBody;
            if (_cursor.isNull(_cursorIndexOfBody)) {
              _tmpBody = null;
            } else {
              _tmpBody = _cursor.getString(_cursorIndexOfBody);
            }
            final boolean _tmpIsJson;
            final int _tmp;
            _tmp = _cursor.getInt(_cursorIndexOfIsJson);
            _tmpIsJson = _tmp != 0;
            final Integer _tmpStatusCode;
            if (_cursor.isNull(_cursorIndexOfStatusCode)) {
              _tmpStatusCode = null;
            } else {
              _tmpStatusCode = _cursor.getInt(_cursorIndexOfStatusCode);
            }
            final String _tmpResponsePreview;
            if (_cursor.isNull(_cursorIndexOfResponsePreview)) {
              _tmpResponsePreview = null;
            } else {
              _tmpResponsePreview = _cursor.getString(_cursorIndexOfResponsePreview);
            }
            final Long _tmpDurationMs;
            if (_cursor.isNull(_cursorIndexOfDurationMs)) {
              _tmpDurationMs = null;
            } else {
              _tmpDurationMs = _cursor.getLong(_cursorIndexOfDurationMs);
            }
            final long _tmpTimestamp;
            _tmpTimestamp = _cursor.getLong(_cursorIndexOfTimestamp);
            final Long _tmpScheduledIntervalSec;
            if (_cursor.isNull(_cursorIndexOfScheduledIntervalSec)) {
              _tmpScheduledIntervalSec = null;
            } else {
              _tmpScheduledIntervalSec = _cursor.getLong(_cursorIndexOfScheduledIntervalSec);
            }
            _item = new RequestEntity(_tmpId,_tmpMethod,_tmpUrl,_tmpBody,_tmpIsJson,_tmpStatusCode,_tmpResponsePreview,_tmpDurationMs,_tmpTimestamp,_tmpScheduledIntervalSec);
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
  public Object getById(final long id, final Continuation<? super RequestEntity> $completion) {
    final String _sql = "SELECT * FROM request_history WHERE id = ? LIMIT 1";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindLong(_argIndex, id);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<RequestEntity>() {
      @Override
      @Nullable
      public RequestEntity call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfMethod = CursorUtil.getColumnIndexOrThrow(_cursor, "method");
          final int _cursorIndexOfUrl = CursorUtil.getColumnIndexOrThrow(_cursor, "url");
          final int _cursorIndexOfBody = CursorUtil.getColumnIndexOrThrow(_cursor, "body");
          final int _cursorIndexOfIsJson = CursorUtil.getColumnIndexOrThrow(_cursor, "isJson");
          final int _cursorIndexOfStatusCode = CursorUtil.getColumnIndexOrThrow(_cursor, "statusCode");
          final int _cursorIndexOfResponsePreview = CursorUtil.getColumnIndexOrThrow(_cursor, "responsePreview");
          final int _cursorIndexOfDurationMs = CursorUtil.getColumnIndexOrThrow(_cursor, "durationMs");
          final int _cursorIndexOfTimestamp = CursorUtil.getColumnIndexOrThrow(_cursor, "timestamp");
          final int _cursorIndexOfScheduledIntervalSec = CursorUtil.getColumnIndexOrThrow(_cursor, "scheduledIntervalSec");
          final RequestEntity _result;
          if (_cursor.moveToFirst()) {
            final long _tmpId;
            _tmpId = _cursor.getLong(_cursorIndexOfId);
            final String _tmpMethod;
            _tmpMethod = _cursor.getString(_cursorIndexOfMethod);
            final String _tmpUrl;
            _tmpUrl = _cursor.getString(_cursorIndexOfUrl);
            final String _tmpBody;
            if (_cursor.isNull(_cursorIndexOfBody)) {
              _tmpBody = null;
            } else {
              _tmpBody = _cursor.getString(_cursorIndexOfBody);
            }
            final boolean _tmpIsJson;
            final int _tmp;
            _tmp = _cursor.getInt(_cursorIndexOfIsJson);
            _tmpIsJson = _tmp != 0;
            final Integer _tmpStatusCode;
            if (_cursor.isNull(_cursorIndexOfStatusCode)) {
              _tmpStatusCode = null;
            } else {
              _tmpStatusCode = _cursor.getInt(_cursorIndexOfStatusCode);
            }
            final String _tmpResponsePreview;
            if (_cursor.isNull(_cursorIndexOfResponsePreview)) {
              _tmpResponsePreview = null;
            } else {
              _tmpResponsePreview = _cursor.getString(_cursorIndexOfResponsePreview);
            }
            final Long _tmpDurationMs;
            if (_cursor.isNull(_cursorIndexOfDurationMs)) {
              _tmpDurationMs = null;
            } else {
              _tmpDurationMs = _cursor.getLong(_cursorIndexOfDurationMs);
            }
            final long _tmpTimestamp;
            _tmpTimestamp = _cursor.getLong(_cursorIndexOfTimestamp);
            final Long _tmpScheduledIntervalSec;
            if (_cursor.isNull(_cursorIndexOfScheduledIntervalSec)) {
              _tmpScheduledIntervalSec = null;
            } else {
              _tmpScheduledIntervalSec = _cursor.getLong(_cursorIndexOfScheduledIntervalSec);
            }
            _result = new RequestEntity(_tmpId,_tmpMethod,_tmpUrl,_tmpBody,_tmpIsJson,_tmpStatusCode,_tmpResponsePreview,_tmpDurationMs,_tmpTimestamp,_tmpScheduledIntervalSec);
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
