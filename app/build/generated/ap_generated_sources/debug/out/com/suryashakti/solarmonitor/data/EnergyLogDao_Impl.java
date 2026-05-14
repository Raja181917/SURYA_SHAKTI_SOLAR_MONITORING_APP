package com.suryashakti.solarmonitor.data;

import android.database.Cursor;
import androidx.annotation.NonNull;
import androidx.room.EntityDeletionOrUpdateAdapter;
import androidx.room.EntityInsertionAdapter;
import androidx.room.RoomDatabase;
import androidx.room.RoomSQLiteQuery;
import androidx.room.SharedSQLiteStatement;
import androidx.room.util.CursorUtil;
import androidx.room.util.DBUtil;
import androidx.sqlite.db.SupportSQLiteStatement;
import java.lang.Class;
import java.lang.Override;
import java.lang.String;
import java.lang.SuppressWarnings;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

@SuppressWarnings({"unchecked", "deprecation"})
public final class EnergyLogDao_Impl implements EnergyLogDao {
  private final RoomDatabase __db;

  private final EntityInsertionAdapter<EnergyLog> __insertionAdapterOfEnergyLog;

  private final EntityDeletionOrUpdateAdapter<EnergyLog> __deletionAdapterOfEnergyLog;

  private final SharedSQLiteStatement __preparedStmtOfDeleteById;

  public EnergyLogDao_Impl(@NonNull final RoomDatabase __db) {
    this.__db = __db;
    this.__insertionAdapterOfEnergyLog = new EntityInsertionAdapter<EnergyLog>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "INSERT OR REPLACE INTO `energy_logs` (`id`,`entry_date`,`generated`,`imported`,`exported`,`notes`,`created_at`) VALUES (nullif(?, 0),?,?,?,?,?,?)";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement, final EnergyLog entity) {
        statement.bindLong(1, entity.id);
        if (entity.date == null) {
          statement.bindNull(2);
        } else {
          statement.bindString(2, entity.date);
        }
        statement.bindDouble(3, entity.generated);
        statement.bindDouble(4, entity.imported);
        statement.bindDouble(5, entity.exported);
        if (entity.notes == null) {
          statement.bindNull(6);
        } else {
          statement.bindString(6, entity.notes);
        }
        statement.bindLong(7, entity.createdAt);
      }
    };
    this.__deletionAdapterOfEnergyLog = new EntityDeletionOrUpdateAdapter<EnergyLog>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "DELETE FROM `energy_logs` WHERE `id` = ?";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement, final EnergyLog entity) {
        statement.bindLong(1, entity.id);
      }
    };
    this.__preparedStmtOfDeleteById = new SharedSQLiteStatement(__db) {
      @Override
      @NonNull
      public String createQuery() {
        final String _query = "DELETE FROM energy_logs WHERE id = ?";
        return _query;
      }
    };
  }

  @Override
  public long insert(final EnergyLog log) {
    __db.assertNotSuspendingTransaction();
    __db.beginTransaction();
    try {
      final long _result = __insertionAdapterOfEnergyLog.insertAndReturnId(log);
      __db.setTransactionSuccessful();
      return _result;
    } finally {
      __db.endTransaction();
    }
  }

  @Override
  public void delete(final EnergyLog log) {
    __db.assertNotSuspendingTransaction();
    __db.beginTransaction();
    try {
      __deletionAdapterOfEnergyLog.handle(log);
      __db.setTransactionSuccessful();
    } finally {
      __db.endTransaction();
    }
  }

  @Override
  public void deleteById(final long id) {
    __db.assertNotSuspendingTransaction();
    final SupportSQLiteStatement _stmt = __preparedStmtOfDeleteById.acquire();
    int _argIndex = 1;
    _stmt.bindLong(_argIndex, id);
    try {
      __db.beginTransaction();
      try {
        _stmt.executeUpdateDelete();
        __db.setTransactionSuccessful();
      } finally {
        __db.endTransaction();
      }
    } finally {
      __preparedStmtOfDeleteById.release(_stmt);
    }
  }

  @Override
  public List<EnergyLog> getAll() {
    final String _sql = "SELECT * FROM energy_logs ORDER BY entry_date DESC, id DESC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    __db.assertNotSuspendingTransaction();
    final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
    try {
      final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
      final int _cursorIndexOfDate = CursorUtil.getColumnIndexOrThrow(_cursor, "entry_date");
      final int _cursorIndexOfGenerated = CursorUtil.getColumnIndexOrThrow(_cursor, "generated");
      final int _cursorIndexOfImported = CursorUtil.getColumnIndexOrThrow(_cursor, "imported");
      final int _cursorIndexOfExported = CursorUtil.getColumnIndexOrThrow(_cursor, "exported");
      final int _cursorIndexOfNotes = CursorUtil.getColumnIndexOrThrow(_cursor, "notes");
      final int _cursorIndexOfCreatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "created_at");
      final List<EnergyLog> _result = new ArrayList<EnergyLog>(_cursor.getCount());
      while (_cursor.moveToNext()) {
        final EnergyLog _item;
        _item = new EnergyLog();
        _item.id = _cursor.getLong(_cursorIndexOfId);
        if (_cursor.isNull(_cursorIndexOfDate)) {
          _item.date = null;
        } else {
          _item.date = _cursor.getString(_cursorIndexOfDate);
        }
        _item.generated = _cursor.getDouble(_cursorIndexOfGenerated);
        _item.imported = _cursor.getDouble(_cursorIndexOfImported);
        _item.exported = _cursor.getDouble(_cursorIndexOfExported);
        if (_cursor.isNull(_cursorIndexOfNotes)) {
          _item.notes = null;
        } else {
          _item.notes = _cursor.getString(_cursorIndexOfNotes);
        }
        _item.createdAt = _cursor.getLong(_cursorIndexOfCreatedAt);
        _result.add(_item);
      }
      return _result;
    } finally {
      _cursor.close();
      _statement.release();
    }
  }

  @Override
  public int getCount() {
    final String _sql = "SELECT COUNT(*) FROM energy_logs";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    __db.assertNotSuspendingTransaction();
    final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
    try {
      final int _result;
      if (_cursor.moveToFirst()) {
        _result = _cursor.getInt(0);
      } else {
        _result = 0;
      }
      return _result;
    } finally {
      _cursor.close();
      _statement.release();
    }
  }

  @NonNull
  public static List<Class<?>> getRequiredConverters() {
    return Collections.emptyList();
  }
}
