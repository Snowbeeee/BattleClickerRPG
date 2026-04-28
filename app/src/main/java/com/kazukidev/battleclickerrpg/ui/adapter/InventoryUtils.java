package com.kazukidev.battleclickerrpg.ui.adapter;

import android.content.Context;
import com.kazukidev.battleclickerrpg.R;
import java.text.Normalizer;

public class InventoryUtils {

    public static String getNombreTraducido(Context context, String nombreOriginal, String tipo) {
        if (nombreOriginal == null) return "";

        // 1. Limpieza base: quitar acentos y pasar a minúsculas
        String baseSlug = Normalizer.normalize(nombreOriginal, Normalizer.Form.NFD)
                .replaceAll("\\p{InCombiningDiacriticalMarks}+", "") // Quita tildes
                .toLowerCase()
                .trim();

        String prefix;
        if ("equipamiento".equals(tipo)) {
            prefix = "eq_";
        } else if ("habilidad".equals(tipo)) {
            prefix = "skill_"; // Asegúrate que coincida con tu XML
        } else {
            prefix = "item_";
        }

        // --- INTENTO 1: Conversión directa (con "de", "del", etc.) ---
        // Ejemplo: "Filo del Brote" -> "eq_filo_del_brote"
        String slug1 = baseSlug.replace(" ", "_");
        int resId1 = getResId(context, prefix + slug1);
        if (resId1 != 0) {
            return context.getString(resId1);
        }

        // --- INTENTO 2: Quitando preposiciones (para casos como Armadura Bosque Sombrio) ---
        // Ejemplo: "Armadura del Bosque Sombrío" -> "eq_armadura_bosque_sombrio"
        String slug2 = baseSlug
                .replaceAll("\\b(de|del|el|la|los|las|y|en)\\b", "") // Quita palabras comunes
                .replaceAll("\\s+", "_") // Convierte espacios restantes a guiones
                .replaceAll("^_+|_+$", ""); // Quita guiones al inicio o final si quedaron

        int resId2 = getResId(context, prefix + slug2);
        if (resId2 != 0) {
            return context.getString(resId2);
        }

        // Si fallan ambos, devuelve el original
        return nombreOriginal;
    }

    // Método auxiliar para buscar el ID de forma segura
    private static int getResId(Context context, String key) {
        return context.getResources().getIdentifier(key, "string", context.getPackageName());
    }

    // ... (Mantén el resto de tus métodos getStatsTexto, etc.)
    public static String getStatsTexto(Context context, int vida, int mana, int ataque, int defensa, int velocidad, int critico) {
        StringBuilder sb = new StringBuilder();
        appendStat(sb, context, R.string.stat_ataque, ataque);
        appendStat(sb, context, R.string.stat_defensa, defensa);
        appendStat(sb, context, R.string.stat_vida_max, vida);
        appendStat(sb, context, R.string.stat_mana_max, mana);
        appendStat(sb, context, R.string.stat_vel_ataque, velocidad);
        appendStat(sb, context, R.string.stat_critico, critico);
        if (sb.length() == 0) return "";
        sb.setLength(sb.length() - 1);
        return sb.toString();
    }

    private static void appendStat(StringBuilder sb, Context context, int resId, int valor) {
        if (valor > 0) {
            sb.append(context.getString(resId, valor)).append("\n");
        }
    }
}