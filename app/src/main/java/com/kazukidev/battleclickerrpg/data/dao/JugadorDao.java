package com.kazukidev.battleclickerrpg.data.dao;

import android.content.ContentValues;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.util.Log;

import com.kazukidev.battleclickerrpg.core.component.EquipmentComponent;
import com.kazukidev.battleclickerrpg.core.component.EquipmentSlot;
import com.kazukidev.battleclickerrpg.core.component.HabilidadJugadorComponent;
import com.kazukidev.battleclickerrpg.core.component.ItemJugadorComponent;
import com.kazukidev.battleclickerrpg.core.component.PasivasJugadorComponent;
import com.kazukidev.battleclickerrpg.core.component.StatsComponent;
import com.kazukidev.battleclickerrpg.core.entity.Equipment;
import com.kazukidev.battleclickerrpg.core.entity.Habilidad;
import com.kazukidev.battleclickerrpg.core.entity.Item;
import com.kazukidev.battleclickerrpg.core.entity.Jugador;
import com.kazukidev.battleclickerrpg.core.stats.BaseStats;
import com.kazukidev.battleclickerrpg.data.contract.AtaqueNivelContract;
import com.kazukidev.battleclickerrpg.data.contract.BaseStatsDefContract;
import com.kazukidev.battleclickerrpg.data.contract.DefensaNivelContract;
import com.kazukidev.battleclickerrpg.data.contract.JugadorContract;
import com.kazukidev.battleclickerrpg.data.contract.JugadorEquipmentContract;
import com.kazukidev.battleclickerrpg.data.contract.JugadorEquipmentEquipadoContract;
import com.kazukidev.battleclickerrpg.data.contract.JugadorHabilidadContract;
import com.kazukidev.battleclickerrpg.data.contract.JugadorHabilidadEquipadaContract;
import com.kazukidev.battleclickerrpg.data.contract.JugadorItemContract;
import com.kazukidev.battleclickerrpg.data.contract.JugadorItemEquipadoContract;
import com.kazukidev.battleclickerrpg.data.contract.JugadorPasivasContract;
import com.kazukidev.battleclickerrpg.data.contract.JugadorStatNivelContract;
import com.kazukidev.battleclickerrpg.data.contract.NivelDefContract;
import com.kazukidev.battleclickerrpg.data.contract.VelocidadNivelContract;
import com.kazukidev.battleclickerrpg.data.model.EquipmentDefModel;
import com.kazukidev.battleclickerrpg.data.model.HabilidadDefModel;
import com.kazukidev.battleclickerrpg.data.model.ItemDefModel;
import com.kazukidev.battleclickerrpg.data.model.BaseStatsDefModel;
import com.kazukidev.battleclickerrpg.data.model.JugadorModel;
import com.kazukidev.battleclickerrpg.data.model.JugadorPasivasModel;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class JugadorDao {

    private final SQLiteDatabase db;

    public JugadorDao(SQLiteDatabase db) {
        this.db = db;
        verificarTablas();
    }

    private void verificarTablas() {
        try {
            db.execSQL("CREATE TABLE IF NOT EXISTS jugador_pasivas (" +
                    "_id INTEGER PRIMARY KEY AUTOINCREMENT," +
                    "jugador_id INTEGER," +
                    "auto_area_nivel INTEGER DEFAULT 0," +
                    "doble_golpe_nivel INTEGER DEFAULT 0," +
                    "reduccion_cd_nivel INTEGER DEFAULT 0," +
                    "reduccion_mana_nivel INTEGER DEFAULT 0)");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }


    // ==========================================
    //   MÉTODOS PARA GESTIÓN DE PARTIDAS
    // ==========================================

    public List<JugadorModel> obtenerTodasLasPartidas() {
        List<JugadorModel> lista = new ArrayList<>();
        // Ordenamos por ID ascendente, máximo 4
        Cursor c = db.query(JugadorContract.TABLE, null, null, null, null, null, JugadorContract.COL_ID + " ASC", "4");

        if (c.moveToFirst()) {
            do {
                lista.add(mapCursorToModel(c));
            } while (c.moveToNext());
        }
        c.close();
        return lista;
    }

    // ======================
    // Devuelve el ID de la nueva partida
    // ======================
    public long crearNuevaPartida() {
        long nuevoId = -1;
        db.beginTransaction();
        try {
            // 1. Insertar Jugador
            ContentValues cvJugador = new ContentValues();
            cvJugador.put(JugadorContract.COL_NIVEL, 1);
            cvJugador.put(JugadorContract.COL_ORO, 0);
            cvJugador.put(JugadorContract.COL_EXP_ACTUAL, 0);
            cvJugador.put(JugadorContract.COL_FASE_DESBLOQUEADA, 1);

            nuevoId = db.insert(JugadorContract.TABLE, null, cvJugador);

            if (nuevoId != -1) {
                //2. Insertar slots de las tablas jugador_x_equipado

                // jugador_equipment_equipado
                ContentValues cvSlotsEquipamiento = new ContentValues();
                for(int i = 1; i <= 4; i++) {
                    cvSlotsEquipamiento.put(JugadorEquipmentEquipadoContract.COL_JUGADOR_ID, nuevoId);
                    cvSlotsEquipamiento.putNull(JugadorEquipmentEquipadoContract.COL_EQUIPMENT_ID);

                    if(i==1){
                        cvSlotsEquipamiento.put(JugadorEquipmentEquipadoContract.COL_SLOT, "PECHERA");
                    }
                    else if(i==2){
                        cvSlotsEquipamiento.put(JugadorEquipmentEquipadoContract.COL_SLOT, "PANTALON");
                    }
                    else if(i==3){
                        cvSlotsEquipamiento.put(JugadorEquipmentEquipadoContract.COL_SLOT, "ANILLO");
                    }
                    else {
                        cvSlotsEquipamiento.put(JugadorEquipmentEquipadoContract.COL_SLOT, "ARMA");
                    }

                    db.insert(JugadorEquipmentEquipadoContract.TABLE, null, cvSlotsEquipamiento);
                }

                // jugador_habilidad_equipada
                ContentValues cvSlotsHabilidades = new ContentValues();
                for(int i = 1; i <= 2; i++) {
                    cvSlotsHabilidades.put(JugadorHabilidadEquipadaContract.COL_JUGADOR_ID, nuevoId);
                    cvSlotsHabilidades.putNull(JugadorHabilidadEquipadaContract.COL_HABILIDAD_ID);

                    if(i==1){
                        cvSlotsHabilidades.put(JugadorHabilidadEquipadaContract.COL_SLOT, 1);
                    }
                    else{
                        cvSlotsHabilidades.put(JugadorHabilidadEquipadaContract.COL_SLOT, 2);
                    }

                    db.insert(JugadorHabilidadEquipadaContract.TABLE, null, cvSlotsHabilidades);
                }

                // jugador_item_equipado
                ContentValues cvSlotsItems = new ContentValues();
                for(int i = 1; i <= 2; i++) {
                    cvSlotsItems.put(JugadorItemEquipadoContract.COL_JUGADOR_ID, nuevoId);
                    cvSlotsItems.putNull(JugadorItemEquipadoContract.COL_ITEM_ID);

                    if(i==1){
                        cvSlotsItems.put(JugadorItemEquipadoContract.COL_SLOT, 1);
                    }
                    else{
                        cvSlotsItems.put(JugadorItemEquipadoContract.COL_SLOT, 2);
                    }

                    db.insert(JugadorItemEquipadoContract.TABLE, null, cvSlotsItems);
                }

                // ======================
                // CREAR PASIVAS DEL JUGADOR (nivel 0)
                // ======================
                JugadorPasivasDao pasivasDao = new JugadorPasivasDao(db);
                pasivasDao.crearPasivasParaJugador((int) nuevoId);

                // 4. Tabla de jugador_stat_nivel
                ContentValues cvStatsNivel = new ContentValues();
                cvStatsNivel.put(JugadorStatNivelContract.COL_JUGADOR_ID, nuevoId);
                cvStatsNivel.put(JugadorStatNivelContract.COL_ATAQUE_NIVEL, 1);
                cvStatsNivel.put(JugadorStatNivelContract.COL_DEFENSA_NIVEL, 1);
                cvStatsNivel.put(JugadorStatNivelContract.COL_VEL_ATAQUE_NIVEL, 1);

                db.insert(JugadorStatNivelContract.TABLE, null, cvStatsNivel);

                db.setTransactionSuccessful();
            }
        } finally {
            db.endTransaction();
        }
        return nuevoId;
    }

    public void borrarPartida(int jugadorId) {
        db.beginTransaction();
        try {
            // Borrar Jugador
            db.delete(JugadorContract.TABLE,
                    JugadorContract.COL_ID + "=?",
                    new String[]{String.valueOf(jugadorId)});

            // Borrar tablas relacionadas
            db.delete(JugadorEquipmentContract.TABLE,
                    JugadorEquipmentContract.COL_JUGADOR_ID + "=?",
                    new String[]{String.valueOf(jugadorId)});

            db.delete(JugadorEquipmentEquipadoContract.TABLE,
                    JugadorEquipmentEquipadoContract.COL_JUGADOR_ID + "=?",
                    new String[]{String.valueOf(jugadorId)});

            db.delete(JugadorHabilidadContract.TABLE,
                    JugadorHabilidadContract.COL_JUGADOR_ID + "=?",
                    new String[]{String.valueOf(jugadorId)});

            db.delete(JugadorHabilidadEquipadaContract.TABLE,
                    JugadorHabilidadEquipadaContract.COL_JUGADOR_ID + "=?",
                    new String[]{String.valueOf(jugadorId)});

            db.delete(JugadorItemContract.TABLE,
                    JugadorItemContract.COL_JUGADOR_ID + "=?",
                    new String[]{String.valueOf(jugadorId)});

            db.delete(JugadorItemEquipadoContract.TABLE,
                    JugadorItemEquipadoContract.COL_JUGADOR_ID + "=?",
                    new String[]{String.valueOf(jugadorId)});

            db.delete(
                    JugadorPasivasContract.TABLE_NAME,
                    JugadorPasivasContract.COLUMN_JUGADOR_ID + "=?",
                    new String[]{String.valueOf(jugadorId)}
            );

            db.delete(JugadorStatNivelContract.TABLE,
                    JugadorStatNivelContract.COL_JUGADOR_ID + "=?",
                    new String[]{String.valueOf(jugadorId)});


            db.setTransactionSuccessful();
        } finally {
            db.endTransaction();
        }
    }

    // Helper ligero para obtener solo datos básicos (para SeleccionarNivelActivity)
    public JugadorModel getDatosJugador(int jugadorId) {
        return getJugador(jugadorId);
    }

    // ======================
    // MÉTODO PRINCIPAL (JUEGO)
    // ======================
    public Jugador buildJugador(int jugadorId) {

        JugadorModel jugadorModel = getJugador(jugadorId);
        BaseStatsDefModel baseStatsModel = getBaseStats();

        BaseStats baseStats = new BaseStats(
                getValorPorNivelEstadistica(jugadorId, "vida"),
                getValorPorNivelEstadistica(jugadorId, "mana"),
                getValorPorNivelEstadistica(jugadorId, "ataque"),
                getValorPorNivelEstadistica(jugadorId, "defensa"),
                getValorPorNivelEstadistica(jugadorId, "velocidad"),
                baseStatsModel.critico,
                baseStatsModel.danioCritico,
                baseStatsModel.punteria,
                baseStatsModel.esquiva,
                baseStatsModel.vidaRegen,
                baseStatsModel.manaRegen
        );

        // ======================
        // CARGAR HABILIDADES
        // ======================
        HabilidadJugadorComponent habilidadesComponent = new HabilidadJugadorComponent();
        JugadorHabilidadEquipadaDao equipadaDao = new JugadorHabilidadEquipadaDao(db);
        HabilidadDefDao habilidadDefDao = new HabilidadDefDao(db);
        JugadorHabilidadDao jugadorHabilidadDao = new JugadorHabilidadDao(db);


        Map<Integer, Integer> equipadas = equipadaDao.getEquipadas(jugadorId);

        for (int slot : equipadas.keySet()) {
            int habilidadId = equipadas.get(slot);
            HabilidadDefModel def = habilidadDefDao.getById(habilidadId);
            if (def == null) continue;

            Habilidad habilidad = new Habilidad(
                    def.id, def.nombre, def.tipo,
                    jugadorHabilidadDao.getValorHabilidadSegunNivel(jugadorId, def.id), //valor
                    def.duracionMs, def.cooldownMs, def.esArea, def.animKey, def.soundKey, def.manaCost
            );
            habilidadesComponent.addHabilidad(habilidad);
        }

        // ======================
        // CARGAR ITEMS
        // ======================
        ItemJugadorComponent itemsComponent = new ItemJugadorComponent();
        JugadorItemEquipadoDao equipadoDao = new JugadorItemEquipadoDao(db);
        JugadorItemDao cantidadDao = new JugadorItemDao(db);
        ItemDefDao itemDefDao = new ItemDefDao(db);

        Map<Integer, Integer> equipados = equipadoDao.getItemsEquipados(jugadorId);

        for (int slot : equipados.keySet()) {
            int itemId = equipados.get(slot);
            ItemDefModel def = itemDefDao.getById(itemId);
            if (def == null) continue;

            int cantidad = cantidadDao.getCantidad(jugadorId, itemId);
            if (cantidad <= 0) continue;

            Item item = new Item(
                    def.id, def.nombre, def.tipo, def.valor, def.duracionMs,
                    def.cooldownMs, def.iconKey, def.animKey, def.soundKey, cantidad
            );
            itemsComponent.equiparItem(slot, item);
        }

        // ======================
        // CARGAR EQUIPO
        // ======================
        EquipmentComponent equipmentComponent = new EquipmentComponent();
        JugadorEquipmentEquipadoDao eqEquipadoDao = new JugadorEquipmentEquipadoDao(db);
        EquipmentDefDao equipmentDefDao = new EquipmentDefDao(db);

        Map<EquipmentSlot, Integer> equipoEquipado = eqEquipadoDao.getEquipado(jugadorId);

        for (Map.Entry<EquipmentSlot, Integer> entry : equipoEquipado.entrySet()) {
            EquipmentDefModel def = equipmentDefDao.getById(entry.getValue());
            if (def == null) continue;
            Equipment eq = new Equipment(def);
            equipmentComponent.equip(entry.getKey(), eq);
        }

        StatsComponent statsComponent = new StatsComponent(baseStats, equipmentComponent);

        // ======================
        // CARGAR PASIVAS
        // ======================
        JugadorPasivasDao pasivasDao = new JugadorPasivasDao(db);
        JugadorPasivasModel pasivasDb = pasivasDao.getPasivas(jugadorId);

        if (pasivasDb == null) {
            pasivasDao.crearPasivasParaJugador(jugadorId);
            pasivasDb = pasivasDao.getPasivas(jugadorId);
        }

        PasivasJugadorComponent pasivasComponent =
                new PasivasJugadorComponent(
                        pasivasDb.getAutoAreaNivel(),
                        pasivasDb.getDobleGolpeNivel(),
                        pasivasDb.getReduccionCdNivel(),
                        pasivasDb.getReduccionManaNivel()
                );

        // ======================
        // RETORNAR JUGADOR COMPLETO
        // ======================
        return new Jugador(
                jugadorModel.id,
                statsComponent,
                habilidadesComponent,
                itemsComponent,
                equipmentComponent,
                pasivasComponent,
                jugadorModel.nivel,
                jugadorModel.expActual,
                jugadorModel.oro,
                jugadorModel.faseDesbloqueada
        );
    }

    // ======================
    // MÉTODOS PRIVADOS Y MAPEO
    // ======================
    private JugadorModel getJugador(int jugadorId) {
        Cursor c = db.query(JugadorContract.TABLE, null, JugadorContract.COL_ID + "=?",
                new String[]{String.valueOf(jugadorId)}, null, null, null);

        if (!c.moveToFirst()) {
            c.close();
            throw new RuntimeException("Jugador no encontrado: " + jugadorId);
        }

        JugadorModel model = mapCursorToModel(c);
        c.close();
        return model;
    }

    private JugadorModel mapCursorToModel(Cursor c) {

        int idxFase = c.getColumnIndex(JugadorContract.COL_FASE_DESBLOQUEADA);
        int fase = (idxFase != -1) ? c.getInt(idxFase) : 1;

        return new JugadorModel(
                // ======================
                // DATOS BÁSICOS
                // ======================
                c.getInt(c.getColumnIndexOrThrow(JugadorContract.COL_ID)),
                c.getInt(c.getColumnIndexOrThrow(JugadorContract.COL_NIVEL)),
                c.getInt(c.getColumnIndexOrThrow(JugadorContract.COL_ORO)),
                c.getInt(c.getColumnIndexOrThrow(JugadorContract.COL_EXP_ACTUAL)),
                fase,

                // ======================
                // ESTADÍSTICAS GENERALES
                // ======================
                c.getInt(c.getColumnIndexOrThrow(JugadorContract.COL_INTENTOS_TOTALES)),
                c.getInt(c.getColumnIndexOrThrow(JugadorContract.COL_MUERTES_TOTALES)),
                c.getInt(c.getColumnIndexOrThrow(JugadorContract.COL_TOTAL_CLICKS)),

                // ======================
                // MEJORES TIEMPOS BOSS (ms)
                // ======================
                c.isNull(c.getColumnIndexOrThrow(JugadorContract.COL_MEJOR_TIEMPO_BOSS_10))
                        ? null
                        : c.getLong(c.getColumnIndexOrThrow(JugadorContract.COL_MEJOR_TIEMPO_BOSS_10)),

                c.isNull(c.getColumnIndexOrThrow(JugadorContract.COL_MEJOR_TIEMPO_BOSS_20))
                        ? null
                        : c.getLong(c.getColumnIndexOrThrow(JugadorContract.COL_MEJOR_TIEMPO_BOSS_20)),

                c.isNull(c.getColumnIndexOrThrow(JugadorContract.COL_MEJOR_TIEMPO_BOSS_30))
                        ? null
                        : c.getLong(c.getColumnIndexOrThrow(JugadorContract.COL_MEJOR_TIEMPO_BOSS_30)),

                c.isNull(c.getColumnIndexOrThrow(JugadorContract.COL_MEJOR_TIEMPO_BOSS_40))
                        ? null
                        : c.getLong(c.getColumnIndexOrThrow(JugadorContract.COL_MEJOR_TIEMPO_BOSS_40)),

                c.isNull(c.getColumnIndexOrThrow(JugadorContract.COL_MEJOR_TIEMPO_BOSS_50))
                        ? null
                        : c.getLong(c.getColumnIndexOrThrow(JugadorContract.COL_MEJOR_TIEMPO_BOSS_50)),

                // ======================
                // TIEMPO TOTAL JUGADO
                // ======================
                c.getLong(c.getColumnIndexOrThrow(JugadorContract.COL_TIEMPO_JUGADO))
        );
    }


    private BaseStatsDefModel getBaseStats() {

        BaseStatsDefModel model = null;

        Cursor c = db.query(
                BaseStatsDefContract.TABLE,
                null,
                null,
                null,
                null,
                null,
                null
        );
        if (c.moveToFirst()) {
            model = new BaseStatsDefModel(
                    c.getFloat(c.getColumnIndexOrThrow(BaseStatsDefContract.COL_CRITICO)),
                    c.getFloat(c.getColumnIndexOrThrow(BaseStatsDefContract.COL_DANIO_CRITICO)),
                    c.getFloat(c.getColumnIndexOrThrow(BaseStatsDefContract.COL_PUNTERIA)),
                    c.getFloat(c.getColumnIndexOrThrow(BaseStatsDefContract.COL_ESQUIVA)),
                    c.getFloat(c.getColumnIndexOrThrow(BaseStatsDefContract.COL_VIDA_REGEN)),
                    c.getFloat(c.getColumnIndexOrThrow(BaseStatsDefContract.COL_MANA_REGEN))
            );
        }
        c.close();
        return model;
    }

    public void actualizarNivelYExp(int jugadorId, int nivel, int exp) {
        ContentValues cv = new ContentValues();
        cv.put(JugadorContract.COL_NIVEL, nivel);
        cv.put(JugadorContract.COL_EXP_ACTUAL, exp);

        db.update(JugadorContract.TABLE, cv,
                JugadorContract.COL_ID + "=?",
                new String[]{String.valueOf(jugadorId)});
    }

    public void actualizarOro(int jugadorId, int oro) {
        db.execSQL(
                "UPDATE " + JugadorContract.TABLE +
                        " SET " + JugadorContract.COL_ORO + " = " +
                        JugadorContract.COL_ORO + " + ? " +
                        "WHERE " + JugadorContract.COL_ID + " = ?",
                new Object[]{ oro, jugadorId }
        );
    }

    public void setOro(int jugadorId, int oro){
        db.execSQL(
                "UPDATE " + JugadorContract.TABLE +
                        " SET " + JugadorContract.COL_ORO + " = ? " +
                        "WHERE " + JugadorContract.COL_ID + " = ?",
                new Object[]{ oro, jugadorId }
        );
    }

    public void incrementarFaseDesbloqueada(int jugadorId) {
        db.execSQL(
                "UPDATE " + JugadorContract.TABLE +
                        " SET " + JugadorContract.COL_FASE_DESBLOQUEADA +
                        " = " + JugadorContract.COL_FASE_DESBLOQUEADA + " + 1 " +
                        "WHERE " + JugadorContract.COL_ID + " = ?",
                new Object[]{ jugadorId }
        );
    }

    // Clase auxiliar para devolver las listas separadas
    public static class ResumenVisual {
        public List<String> equipo = new ArrayList<>();
        public List<String> habilidades = new ArrayList<>();
        public List<String> items = new ArrayList<>();

        public boolean estaVacio() {
            return equipo.isEmpty() && habilidades.isEmpty() && items.isEmpty();
        }
    }

    public ResumenVisual obtenerIconosResumen(int jugadorId) {
        ResumenVisual resumen = new ResumenVisual();

        JugadorEquipmentEquipadoDao equipDao = new JugadorEquipmentEquipadoDao(db);
        EquipmentDefDao equipDefDao = new EquipmentDefDao(db);
        JugadorHabilidadEquipadaDao skillDao = new JugadorHabilidadEquipadaDao(db);
        HabilidadDefDao skillDefDao = new HabilidadDefDao(db);
        JugadorItemEquipadoDao itemDao = new JugadorItemEquipadoDao(db);
        ItemDefDao itemDefDao = new ItemDefDao(db);

        // 1. EQUIPAMIENTO (Armaduras, Armas)
        Map<EquipmentSlot, Integer> equipo = equipDao.getEquipado(jugadorId);
        for (int idDef : equipo.values()) {
            EquipmentDefModel def = equipDefDao.getById(idDef);
            if (def != null) {
                resumen.equipo.add(def.iconKey);
            }
        }

        // 2. HABILIDADES
        Map<Integer, Integer> skills = skillDao.getEquipadas(jugadorId);
        for (int idDef : skills.values()) {
            HabilidadDefModel def = skillDefDao.getById(idDef);
            if (def != null) {
                resumen.habilidades.add(def.iconKey);
            }
        }

        // 3. ITEMS (Pociones, etc.)
        Map<Integer, Integer> items = itemDao.getItemsEquipados(jugadorId);
        for (int idDef : items.values()) {
            ItemDefModel def = itemDefDao.getById(idDef);
            if (def != null) {
                resumen.items.add(def.iconKey);
            }
        }

        return resumen;
    }

    // ======================
    // MÉTODOS DE ESTADÍSTICAS
    // ======================

    private int getValorPorNivelEstadistica(int jugadorId, String estadistica){
        JugadorStatNivelDao jugadorStatNivelDao = new JugadorStatNivelDao(db);
        int nivel = 0;
        int valor = 0;

        switch(estadistica){
            case "ataque":
                try (Cursor c = db.query(
                        JugadorStatNivelContract.TABLE,
                        new String[]{JugadorStatNivelContract.COL_ATAQUE_NIVEL},
                        JugadorStatNivelContract.COL_JUGADOR_ID + " = ?",
                        new String[]{String.valueOf(jugadorId)},
                        null, null, null)) {
                    if (c.moveToFirst()) nivel = c.getInt(0);
                }
                break;
            case "defensa":
                try (Cursor c = db.query(
                        JugadorStatNivelContract.TABLE,
                        new String[]{JugadorStatNivelContract.COL_DEFENSA_NIVEL},
                        JugadorStatNivelContract.COL_JUGADOR_ID + " = ?",
                        new String[]{String.valueOf(jugadorId)},
                        null, null, null)) {
                    if (c.moveToFirst()) nivel = c.getInt(0);
                }
                break;
            case "velocidad":
                try (Cursor c = db.query(
                        JugadorStatNivelContract.TABLE,
                        new String[]{JugadorStatNivelContract.COL_VEL_ATAQUE_NIVEL},
                        JugadorStatNivelContract.COL_JUGADOR_ID + " = ?",
                        new String[]{String.valueOf(jugadorId)},
                        null, null, null)) {
                    if (c.moveToFirst()) nivel = c.getInt(0);
                }
                break;
            case "vida":
            case "mana":
                try (Cursor c = db.query(
                        JugadorContract.TABLE,
                        new String[]{JugadorContract.COL_NIVEL},
                        JugadorContract.COL_ID + " = ?",
                        new String[]{String.valueOf(jugadorId)},
                        null, null, null)) {
                    if (c.moveToFirst()) nivel = c.getInt(0);
                }
                break;
        }

        valor = getValorPorNivel(jugadorId,nivel,estadistica);
        return valor;
    }

    public int getValorPorNivel(int jugadorId, int nivel, String estadistica){
        int valor = 0;
        switch(estadistica){
            case "ataque":
                try (Cursor c = db.query(
                        AtaqueNivelContract.TABLE,
                        new String[]{AtaqueNivelContract.COL_VALOR},
                        AtaqueNivelContract.COL_NIVEL + "=?",
                        new String[]{String.valueOf(nivel)},
                        null, null, null)) {
                    if (c.moveToFirst()) valor = c.getInt(c.getColumnIndexOrThrow(AtaqueNivelContract.COL_VALOR));
                }
                break;
            case "defensa":
                try (Cursor c = db.query(
                        DefensaNivelContract.TABLE,
                        new String[]{DefensaNivelContract.COL_VALOR},
                        DefensaNivelContract.COL_NIVEL + "=?",
                        new String[]{String.valueOf(nivel)},
                        null, null, null)) {
                    if (c.moveToFirst()) valor = c.getInt(c.getColumnIndexOrThrow(DefensaNivelContract.COL_VALOR));
                }
                break;
            case "velocidad":
                try (Cursor c = db.query(
                        VelocidadNivelContract.TABLE,
                        new String[]{VelocidadNivelContract.COL_VALOR},
                        VelocidadNivelContract.COL_NIVEL + "=?",
                        new String[]{String.valueOf(nivel)},
                        null, null, null)) {
                    if (c.moveToFirst()) valor = c.getInt(c.getColumnIndexOrThrow(VelocidadNivelContract.COL_VALOR));
                }
                break;
            case "vida":
                try (Cursor c = db.query(
                        NivelDefContract.TABLE,
                        new String[]{NivelDefContract.COL_VIDA_MAX},
                        NivelDefContract.COL_NIVEL + "=?",
                        new String[]{String.valueOf(nivel)},
                        null, null, null)) {
                    if (c.moveToFirst()) valor = c.getInt(c.getColumnIndexOrThrow(NivelDefContract.COL_VIDA_MAX));
                }
                break;
            case "mana":
                try (Cursor c = db.query(
                        NivelDefContract.TABLE,
                        new String[]{NivelDefContract.COL_MANA_MAX},
                        NivelDefContract.COL_NIVEL + "=?",
                        new String[]{String.valueOf(nivel)},
                        null, null, null)) {
                    if (c.moveToFirst()) valor = c.getInt(c.getColumnIndexOrThrow(NivelDefContract.COL_MANA_MAX));
                }
                break;
        }
        return valor;
    }

    // ==========================================
    // HELPER PARA OBTENER NIVELES DE STATS
    // ==========================================
    public static class NivelesStats {
        public int vida; // Suele ser el nivel del jugador
        public int mana; // Suele ser el nivel del jugador
        public int ataque;
        public int defensa;
        public int velocidad;
    }

    public NivelesStats obtenerNivelesDeStats(int jugadorId) {
        NivelesStats n = new NivelesStats();

        // 1. Vida y Maná (Basados en nivel de jugador según tu lógica anterior)
        try (Cursor c = db.query(JugadorContract.TABLE, new String[]{JugadorContract.COL_NIVEL},
                JugadorContract.COL_ID + "=?", new String[]{String.valueOf(jugadorId)}, null, null, null)) {
            if (c.moveToFirst()) {
                int nivelJugador = c.getInt(0);
                n.vida = nivelJugador;
                n.mana = nivelJugador;
            }
        }

        // 2. Stats específicas (Ataque, Defensa, Vel)
        try (Cursor c = db.query(JugadorStatNivelContract.TABLE,
                new String[]{
                        JugadorStatNivelContract.COL_ATAQUE_NIVEL,
                        JugadorStatNivelContract.COL_DEFENSA_NIVEL,
                        JugadorStatNivelContract.COL_VEL_ATAQUE_NIVEL
                },
                JugadorStatNivelContract.COL_JUGADOR_ID + "=?",
                new String[]{String.valueOf(jugadorId)}, null, null, null)) {

            if (c.moveToFirst()) {
                n.ataque = c.getInt(0);
                n.defensa = c.getInt(1);
                n.velocidad = c.getInt(2);
            }
        }
        return n;
    }

    public void incrementarIntentos(int jugadorId) {
        db.execSQL(
                "UPDATE " + JugadorContract.TABLE +
                        " SET " + JugadorContract.COL_INTENTOS_TOTALES + " = " +
                        JugadorContract.COL_INTENTOS_TOTALES + " + 1 " +
                        "WHERE " + JugadorContract.COL_ID + " = ?",
                new Object[]{jugadorId}
        );
    }

    public int getTotalIntentos(int jugadorId) {

        Cursor c = db.rawQuery(
                "SELECT " + JugadorContract.COL_INTENTOS_TOTALES +
                        " FROM " + JugadorContract.TABLE +
                        " WHERE " + JugadorContract.COL_ID + " = ?",
                new String[]{String.valueOf(jugadorId)}
        );

        int valor = 0;
        if (c.moveToFirst()) valor = c.getInt(0);
        c.close();

        return valor;
    }



    public void incrementarMuertes(int jugadorId) {
        db.execSQL(
                "UPDATE " + JugadorContract.TABLE +
                        " SET " + JugadorContract.COL_MUERTES_TOTALES + " = " +
                        JugadorContract.COL_MUERTES_TOTALES + " + 1 " +
                        "WHERE " + JugadorContract.COL_ID + " = ?",
                new Object[]{jugadorId}
        );
    }



    public void sumarClicks(int jugadorId, int cantidad) {
        db.execSQL(
                "UPDATE " + JugadorContract.TABLE +
                        " SET " + JugadorContract.COL_TOTAL_CLICKS + " = " +
                        JugadorContract.COL_TOTAL_CLICKS + " + ? " +
                        "WHERE " + JugadorContract.COL_ID + " = ?",
                new Object[]{cantidad, jugadorId}
        );
    }

    public int getTotalMuertes(int jugadorId) {

        Cursor c = db.rawQuery(
                "SELECT " + JugadorContract.COL_MUERTES_TOTALES +
                        " FROM " + JugadorContract.TABLE +
                        " WHERE " + JugadorContract.COL_ID + " = ?",
                new String[]{String.valueOf(jugadorId)}
        );

        int valor = 0;
        if (c.moveToFirst()) valor = c.getInt(0);
        c.close();

        return valor;
    }


    public int getTotalClicks(int jugadorId) {
        Cursor c = db.rawQuery(
                "SELECT " + JugadorContract.COL_TOTAL_CLICKS +
                        " FROM " + JugadorContract.TABLE +
                        " WHERE " + JugadorContract.COL_ID + " = ?",
                new String[]{String.valueOf(jugadorId)}
        );

        int valor = 0;
        if (c.moveToFirst()) valor = c.getInt(0);
        c.close();
        return valor;
    }


    public void sumarTiempoJugado(int jugadorId, long tiempoMs) {
        db.execSQL(
                "UPDATE " + JugadorContract.TABLE +
                        " SET " + JugadorContract.COL_TIEMPO_JUGADO +
                        " = " + JugadorContract.COL_TIEMPO_JUGADO + " + ? " +
                        "WHERE " + JugadorContract.COL_ID + " = ?",
                new Object[]{tiempoMs, jugadorId}
        );
    }

    public long getTiempoJugado(int jugadorId) {
        long tiempo = 0;
        try (Cursor c = db.rawQuery(
                "SELECT " + JugadorContract.COL_TIEMPO_JUGADO +
                        " FROM " + JugadorContract.TABLE +
                        " WHERE " + JugadorContract.COL_ID + " = ?",
                new String[]{String.valueOf(jugadorId)}
        )) {
            if (c.moveToFirst()) tiempo = c.getLong(0);
        }
        return tiempo;
    }


    public void actualizarMejorTiempoBoss(int jugadorId, int bossNivel, long tiempoMs) {

        String columna;

        switch (bossNivel) {
            case 10: columna = JugadorContract.COL_MEJOR_TIEMPO_BOSS_10; break;
            case 20: columna = JugadorContract.COL_MEJOR_TIEMPO_BOSS_20; break;
            case 30: columna = JugadorContract.COL_MEJOR_TIEMPO_BOSS_30; break;
            case 40: columna = JugadorContract.COL_MEJOR_TIEMPO_BOSS_40; break;
            case 50: columna = JugadorContract.COL_MEJOR_TIEMPO_BOSS_50; break;
            default: return; // no es boss
        }

        // Obtener tiempo actual
        Long tiempoActual = null;
        try (Cursor c = db.rawQuery(
                "SELECT " + columna + " FROM jugador WHERE id = ?",
                new String[]{String.valueOf(jugadorId)}
        )) {
            if (c.moveToFirst() && !c.isNull(0)) {
                tiempoActual = c.getLong(0);
            }
        }

        // Si no existe o es mejor → actualizar
        if (tiempoActual == null || tiempoMs < tiempoActual) {
            ContentValues cv = new ContentValues();
            cv.put(columna, tiempoMs);

            db.update(
                    JugadorContract.TABLE,
                    cv,
                    JugadorContract.COL_ID + "=?",
                    new String[]{String.valueOf(jugadorId)}
            );
        }
    }

    public Long getMejorTiempoBoss(int jugadorId, int bossNivel) {

        String columna;

        switch (bossNivel) {
            case 10: columna = JugadorContract.COL_MEJOR_TIEMPO_BOSS_10; break;
            case 20: columna = JugadorContract.COL_MEJOR_TIEMPO_BOSS_20; break;
            case 30: columna = JugadorContract.COL_MEJOR_TIEMPO_BOSS_30; break;
            case 40: columna = JugadorContract.COL_MEJOR_TIEMPO_BOSS_40; break;
            case 50: columna = JugadorContract.COL_MEJOR_TIEMPO_BOSS_50; break;
            default: return null;
        }

        Long tiempo = null;

        try (Cursor c = db.rawQuery(
                "SELECT " + columna + " FROM " + JugadorContract.TABLE +
                        " WHERE " + JugadorContract.COL_ID + " = ?",
                new String[]{String.valueOf(jugadorId)}
        )) {
            if (c.moveToFirst() && !c.isNull(0)) {
                tiempo = c.getLong(0);
            }
        }

        return tiempo;
    }
}