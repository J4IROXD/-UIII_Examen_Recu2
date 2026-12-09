package com.example.pronosticogps;

import android.database.Cursor;
import androidx.annotation.NonNull;
import androidx.room.CoroutinesRoom;
import androidx.room.EntityInsertionAdapter;
import androidx.room.RoomDatabase;
import androidx.room.RoomSQLiteQuery;
import androidx.room.util.CursorUtil;
import androidx.room.util.DBUtil;
import androidx.sqlite.db.SupportSQLiteStatement;
import java.lang.Class;
import java.lang.Exception;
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
public final class PronosticoDao_Impl implements PronosticoDao {
  private final RoomDatabase __db;

  private final EntityInsertionAdapter<Pronostico> __insertionAdapterOfPronostico;

  public PronosticoDao_Impl(@NonNull final RoomDatabase __db) {
    this.__db = __db;
    this.__insertionAdapterOfPronostico = new EntityInsertionAdapter<Pronostico>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "INSERT OR ABORT INTO `pronosticos` (`id`,`fecha`,`latitud`,`longitud`,`temperatura`,`viento`,`descripcion`) VALUES (nullif(?, 0),?,?,?,?,?,?)";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final Pronostico entity) {
        statement.bindLong(1, entity.getId());
        statement.bindString(2, entity.getFecha());
        statement.bindDouble(3, entity.getLatitud());
        statement.bindDouble(4, entity.getLongitud());
        statement.bindDouble(5, entity.getTemperatura());
        statement.bindDouble(6, entity.getViento());
        statement.bindString(7, entity.getDescripcion());
      }
    };
  }

  @Override
  public Object insertar(final Pronostico pronostico,
      final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        __db.beginTransaction();
        try {
          __insertionAdapterOfPronostico.insert(pronostico);
          __db.setTransactionSuccessful();
          return Unit.INSTANCE;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Flow<List<Pronostico>> obtenerTodos() {
    final String _sql = "SELECT * FROM pronosticos ORDER BY id DESC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    return CoroutinesRoom.createFlow(__db, false, new String[] {"pronosticos"}, new Callable<List<Pronostico>>() {
      @Override
      @NonNull
      public List<Pronostico> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfFecha = CursorUtil.getColumnIndexOrThrow(_cursor, "fecha");
          final int _cursorIndexOfLatitud = CursorUtil.getColumnIndexOrThrow(_cursor, "latitud");
          final int _cursorIndexOfLongitud = CursorUtil.getColumnIndexOrThrow(_cursor, "longitud");
          final int _cursorIndexOfTemperatura = CursorUtil.getColumnIndexOrThrow(_cursor, "temperatura");
          final int _cursorIndexOfViento = CursorUtil.getColumnIndexOrThrow(_cursor, "viento");
          final int _cursorIndexOfDescripcion = CursorUtil.getColumnIndexOrThrow(_cursor, "descripcion");
          final List<Pronostico> _result = new ArrayList<Pronostico>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final Pronostico _item;
            final int _tmpId;
            _tmpId = _cursor.getInt(_cursorIndexOfId);
            final String _tmpFecha;
            _tmpFecha = _cursor.getString(_cursorIndexOfFecha);
            final double _tmpLatitud;
            _tmpLatitud = _cursor.getDouble(_cursorIndexOfLatitud);
            final double _tmpLongitud;
            _tmpLongitud = _cursor.getDouble(_cursorIndexOfLongitud);
            final double _tmpTemperatura;
            _tmpTemperatura = _cursor.getDouble(_cursorIndexOfTemperatura);
            final double _tmpViento;
            _tmpViento = _cursor.getDouble(_cursorIndexOfViento);
            final String _tmpDescripcion;
            _tmpDescripcion = _cursor.getString(_cursorIndexOfDescripcion);
            _item = new Pronostico(_tmpId,_tmpFecha,_tmpLatitud,_tmpLongitud,_tmpTemperatura,_tmpViento,_tmpDescripcion);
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

  @NonNull
  public static List<Class<?>> getRequiredConverters() {
    return Collections.emptyList();
  }
}
