package com.kazukidev.battleclickerrpg.data.sqlite;

import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;

public class GameDatabase extends SQLiteOpenHelper {

    private static final String DB_NAME = "game.db";
    private static final int DB_VERSION = 1;

    private final Context context;

    public GameDatabase(Context context) {
        super(context, DB_NAME, null, DB_VERSION);
        this.context = context;
        copiarBDsiNoExiste();
    }

    private void copiarBDsiNoExiste() {

        File dbFile = context.getDatabasePath(DB_NAME);

        if (dbFile.exists()) return;

        dbFile.getParentFile().mkdirs();

        try (InputStream is = context.getAssets().open(DB_NAME);
             OutputStream os = new FileOutputStream(dbFile)) {

            byte[] buffer = new byte[1024];
            int length;

            while ((length = is.read(buffer)) > 0) {
                os.write(buffer, 0, length);
            }

            os.flush();

        } catch (IOException e) {
            throw new RuntimeException(
                    "No se pudo copiar la BD desde assets. ¿Existe assets/game.db?", e
            );
        }
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        // NO crear tablas aquí
        // ya vienen creadas en la BD copiada
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.beginTransaction();
        try {

            if (oldVersion < 2) {
                migrarAVersion2(db);
            }

            if (oldVersion < 3) {
                migrarAVersion3(db);
            }

            db.setTransactionSuccessful();
        } finally {
            db.endTransaction();
        }
    }

    private void migrarAVersion2(SQLiteDatabase db){
        // Si creamos una version 2 iria aqui los cambios en la BD
    }

    private void migrarAVersion3(SQLiteDatabase db){
        // Si creamos una version 3 iria aqui los cambios en la BD
    }
}
