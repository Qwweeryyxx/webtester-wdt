package com.AkiQwer.postgetmen.data;

import androidx.annotation.NonNull;
import androidx.room.DatabaseConfiguration;
import androidx.room.InvalidationTracker;
import androidx.room.RoomDatabase;
import androidx.room.RoomOpenHelper;
import androidx.room.migration.AutoMigrationSpec;
import androidx.room.migration.Migration;
import androidx.room.util.DBUtil;
import androidx.room.util.TableInfo;
import androidx.sqlite.db.SupportSQLiteDatabase;
import androidx.sqlite.db.SupportSQLiteOpenHelper;
import java.lang.Class;
import java.lang.Override;
import java.lang.String;
import java.lang.SuppressWarnings;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import javax.annotation.processing.Generated;

@Generated("androidx.room.RoomProcessor")
@SuppressWarnings({"unchecked", "deprecation"})
public final class AppDatabase_Impl extends AppDatabase {
  private volatile RequestDao _requestDao;

  private volatile PingTargetDao _pingTargetDao;

  private volatile SshTargetDao _sshTargetDao;

  @Override
  @NonNull
  protected SupportSQLiteOpenHelper createOpenHelper(@NonNull final DatabaseConfiguration config) {
    final SupportSQLiteOpenHelper.Callback _openCallback = new RoomOpenHelper(config, new RoomOpenHelper.Delegate(2) {
      @Override
      public void createAllTables(@NonNull final SupportSQLiteDatabase db) {
        db.execSQL("CREATE TABLE IF NOT EXISTS `request_history` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `method` TEXT NOT NULL, `url` TEXT NOT NULL, `body` TEXT, `isJson` INTEGER NOT NULL, `statusCode` INTEGER, `responsePreview` TEXT, `durationMs` INTEGER, `timestamp` INTEGER NOT NULL, `scheduledIntervalSec` INTEGER)");
        db.execSQL("CREATE TABLE IF NOT EXISTS `ping_targets` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `url` TEXT NOT NULL, `intervalMinutes` INTEGER NOT NULL, `enabled` INTEGER NOT NULL, `lastStatus` TEXT, `lastCheckedAt` INTEGER, `lastFailureAt` INTEGER)");
        db.execSQL("CREATE TABLE IF NOT EXISTS `ssh_targets` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `name` TEXT NOT NULL, `host` TEXT NOT NULL, `port` INTEGER NOT NULL, `user` TEXT NOT NULL, `password` TEXT NOT NULL)");
        db.execSQL("CREATE TABLE IF NOT EXISTS room_master_table (id INTEGER PRIMARY KEY,identity_hash TEXT)");
        db.execSQL("INSERT OR REPLACE INTO room_master_table (id,identity_hash) VALUES(42, 'd607865ff7abbbf089fabb3fda664378')");
      }

      @Override
      public void dropAllTables(@NonNull final SupportSQLiteDatabase db) {
        db.execSQL("DROP TABLE IF EXISTS `request_history`");
        db.execSQL("DROP TABLE IF EXISTS `ping_targets`");
        db.execSQL("DROP TABLE IF EXISTS `ssh_targets`");
        final List<? extends RoomDatabase.Callback> _callbacks = mCallbacks;
        if (_callbacks != null) {
          for (RoomDatabase.Callback _callback : _callbacks) {
            _callback.onDestructiveMigration(db);
          }
        }
      }

      @Override
      public void onCreate(@NonNull final SupportSQLiteDatabase db) {
        final List<? extends RoomDatabase.Callback> _callbacks = mCallbacks;
        if (_callbacks != null) {
          for (RoomDatabase.Callback _callback : _callbacks) {
            _callback.onCreate(db);
          }
        }
      }

      @Override
      public void onOpen(@NonNull final SupportSQLiteDatabase db) {
        mDatabase = db;
        internalInitInvalidationTracker(db);
        final List<? extends RoomDatabase.Callback> _callbacks = mCallbacks;
        if (_callbacks != null) {
          for (RoomDatabase.Callback _callback : _callbacks) {
            _callback.onOpen(db);
          }
        }
      }

      @Override
      public void onPreMigrate(@NonNull final SupportSQLiteDatabase db) {
        DBUtil.dropFtsSyncTriggers(db);
      }

      @Override
      public void onPostMigrate(@NonNull final SupportSQLiteDatabase db) {
      }

      @Override
      @NonNull
      public RoomOpenHelper.ValidationResult onValidateSchema(
          @NonNull final SupportSQLiteDatabase db) {
        final HashMap<String, TableInfo.Column> _columnsRequestHistory = new HashMap<String, TableInfo.Column>(10);
        _columnsRequestHistory.put("id", new TableInfo.Column("id", "INTEGER", true, 1, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsRequestHistory.put("method", new TableInfo.Column("method", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsRequestHistory.put("url", new TableInfo.Column("url", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsRequestHistory.put("body", new TableInfo.Column("body", "TEXT", false, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsRequestHistory.put("isJson", new TableInfo.Column("isJson", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsRequestHistory.put("statusCode", new TableInfo.Column("statusCode", "INTEGER", false, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsRequestHistory.put("responsePreview", new TableInfo.Column("responsePreview", "TEXT", false, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsRequestHistory.put("durationMs", new TableInfo.Column("durationMs", "INTEGER", false, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsRequestHistory.put("timestamp", new TableInfo.Column("timestamp", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsRequestHistory.put("scheduledIntervalSec", new TableInfo.Column("scheduledIntervalSec", "INTEGER", false, 0, null, TableInfo.CREATED_FROM_ENTITY));
        final HashSet<TableInfo.ForeignKey> _foreignKeysRequestHistory = new HashSet<TableInfo.ForeignKey>(0);
        final HashSet<TableInfo.Index> _indicesRequestHistory = new HashSet<TableInfo.Index>(0);
        final TableInfo _infoRequestHistory = new TableInfo("request_history", _columnsRequestHistory, _foreignKeysRequestHistory, _indicesRequestHistory);
        final TableInfo _existingRequestHistory = TableInfo.read(db, "request_history");
        if (!_infoRequestHistory.equals(_existingRequestHistory)) {
          return new RoomOpenHelper.ValidationResult(false, "request_history(com.AkiQwer.postgetmen.data.RequestEntity).\n"
                  + " Expected:\n" + _infoRequestHistory + "\n"
                  + " Found:\n" + _existingRequestHistory);
        }
        final HashMap<String, TableInfo.Column> _columnsPingTargets = new HashMap<String, TableInfo.Column>(7);
        _columnsPingTargets.put("id", new TableInfo.Column("id", "INTEGER", true, 1, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsPingTargets.put("url", new TableInfo.Column("url", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsPingTargets.put("intervalMinutes", new TableInfo.Column("intervalMinutes", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsPingTargets.put("enabled", new TableInfo.Column("enabled", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsPingTargets.put("lastStatus", new TableInfo.Column("lastStatus", "TEXT", false, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsPingTargets.put("lastCheckedAt", new TableInfo.Column("lastCheckedAt", "INTEGER", false, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsPingTargets.put("lastFailureAt", new TableInfo.Column("lastFailureAt", "INTEGER", false, 0, null, TableInfo.CREATED_FROM_ENTITY));
        final HashSet<TableInfo.ForeignKey> _foreignKeysPingTargets = new HashSet<TableInfo.ForeignKey>(0);
        final HashSet<TableInfo.Index> _indicesPingTargets = new HashSet<TableInfo.Index>(0);
        final TableInfo _infoPingTargets = new TableInfo("ping_targets", _columnsPingTargets, _foreignKeysPingTargets, _indicesPingTargets);
        final TableInfo _existingPingTargets = TableInfo.read(db, "ping_targets");
        if (!_infoPingTargets.equals(_existingPingTargets)) {
          return new RoomOpenHelper.ValidationResult(false, "ping_targets(com.AkiQwer.postgetmen.data.PingTargetEntity).\n"
                  + " Expected:\n" + _infoPingTargets + "\n"
                  + " Found:\n" + _existingPingTargets);
        }
        final HashMap<String, TableInfo.Column> _columnsSshTargets = new HashMap<String, TableInfo.Column>(6);
        _columnsSshTargets.put("id", new TableInfo.Column("id", "INTEGER", true, 1, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsSshTargets.put("name", new TableInfo.Column("name", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsSshTargets.put("host", new TableInfo.Column("host", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsSshTargets.put("port", new TableInfo.Column("port", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsSshTargets.put("user", new TableInfo.Column("user", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsSshTargets.put("password", new TableInfo.Column("password", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        final HashSet<TableInfo.ForeignKey> _foreignKeysSshTargets = new HashSet<TableInfo.ForeignKey>(0);
        final HashSet<TableInfo.Index> _indicesSshTargets = new HashSet<TableInfo.Index>(0);
        final TableInfo _infoSshTargets = new TableInfo("ssh_targets", _columnsSshTargets, _foreignKeysSshTargets, _indicesSshTargets);
        final TableInfo _existingSshTargets = TableInfo.read(db, "ssh_targets");
        if (!_infoSshTargets.equals(_existingSshTargets)) {
          return new RoomOpenHelper.ValidationResult(false, "ssh_targets(com.AkiQwer.postgetmen.data.SshTargetEntity).\n"
                  + " Expected:\n" + _infoSshTargets + "\n"
                  + " Found:\n" + _existingSshTargets);
        }
        return new RoomOpenHelper.ValidationResult(true, null);
      }
    }, "d607865ff7abbbf089fabb3fda664378", "7e654075006c3531287b873836ebb963");
    final SupportSQLiteOpenHelper.Configuration _sqliteConfig = SupportSQLiteOpenHelper.Configuration.builder(config.context).name(config.name).callback(_openCallback).build();
    final SupportSQLiteOpenHelper _helper = config.sqliteOpenHelperFactory.create(_sqliteConfig);
    return _helper;
  }

  @Override
  @NonNull
  protected InvalidationTracker createInvalidationTracker() {
    final HashMap<String, String> _shadowTablesMap = new HashMap<String, String>(0);
    final HashMap<String, Set<String>> _viewTables = new HashMap<String, Set<String>>(0);
    return new InvalidationTracker(this, _shadowTablesMap, _viewTables, "request_history","ping_targets","ssh_targets");
  }

  @Override
  public void clearAllTables() {
    super.assertNotMainThread();
    final SupportSQLiteDatabase _db = super.getOpenHelper().getWritableDatabase();
    try {
      super.beginTransaction();
      _db.execSQL("DELETE FROM `request_history`");
      _db.execSQL("DELETE FROM `ping_targets`");
      _db.execSQL("DELETE FROM `ssh_targets`");
      super.setTransactionSuccessful();
    } finally {
      super.endTransaction();
      _db.query("PRAGMA wal_checkpoint(FULL)").close();
      if (!_db.inTransaction()) {
        _db.execSQL("VACUUM");
      }
    }
  }

  @Override
  @NonNull
  protected Map<Class<?>, List<Class<?>>> getRequiredTypeConverters() {
    final HashMap<Class<?>, List<Class<?>>> _typeConvertersMap = new HashMap<Class<?>, List<Class<?>>>();
    _typeConvertersMap.put(RequestDao.class, RequestDao_Impl.getRequiredConverters());
    _typeConvertersMap.put(PingTargetDao.class, PingTargetDao_Impl.getRequiredConverters());
    _typeConvertersMap.put(SshTargetDao.class, SshTargetDao_Impl.getRequiredConverters());
    return _typeConvertersMap;
  }

  @Override
  @NonNull
  public Set<Class<? extends AutoMigrationSpec>> getRequiredAutoMigrationSpecs() {
    final HashSet<Class<? extends AutoMigrationSpec>> _autoMigrationSpecsSet = new HashSet<Class<? extends AutoMigrationSpec>>();
    return _autoMigrationSpecsSet;
  }

  @Override
  @NonNull
  public List<Migration> getAutoMigrations(
      @NonNull final Map<Class<? extends AutoMigrationSpec>, AutoMigrationSpec> autoMigrationSpecs) {
    final List<Migration> _autoMigrations = new ArrayList<Migration>();
    return _autoMigrations;
  }

  @Override
  public RequestDao requestDao() {
    if (_requestDao != null) {
      return _requestDao;
    } else {
      synchronized(this) {
        if(_requestDao == null) {
          _requestDao = new RequestDao_Impl(this);
        }
        return _requestDao;
      }
    }
  }

  @Override
  public PingTargetDao pingTargetDao() {
    if (_pingTargetDao != null) {
      return _pingTargetDao;
    } else {
      synchronized(this) {
        if(_pingTargetDao == null) {
          _pingTargetDao = new PingTargetDao_Impl(this);
        }
        return _pingTargetDao;
      }
    }
  }

  @Override
  public SshTargetDao sshTargetDao() {
    if (_sshTargetDao != null) {
      return _sshTargetDao;
    } else {
      synchronized(this) {
        if(_sshTargetDao == null) {
          _sshTargetDao = new SshTargetDao_Impl(this);
        }
        return _sshTargetDao;
      }
    }
  }
}
