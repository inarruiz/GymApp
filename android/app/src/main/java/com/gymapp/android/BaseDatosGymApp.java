package com.gymapp.android;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteException;
import android.database.sqlite.SQLiteOpenHelper;

import java.time.LocalDate;
import java.util.HashMap;

import gymapp.catalogo.CatalogoEjercicios;
import gymapp.catalogo.CatalogoEntrenamiento;
import gymapp.modelo.Ejercicio;
import gymapp.modelo.EjercicioEntrenamiento;
import gymapp.modelo.Entrenamiento;
import gymapp.modelo.Serie;

public class BaseDatosGymApp extends SQLiteOpenHelper {
    // Cada aparición tiene un ID propio que se conserva al cambiarla de posición.
    private final HashMap<EjercicioEntrenamiento, Long> ids = new HashMap<>();

    public BaseDatosGymApp(Context contexto) {
        super(contexto, "gymapp.db", null, 2);
    }

    @Override
    public void onConfigure(SQLiteDatabase db) {
        db.setForeignKeyConstraintsEnabled(true);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE ejercicios (id INTEGER PRIMARY KEY, nombre TEXT NOT NULL, "
                + "grupo_muscular TEXT NOT NULL, activo INTEGER NOT NULL DEFAULT 1)");
        db.execSQL("CREATE TABLE entrenamientos (id INTEGER PRIMARY KEY, nombre TEXT NOT NULL, "
                + "fecha TEXT NOT NULL)");
        db.execSQL("CREATE TABLE ejercicios_entrenamiento (id INTEGER PRIMARY KEY, "
                + "entrenamiento_id INTEGER NOT NULL REFERENCES entrenamientos(id) ON DELETE CASCADE, "
                + "ejercicio_id INTEGER NOT NULL REFERENCES ejercicios(id), "
                + "nombre TEXT NOT NULL, grupo_muscular TEXT NOT NULL, "
                + "orden INTEGER NOT NULL CHECK(orden > 0), superset INTEGER NOT NULL CHECK(superset >= 0), "
                + "UNIQUE(entrenamiento_id, orden))");
        db.execSQL("CREATE TABLE series (ejercicio_entrenamiento_id INTEGER NOT NULL "
                + "REFERENCES ejercicios_entrenamiento(id) ON DELETE CASCADE, "
                + "numero INTEGER NOT NULL CHECK(numero > 0), peso REAL NOT NULL CHECK(peso >= 0), "
                + "repeticiones INTEGER NOT NULL CHECK(repeticiones > 0), descanso INTEGER NOT NULL CHECK(descanso >= 0), "
                + "PRIMARY KEY(ejercicio_entrenamiento_id, numero))");
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int anterior, int nueva) {
        if (anterior == 1 && nueva == 2) {
            db.execSQL("ALTER TABLE ejercicios ADD COLUMN activo INTEGER NOT NULL DEFAULT 1");
            return;
        }
        throw new SQLiteException("Falta la migración de la base de datos de GymApp.");
    }

    public void cargar(CatalogoEntrenamiento entrenamientos, CatalogoEjercicios ejercicios) {
        SQLiteDatabase db = getReadableDatabase();
        ids.clear();
        String consulta = "SELECT id, nombre, grupo_muscular FROM ejercicios WHERE activo = 1 ORDER BY id";
        try (Cursor filas = db.rawQuery(consulta, null)) {
            while (filas.moveToNext()) {
                ejercicios.añadirEjercicio(new Ejercicio(filas.getInt(0), filas.getString(1), filas.getString(2)));
            }
        }
        try (Cursor filas = db.rawQuery("SELECT id, nombre, fecha FROM entrenamientos ORDER BY id", null)) {
            while (filas.moveToNext()) {
                entrenamientos.añadirEntrenamiento(new Entrenamiento(filas.getInt(0), filas.getString(1),
                        LocalDate.parse(filas.getString(2))));
            }
        }
        cargarEjerciciosYSeries(db, entrenamientos);
    }

    private void cargarEjerciciosYSeries(SQLiteDatabase db, CatalogoEntrenamiento entrenamientos) {
        HashMap<Long, EjercicioEntrenamiento> porId = new HashMap<>();
        String consulta = "SELECT id, entrenamiento_id, ejercicio_id, nombre, grupo_muscular, orden, superset "
                + "FROM ejercicios_entrenamiento ORDER BY entrenamiento_id, orden";
        try (Cursor filas = db.rawQuery(consulta, null)) {
            while (filas.moveToNext()) {
                Entrenamiento sesion = entrenamientos.buscar(filas.getInt(1));
                Ejercicio copia = new Ejercicio(filas.getInt(2), filas.getString(3), filas.getString(4));
                EjercicioEntrenamiento ejercicio = new EjercicioEntrenamiento(copia, filas.getInt(5), filas.getInt(6));
                sesion.añadirEjercicio(ejercicio);
                ids.put(ejercicio, filas.getLong(0));
                porId.put(filas.getLong(0), ejercicio);
            }
        }
        String series = "SELECT ejercicio_entrenamiento_id, numero, peso, repeticiones, descanso "
                + "FROM series ORDER BY ejercicio_entrenamiento_id, numero";
        try (Cursor filas = db.rawQuery(series, null)) {
            while (filas.moveToNext()) {
                EjercicioEntrenamiento ejercicio = porId.get(filas.getLong(0));
                ejercicio.añadirSerie(new Serie(filas.getInt(1), filas.getDouble(2), filas.getInt(3), filas.getInt(4)));
            }
        }
    }

    public void guardarEntrenamiento(Entrenamiento sesion) {
        getWritableDatabase().execSQL("INSERT INTO entrenamientos (id, nombre, fecha) VALUES (?, ?, ?)",
                new Object[] {sesion.getId(), sesion.getNombre(), sesion.getFecha().toString()});
    }

    public void editarEntrenamiento(Entrenamiento sesion) {
        getWritableDatabase().execSQL("UPDATE entrenamientos SET nombre = ?, fecha = ? WHERE id = ?",
                new Object[] {sesion.getNombre(), sesion.getFecha().toString(), sesion.getId()});
    }

    public void eliminarEntrenamiento(Entrenamiento sesion) {
        // SQLite elimina en cascada los ejercicios de la sesión y sus series.
        getWritableDatabase().execSQL("DELETE FROM entrenamientos WHERE id = ?", new Object[] {sesion.getId()});
        for (EjercicioEntrenamiento ejercicio : sesion.getEjercicios()) {
            ids.remove(ejercicio);
        }
    }

    public void guardarEjercicioCatalogo(Ejercicio ejercicio) {
        // SQLite asigna el ID teniendo en cuenta también los ejercicios retirados del catálogo.
        ContentValues valores = new ContentValues();
        valores.put("nombre", ejercicio.getNombre());
        valores.put("grupo_muscular", ejercicio.getGrupoMuscular());
        long id = getWritableDatabase().insertOrThrow("ejercicios", null, valores);
        ejercicio.setId((int) id);
    }

    public void editarEjercicioCatalogo(Ejercicio ejercicio) {
        getWritableDatabase().execSQL("UPDATE ejercicios SET nombre = ?, grupo_muscular = ? WHERE id = ?",
                new Object[] {ejercicio.getNombre(), ejercicio.getGrupoMuscular(), ejercicio.getId()});
    }

    public void eliminarEjercicioCatalogo(Ejercicio ejercicio) {
        // Conserva la referencia de las sesiones que ya utilizaron este ejercicio.
        getWritableDatabase().execSQL("UPDATE ejercicios SET activo = 0 WHERE id = ?",
                new Object[] {ejercicio.getId()});
    }

    public void guardarEjercicio(Entrenamiento sesion, Ejercicio ejercicio, boolean nuevo) {
        SQLiteDatabase db = getWritableDatabase();
        long id;
        EjercicioEntrenamiento añadido;
        db.beginTransaction();
        try {
            if (nuevo) {
                guardarEjercicioCatalogo(ejercicio);
            }
            sesion.añadirEjercicioDelCatalogo(ejercicio);
            añadido = sesion.obtenerEjercicio(sesion.getEjercicios().size());
            ContentValues valores = new ContentValues();
            valores.put("entrenamiento_id", sesion.getId());
            valores.put("ejercicio_id", ejercicio.getId());
            valores.put("nombre", ejercicio.getNombre());
            valores.put("grupo_muscular", ejercicio.getGrupoMuscular());
            valores.put("orden", añadido.getOrden());
            valores.put("superset", añadido.getNumeroSuperset());
            id = db.insertOrThrow("ejercicios_entrenamiento", null, valores);
            db.setTransactionSuccessful();
        } finally {
            db.endTransaction();
        }
        ids.put(añadido, id);
    }

    public void editarEjercicio(Entrenamiento sesion, EjercicioEntrenamiento ejercicio, boolean cambioOrden) {
        SQLiteDatabase db = getWritableDatabase();
        Ejercicio copia = ejercicio.getEjercicio();
        db.beginTransaction();
        try {
            db.execSQL("UPDATE ejercicios_entrenamiento SET ejercicio_id = ?, nombre = ?, grupo_muscular = ? "
                            + "WHERE id = ?",
                    new Object[] {copia.getId(), copia.getNombre(), copia.getGrupoMuscular(), ids.get(ejercicio)});
            if (cambioOrden) {
                actualizarOrden(db, sesion);
            }
            db.setTransactionSuccessful();
        } finally {
            db.endTransaction();
        }
    }

    public void eliminarEjercicio(Entrenamiento sesion, EjercicioEntrenamiento ejercicio) {
        SQLiteDatabase db = getWritableDatabase();
        db.beginTransaction();
        try {
            // ON DELETE CASCADE elimina las series de esta aparición.
            db.execSQL("DELETE FROM ejercicios_entrenamiento WHERE id = ?", new Object[] {ids.get(ejercicio)});
            actualizarOrden(db, sesion);
            db.setTransactionSuccessful();
        } finally {
            db.endTransaction();
        }
        ids.remove(ejercicio);
    }

    public void guardarSerie(EjercicioEntrenamiento ejercicio, Serie serie) {
        getWritableDatabase().execSQL("INSERT INTO series "
                        + "(ejercicio_entrenamiento_id, numero, peso, repeticiones, descanso) VALUES (?, ?, ?, ?, ?)",
                new Object[] {ids.get(ejercicio), serie.getNumero(), serie.getPeso(),
                        serie.getRepeticiones(), serie.getTiempoDescanso()});
    }

    public void editarSerie(EjercicioEntrenamiento ejercicio, Serie serie) {
        getWritableDatabase().execSQL("UPDATE series SET peso = ?, repeticiones = ?, descanso = ? "
                        + "WHERE ejercicio_entrenamiento_id = ? AND numero = ?",
                new Object[] {serie.getPeso(), serie.getRepeticiones(), serie.getTiempoDescanso(),
                        ids.get(ejercicio), serie.getNumero()});
    }

    public void eliminarSerie(EjercicioEntrenamiento ejercicio, int numero) {
        SQLiteDatabase db = getWritableDatabase();
        long id = ids.get(ejercicio);
        db.beginTransaction();
        try {
            db.execSQL("DELETE FROM series WHERE ejercicio_entrenamiento_id = ? AND numero = ?",
                    new Object[] {id, numero});
            // Cada serie ocupa el hueco que ha dejado la anterior, sin repetir la clave.
            for (int i = numero; i <= ejercicio.obtenerCantidadSeries(); i++) {
                db.execSQL("UPDATE series SET numero = ? WHERE ejercicio_entrenamiento_id = ? AND numero = ?",
                        new Object[] {i, id, i + 1});
            }
            db.setTransactionSuccessful();
        } finally {
            db.endTransaction();
        }
    }

    public void guardarOrden(Entrenamiento sesion) {
        SQLiteDatabase db = getWritableDatabase();
        db.beginTransaction();
        try {
            actualizarOrden(db, sesion);
            db.setTransactionSuccessful();
        } finally {
            db.endTransaction();
        }
    }

    private void actualizarOrden(SQLiteDatabase db, Entrenamiento sesion) {
        // Tras borrar un ejercicio, la última posición antigua puede ser una más que el tamaño actual.
        int desplazamiento = sesion.getEjercicios().size() + 1;
        db.execSQL("UPDATE ejercicios_entrenamiento SET orden = orden + ? WHERE entrenamiento_id = ?",
                new Object[] {desplazamiento, sesion.getId()});
        for (EjercicioEntrenamiento ejercicio : sesion.getEjercicios()) {
            db.execSQL("UPDATE ejercicios_entrenamiento SET orden = ?, superset = ? WHERE id = ?",
                    new Object[] {ejercicio.getOrden(), ejercicio.getNumeroSuperset(), ids.get(ejercicio)});
        }
    }
}
