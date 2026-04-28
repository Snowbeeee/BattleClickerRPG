package com.kazukidev.battleclickerrpg.data;

import android.content.Context;
import android.content.SharedPreferences;
import android.content.res.Configuration;

import java.util.Locale;

public class AjustesManager {

    private static final String PREFS = "ajustes";
    private static final String KEY_MUSICA = "musica";
    private static final String KEY_EFECTOS = "efectos";
    private static final String KEY_IDIOMA = "idioma";

    public static void guardarMusica(Context context, int valor) {
        prefs(context).edit().putInt(KEY_MUSICA, valor).apply();
    }

    public static void guardarEfectos(Context context, int valor) {
        prefs(context).edit().putInt(KEY_EFECTOS, valor).apply();
    }

    public static void guardarIdioma(Context context, String idioma) {
        prefs(context).edit().putString(KEY_IDIOMA, idioma).apply();
    }

    public static int getMusica(Context context) {
        return prefs(context).getInt(KEY_MUSICA, 100);
    }

    public static int getEfectos(Context context) {
        return prefs(context).getInt(KEY_EFECTOS, 100);
    }

    public static String getIdioma(Context context) {
        return prefs(context).getString(KEY_IDIOMA, "es");
    }

    private static SharedPreferences prefs(Context context) {
        return context.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
    }

    public static Context aplicarIdioma(Context context) {
        String idioma = getIdioma(context);
        Locale locale = new Locale(idioma);
        Locale.setDefault(locale);

        Configuration config = new Configuration(context.getResources().getConfiguration());
        config.setLocale(locale);

        return context.createConfigurationContext(config);
    }


}
