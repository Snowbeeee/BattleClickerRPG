package com.kazukidev.battleclickerrpg.ui.adapter;

public class TimeUtils {
    public static String formatearTiempo(long millis) {
        long totalSeconds = millis / 1000;

        long horas = totalSeconds / 3600;
        long minutos = (totalSeconds % 3600) / 60;
        long segundos = totalSeconds % 60;

        if (horas > 0) {
            return String.format("%d h %02d min %02d s", horas, minutos, segundos);
        } else if (minutos > 0) {
            return String.format("%d min %02d s", minutos, segundos);
        } else {
            return String.format("%d s", segundos);
        }
    }
    //long tiempoMs = jugadorDao.getTiempoJugado(jugadorId);
    //txtTiempo.setText(TimeUtils.formatearTiempo(tiempoMs));
}
