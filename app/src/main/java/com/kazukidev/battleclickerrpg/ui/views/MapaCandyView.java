package com.kazukidev.battleclickerrpg.ui.views;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.CornerPathEffect;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.PointF;
import android.graphics.RectF;
import android.util.AttributeSet;
import android.util.TypedValue;
import android.view.MotionEvent;
import android.view.View;

import androidx.annotation.Nullable;

import com.kazukidev.battleclickerrpg.R;
import com.kazukidev.battleclickerrpg.data.dao.FaseDao;
import com.kazukidev.battleclickerrpg.data.model.FaseModel;
import com.kazukidev.battleclickerrpg.data.sqlite.GameDatabase;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.concurrent.ConcurrentHashMap;

public class MapaCandyView extends View {
    // ================= BOTÓN MAPA SECRETO =================
    private RectF rectMapaSecreto;
    private boolean mostrarMapaSecreto = false;
    private Paint paintMapaSecreto;
    private Bitmap iconoMapaSecreto;

    private OnMapaSecretoListener mapaSecretoListener;
    public interface OnMapaSecretoListener {
        void onMapaSecretoClick();
    }
    public void setOnMapaSecretoListener(OnMapaSecretoListener l) {
        this.mapaSecretoListener = l;
    }

    // ==========================================
    // CONFIGURACIÓN DE FONDOS
    // ==========================================
    private final String[] NOMBRES_FONDOS = {
            "bg_mapa_zona_1", "bg_mapa_zona_2", "bg_mapa_zona_3", "bg_mapa_zona_4", "bg_mapa_zona_5"
    };

    private final int[] COLORES_FONDOS_PLACEHOLDER = {
            Color.parseColor("#C8E6C9"), Color.parseColor("#FFF9C4"),
            Color.parseColor("#E1F5FE"), Color.parseColor("#FFCCBC"), Color.parseColor("#E1BEE7")
    };

    private static boolean yaCargado = false;

    private float sizeIcono;
    private float strokeBorde;
    private float strokeRelleno;
    private static final long MAP_SEED = 777L;

    private int totalNiveles = 50;
    private int nivelDesbloqueado = 1;

    private List<PointF> puntosNiveles = new ArrayList<>();
    private Path pathCamino = new Path();

    private static Map<Integer, Bitmap> cacheIconos = new ConcurrentHashMap<>();
    private static Map<Integer, String> cacheNombres = new ConcurrentHashMap<>();
    private static Bitmap[] cacheFondosZonas;

    private boolean mapaGenerado = false;
    private int ultimoAnchoGenerado = 0;
    private RectF rectZonaReusable = new RectF();

    private Paint paintCaminoBorde, paintCaminoRelleno;
    private Paint paintBordeActual, paintBordeCompletado, paintBordeDiscreto;
    private Paint paintCandadoCuerpo, paintCandadoGancho, paintCandadoAgujero;
    private Paint paintFondoNivelBloqueado;
    private Paint paintTextoNombre, paintFondoTexto;
    private Paint paintMarcoExterior, paintFondoPlaceholder;

    private Random random = new Random();

    private OnMapLoadedListener loadedListener;
    public interface OnMapLoadedListener { void onMapLoaded(); }
    public void setOnMapLoadedListener(OnMapLoadedListener listener) { this.loadedListener = listener; }

    private OnNivelSeleccionadoListener listener;
    public interface OnNivelSeleccionadoListener { void onNivelSeleccionado(int nivel); }
    public void setOnNivelSeleccionadoListener(OnNivelSeleccionadoListener listener) { this.listener = listener; }

    public MapaCandyView(Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
        init();
    }

    public boolean isYaCargado() {
        return yaCargado;
    }

    private void init() {
        sizeIcono = dpToPx(70);
        strokeBorde = dpToPx(18);
        strokeRelleno = dpToPx(12);

        paintCaminoBorde = new Paint(Paint.ANTI_ALIAS_FLAG);
        paintCaminoBorde.setColor(Color.parseColor("#3E2723"));
        paintCaminoBorde.setStyle(Paint.Style.STROKE);
        paintCaminoBorde.setStrokeWidth(strokeBorde);
        paintCaminoBorde.setPathEffect(new CornerPathEffect(dpToPx(20)));

        paintCaminoRelleno = new Paint(Paint.ANTI_ALIAS_FLAG);
        paintCaminoRelleno.setColor(Color.parseColor("#8D6E63"));
        paintCaminoRelleno.setStyle(Paint.Style.STROKE);
        paintCaminoRelleno.setStrokeWidth(strokeRelleno);
        paintCaminoRelleno.setPathEffect(new CornerPathEffect(dpToPx(20)));

        paintBordeActual = new Paint(Paint.ANTI_ALIAS_FLAG);
        paintBordeActual.setColor(Color.parseColor("#FFD700"));
        paintBordeActual.setStyle(Paint.Style.STROKE);
        paintBordeActual.setStrokeWidth(dpToPx(5));
        paintBordeActual.setShadowLayer(dpToPx(8), 0, 0, Color.WHITE);

        paintBordeCompletado = new Paint(Paint.ANTI_ALIAS_FLAG);
        paintBordeCompletado.setColor(Color.parseColor("#43A047"));
        paintBordeCompletado.setStyle(Paint.Style.STROKE);
        paintBordeCompletado.setStrokeWidth(dpToPx(4));

        paintBordeDiscreto = new Paint(Paint.ANTI_ALIAS_FLAG);
        paintBordeDiscreto.setColor(Color.parseColor("#616161"));
        paintBordeDiscreto.setStyle(Paint.Style.STROKE);
        paintBordeDiscreto.setStrokeWidth(dpToPx(3));

        paintCandadoCuerpo = new Paint(Paint.ANTI_ALIAS_FLAG);
        paintCandadoCuerpo.setColor(Color.parseColor("#455A64"));
        paintCandadoCuerpo.setStyle(Paint.Style.FILL);
        paintCandadoCuerpo.setShadowLayer(dpToPx(2), 0, dpToPx(1), Color.BLACK);

        paintCandadoGancho = new Paint(Paint.ANTI_ALIAS_FLAG);
        paintCandadoGancho.setColor(Color.parseColor("#B0BEC5"));
        paintCandadoGancho.setStyle(Paint.Style.STROKE);
        paintCandadoGancho.setStrokeWidth(dpToPx(4));

        paintCandadoAgujero = new Paint(Paint.ANTI_ALIAS_FLAG);
        paintCandadoAgujero.setColor(Color.parseColor("#263238"));
        paintCandadoAgujero.setStyle(Paint.Style.FILL);

        paintFondoNivelBloqueado = new Paint(Paint.ANTI_ALIAS_FLAG);
        paintFondoNivelBloqueado.setColor(Color.parseColor("#263238"));
        paintFondoNivelBloqueado.setStyle(Paint.Style.FILL);

        paintTextoNombre = new Paint(Paint.ANTI_ALIAS_FLAG);
        paintTextoNombre.setColor(Color.WHITE);
        paintTextoNombre.setTextSize(dpToPx(12));
        paintTextoNombre.setTextAlign(Paint.Align.CENTER);
        paintTextoNombre.setFakeBoldText(true);

        paintFondoTexto = new Paint(Paint.ANTI_ALIAS_FLAG);
        paintFondoTexto.setColor(Color.parseColor("#CC000000"));
        paintFondoTexto.setStyle(Paint.Style.FILL);

        paintMarcoExterior = new Paint(Paint.ANTI_ALIAS_FLAG);
        paintMarcoExterior.setStyle(Paint.Style.STROKE);
        paintMarcoExterior.setColor(Color.parseColor("#2D1A12"));
        paintMarcoExterior.setStrokeWidth(dpToPx(8));
        paintMarcoExterior.setShadowLayer(dpToPx(3), 0, dpToPx(2), Color.BLACK);

        paintFondoPlaceholder = new Paint();
        paintFondoPlaceholder.setStyle(Paint.Style.FILL);

        paintMapaSecreto = new Paint(Paint.ANTI_ALIAS_FLAG);
        paintMapaSecreto.setColor(Color.parseColor("#4E342E"));
        paintMapaSecreto.setStyle(Paint.Style.FILL);
        paintMapaSecreto.setShadowLayer(dpToPx(6), 0, dpToPx(2), Color.BLACK);

        // Icono del mapa secreto
        iconoMapaSecreto = BitmapFactory.decodeResource(
                getResources(),
                R.drawable.ic_icono_corona
        );
    }

    public void setUltimoNivelDesbloqueado(int nivel) {
        this.nivelDesbloqueado = nivel;
        mostrarMapaSecreto = nivel >= 51;
        invalidate();
    }

    public void cargarDatosDeFases(Context context) {
        int screenWidth = context.getResources().getDisplayMetrics().widthPixels;
        int targetHeight = dpToPxInt(600);

        new Thread(() -> {
            try {
                // 1. CARGA DE FONDOS
                if (!yaCargado) {
                    cacheFondosZonas = new Bitmap[NOMBRES_FONDOS.length];
                    for (int i = 0; i < NOMBRES_FONDOS.length; i++) {
                        try {
                            int resId = context.getResources().getIdentifier(NOMBRES_FONDOS[i], "drawable", context.getPackageName());
                            if (resId != 0) {
                                Bitmap temp = decodeSampledBitmapFromResource(context.getResources(), resId, screenWidth, targetHeight);
                                if (temp != null) {
                                    cacheFondosZonas[i] = Bitmap.createScaledBitmap(temp, screenWidth, targetHeight, true);
                                    if (temp != cacheFondosZonas[i]) temp.recycle();
                                }
                            }
                        } catch (Exception e) { cacheFondosZonas[i] = null; }
                    }
                    yaCargado = true;
                    postInvalidate();
                }

                GameDatabase dbHelper = new GameDatabase(context);
                FaseDao faseDao = new FaseDao(dbHelper.getReadableDatabase());
                int iconSizePx = (int) sizeIcono;

                // 2. CREAR LISTA DE PRIORIDAD DE CARGA
                // Queremos cargar primero lo que el usuario ve (su nivel actual hacia atrás)
                List<Integer> ordenDeCarga = new ArrayList<>();

                // A) Prioridad Máxima: Desde el nivel actual hacia abajo (lo visible)
                for (int i = nivelDesbloqueado; i >= 1; i--) {
                    ordenDeCarga.add(i);
                }

                // B) Prioridad Baja: Los niveles futuros (aún bloqueados o fuera de pantalla)
                for (int i = nivelDesbloqueado + 1; i <= totalNiveles; i++) {
                    ordenDeCarga.add(i);
                }

                // 3. PROCESAR EN EL ORDEN INTELIGENTE
                int contadorParaRefresco = 0;

                for (int i : ordenDeCarga) {
                    try {
                        boolean huboCambios = false;

                        // --- Cargar Nombre ---
                        if (!cacheNombres.containsKey(i)) {
                            String nombreFase = "Nivel " + i;
                            int stringId = context.getResources().getIdentifier("activity_elegir_nivel_nombre_fase_" + i, "string", context.getPackageName());

                            if (stringId != 0) {
                                nombreFase = context.getString(stringId);
                            } else {
                                FaseModel fase = faseDao.getFaseById(i);
                                if (fase != null) nombreFase = fase.getNombre();
                            }
                            cacheNombres.put(i, nombreFase);
                            huboCambios = true;
                        }

                        // --- Cargar Icono ---
                        // Solo si está desbloqueado (ahorramos memoria y CPU en niveles bloqueados de esta partida)
                        if (i <= nivelDesbloqueado && !cacheIconos.containsKey(i)) {
                            FaseModel fase = faseDao.getFaseById(i);
                            int resId = R.drawable.ic_launcher_background;
                            if (fase != null) {
                                int id = context.getResources().getIdentifier(fase.getFondo(), "drawable", context.getPackageName());
                                if (id != 0) resId = id;
                            }
                            Bitmap scaled = decodeSampledBitmapFromResource(context.getResources(), resId, iconSizePx, iconSizePx);
                            if (scaled != null) {
                                cacheIconos.put(i, scaled);
                                huboCambios = true;
                            }
                        }

                        // --- EL TRUCO VISUAL ---
                        // Si hubo cambios, refrescamos.
                        // En móviles lentos, si refrescamos CADA vez, se traba la UI.
                        // Refrescamos cada 1 imagen al principio (para feedback instantáneo)
                        // y luego por lotes pequeños.
                        if (huboCambios) {
                            contadorParaRefresco++;
                            // Los primeros 5 niveles se pintan uno a uno (instantáneo)
                            // El resto se pinta en grupos de 3 para no saturar la CPU
                            if (contadorParaRefresco <= 5 || contadorParaRefresco % 3 == 0) {
                                postInvalidate();
                            }
                        }

                    } catch (Exception e) { e.printStackTrace(); }
                }
                dbHelper.close();

            } catch (Exception e) {
                e.printStackTrace();
            } finally {
                postInvalidate(); // Asegurar pintado final
                if (loadedListener != null) {
                    post(() -> loadedListener.onMapLoaded());
                }
            }
        }).start();
    }

    public static Bitmap decodeSampledBitmapFromResource(android.content.res.Resources res, int resId, int reqWidth, int reqHeight) {
        try {
            final BitmapFactory.Options options = new BitmapFactory.Options();
            options.inJustDecodeBounds = true;
            BitmapFactory.decodeResource(res, resId, options);
            options.inSampleSize = calculateInSampleSize(options, reqWidth, reqHeight);
            options.inJustDecodeBounds = false;
            options.inPreferredConfig = Bitmap.Config.RGB_565;
            return BitmapFactory.decodeResource(res, resId, options);
        } catch (Exception e) { return null; }
    }

    public static int calculateInSampleSize(BitmapFactory.Options options, int reqWidth, int reqHeight) {
        final int height = options.outHeight;
        final int width = options.outWidth;
        int inSampleSize = 1;
        if (height > reqHeight || width > reqWidth) {
            final int halfHeight = height / 2;
            final int halfWidth = width / 2;
            while ((halfHeight / inSampleSize) >= reqHeight && (halfWidth / inSampleSize) >= reqWidth) {
                inSampleSize *= 2;
            }
        }
        return inSampleSize;
    }

    @Override
    protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
        int anchoDisponible = MeasureSpec.getSize(widthMeasureSpec);

        // Si cambia el ancho, regeneramos el camino para que se adapte
        if (anchoDisponible > 0 && anchoDisponible != ultimoAnchoGenerado) {
            generarCaminoExtremo(anchoDisponible);
            ultimoAnchoGenerado = anchoDisponible;
        }

        int altoNecesario = dpToPxInt(600); // Altura mínima por defecto

        if (!puntosNiveles.isEmpty()) {
            altoNecesario = (int) (puntosNiveles.get(puntosNiveles.size() - 1).y + dpToPx(300));
        }

        // Aseguramos que el view mida AL MENOS lo mismo que la pantalla.
        int altoPantalla = getResources().getDisplayMetrics().heightPixels;
        if (altoNecesario < altoPantalla) {
            altoNecesario = altoPantalla;
        }

        setMeasuredDimension(anchoDisponible, altoNecesario);
    }

    private void generarCaminoExtremo(int anchoPantalla) {
        random.setSeed(MAP_SEED); // Semilla constante 777L
        puntosNiveles.clear();
        pathCamino.reset();

        // Calculamos el área útil real en píxeles
        float margen = sizeIcono * 1.5f;
        float anchoUtil = anchoPantalla - (margen * 2);

        // Usamos 'factorX' (de 0.0 a 1.0) para la lógica ---
        // 0.0 = Izquierda (margen), 1.0 = Derecha (anchoPantalla - margen)
        float currentFactorX = 0.5f;

        // La Y sigue siendo en píxeles porque el scroll es vertical
        float currentY = dpToPx(240);

        // Guardamos el primer punto convertido a píxeles reales
        puntosNiveles.add(new PointF(margen + (currentFactorX * anchoUtil), currentY));

        // --- 1. GENERACIÓN AUTOMÁTICA NORMALIZADA ---
        for (int i = 1; i < totalNiveles; i++) {
            // Recuperamos el factor X del nivel anterior
            PointF puntoAnteriorReal = puntosNiveles.get(i - 1);
            float anteriorFactorX = (puntoAnteriorReal.x - margen) / anchoUtil;

            // Decisión de dirección basada en el porcentaje
            boolean irDerecha = anteriorFactorX < 0.5f;

            // El azar a veces invierte la dirección (idéntico en todos los dispositivos)
            if (random.nextFloat() < 0.2f) irDerecha = !irDerecha;

            // El salto es un porcentaje del ancho (ej. 20% a 90% del ancho disponible)
            float saltoFactor = (0.2f + random.nextFloat() * 0.7f);

            if (irDerecha) currentFactorX = anteriorFactorX + saltoFactor;
            else currentFactorX = anteriorFactorX - saltoFactor;

            // Limitar entre 0 y 1 para que no se salga
            if (currentFactorX < 0.0f) currentFactorX = 0.0f + random.nextFloat() * 0.1f;
            if (currentFactorX > 1.0f) currentFactorX = 1.0f - random.nextFloat() * 0.1f;

            // --- CÁLCULO DE Y (Vertical) ---
            float saltoY = dpToPx(90) + random.nextFloat() * dpToPx(70);

            boolean intentaSubir = false;
            // Si el salto horizontal es grande (> 40%), a veces subimos
            if (Math.abs(currentFactorX - anteriorFactorX) > 0.4f && random.nextFloat() < 0.15f) {
                saltoY = -dpToPx(10) - random.nextFloat() * dpToPx(20);
                intentaSubir = true;
            }

            float propuestaY = currentY + saltoY;

            // Convertimos a píxeles REALES para guardar el punto
            float pixelX = margen + (currentFactorX * anchoUtil);

            // Detección de colisiones (usando píxeles reales porque sizeIcono es fijo)
            boolean colisiona = true;
            int intentos = 0;
            while (colisiona && intentos < 10) {
                colisiona = false;
                for (PointF p : puntosNiveles) {
                    if (Math.hypot(pixelX - p.x, propuestaY - p.y) < sizeIcono * 1.8f) {
                        colisiona = true;
                        break;
                    }
                }
                if (colisiona) {
                    propuestaY += dpToPx(40);
                    if (intentaSubir) {
                        propuestaY = puntoAnteriorReal.y + dpToPx(80); // Abortar subida
                        intentaSubir = false;
                    }
                }
                intentos++;
            }

            currentY = propuestaY;
            puntosNiveles.add(new PointF(pixelX, currentY));
        }

        // --- 2. TUS CORRECCIONES MANUALES RELATIVAS ---
        aplicarMisCorrecciones(anchoUtil);

        // --- 3. DIBUJAR CURVAS ---
        if (puntosNiveles.size() > 1) {
            PointF p0 = puntosNiveles.get(0);
            pathCamino.moveTo(p0.x, p0.y);
            for (int i = 1; i < puntosNiveles.size(); i++) {
                PointF pPrev = puntosNiveles.get(i - 1);
                PointF pCurr = puntosNiveles.get(i);
                float controlX1 = pPrev.x;
                float controlY1 = pPrev.y + dpToPx(80);
                float controlX2 = pCurr.x;
                float controlY2 = pCurr.y - dpToPx(80);

                if (pCurr.y < pPrev.y) {
                    controlY1 = pPrev.y + dpToPx(40);
                    controlY2 = pCurr.y + dpToPx(40);
                }
                pathCamino.cubicTo(controlX1, controlY1, controlX2, controlY2, pCurr.x, pCurr.y);
            }
        }
        mapaGenerado = true;
    }

    // MÉTODO DE CORRECCIONES
    private void aplicarMisCorrecciones(float anchoUtil) {
        // EJEMPLO: Mover nivel 3 un 10% a la derecha
        // corregirPosicionRelativa(3, 0.10f, 0, anchoUtil);

        // EJEMPLO: Mover nivel 14 un 5% a la izquierda y bajarlo 110dp
        corregirPosicionRelativa(14, -0.35f, 110, anchoUtil);
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        if (puntosNiveles.isEmpty()) return;

        dibujarFondosPorZonas(canvas);

        canvas.drawPath(pathCamino, paintCaminoBorde);
        canvas.drawPath(pathCamino, paintCaminoRelleno);

        if (mostrarMapaSecreto) {
            calcularRectMapaSecreto();
            dibujarMapaSecreto(canvas);
        }

        float mitadIcono = sizeIcono / 2f;
        for (int i = 0; i < puntosNiveles.size(); i++) {
            PointF p = puntosNiveles.get(i);
            int numNivel = i + 1;
            Bitmap icono = cacheIconos.get(numNivel);
            String nombre = cacheNombres.get(numNivel);
            if (nombre == null) nombre = "Nivel " + numNivel;

            boolean desbloqueado = (numNivel <= nivelDesbloqueado);
            boolean esActual = (numNivel == nivelDesbloqueado);
            RectF rect = new RectF(p.x - mitadIcono, p.y - mitadIcono, p.x + mitadIcono, p.y + mitadIcono);

            // Verificamos también 'desbloqueado'
            if (desbloqueado && icono != null) {
                canvas.drawBitmap(icono, null, rect, null);
            } else {
                // Si está bloqueado (o no hay icono), pintamos el cuadro gris
                canvas.drawRect(rect, paintFondoNivelBloqueado);
            }

            canvas.drawRect(rect, paintMarcoExterior);

            if (numNivel < nivelDesbloqueado) canvas.drawRect(rect, paintBordeCompletado);
            else if (esActual) canvas.drawRect(rect, paintBordeActual);
            else {
                canvas.drawRect(rect, paintBordeDiscreto);
                dibujarCandado(canvas, p.x, p.y);
            }

            float textY = p.y - mitadIcono - dpToPx(6);
            float textWidth = paintTextoNombre.measureText(nombre);
            Paint.FontMetrics metrics = paintTextoNombre.getFontMetrics();
            RectF bgRect = new RectF(p.x - (textWidth / 2) - dpToPx(6), textY + metrics.ascent - dpToPx(4), p.x + (textWidth / 2) + dpToPx(6), textY + metrics.descent + dpToPx(4));
            canvas.drawRoundRect(bgRect, dpToPx(4), dpToPx(4), paintFondoTexto);
            canvas.drawText(nombre, p.x, textY, paintTextoNombre);
        }
    }

    private void dibujarCandado(Canvas canvas, float cx, float cy) {
        float anchoCandado = sizeIcono * 0.4f;
        float altoCuerpo = anchoCandado * 0.8f;
        float radioGancho = anchoCandado * 0.35f;
        RectF rectGancho = new RectF(cx - radioGancho, cy - (altoCuerpo / 2) - radioGancho, cx + radioGancho, cy - (altoCuerpo / 2) + radioGancho);
        canvas.drawArc(rectGancho, 180, 180, false, paintCandadoGancho);
        canvas.drawLine(cx - radioGancho, cy - (altoCuerpo / 2), cx - radioGancho, cy - (altoCuerpo / 2) + dpToPx(2), paintCandadoGancho);
        canvas.drawLine(cx + radioGancho, cy - (altoCuerpo / 2), cx + radioGancho, cy - (altoCuerpo / 2) + dpToPx(2), paintCandadoGancho);
        RectF rectCuerpo = new RectF(cx - (anchoCandado / 2), cy - (altoCuerpo / 2), cx + (anchoCandado / 2), cy + (altoCuerpo / 2));
        canvas.drawRoundRect(rectCuerpo, dpToPx(4), dpToPx(4), paintCandadoCuerpo);
        canvas.drawCircle(cx, cy, dpToPx(3), paintCandadoAgujero);
        Path pathLlave = new Path();
        pathLlave.moveTo(cx, cy); pathLlave.lineTo(cx - dpToPx(2), cy + dpToPx(6)); pathLlave.lineTo(cx + dpToPx(2), cy + dpToPx(6)); pathLlave.close();
        canvas.drawPath(pathLlave, paintCandadoAgujero);
    }

    private void dibujarFondosPorZonas(Canvas canvas) {
        int ancho = getWidth();
        int nivelesPorZona = 10;
        int numZonas = NOMBRES_FONDOS.length;
        android.graphics.Rect visualizacionActual = canvas.getClipBounds();

        for (int z = 0; z < numZonas; z++) {
            float topY; float bottomY;
            int indexInicio = z * nivelesPorZona;
            int indexFin = indexInicio + nivelesPorZona;
            if (indexInicio == 0) topY = 0; else { float yPrev = puntosNiveles.get(indexInicio - 1).y; float yCurr = puntosNiveles.get(indexInicio).y; topY = (yPrev + yCurr) / 2f; }
            if (indexFin >= puntosNiveles.size()) bottomY = getHeight(); else { float yLast = puntosNiveles.get(indexFin - 1).y; float yNext = puntosNiveles.get(indexFin).y; bottomY = (yLast + yNext) / 2f; }
            rectZonaReusable.set(0, topY, ancho, bottomY);
            if (!RectF.intersects(rectZonaReusable, new RectF(visualizacionActual))) continue;

            if (cacheFondosZonas != null && z < cacheFondosZonas.length && cacheFondosZonas[z] != null) {
                canvas.drawBitmap(cacheFondosZonas[z], null, rectZonaReusable, null);
            } else {
                paintFondoPlaceholder.setColor(COLORES_FONDOS_PLACEHOLDER[z % COLORES_FONDOS_PLACEHOLDER.length]);
                canvas.drawRect(rectZonaReusable, paintFondoPlaceholder);
            }
        }
    }

    @Override
    public boolean onTouchEvent(MotionEvent event) {
        if (event.getAction() == MotionEvent.ACTION_UP) {
            if (mostrarMapaSecreto && rectMapaSecreto != null &&
                    rectMapaSecreto.contains(event.getX(), event.getY())) {

                if (mapaSecretoListener != null) {
                    mapaSecretoListener.onMapaSecretoClick();
                }
                return true;
            }

            float tx = event.getX(); float ty = event.getY(); float mitadIcono = sizeIcono / 2f;
            for (int i = 0; i < puntosNiveles.size(); i++) {
                PointF p = puntosNiveles.get(i); int nivel = i + 1;
                if (nivel <= nivelDesbloqueado) {
                    if (tx >= p.x - mitadIcono && tx <= p.x + mitadIcono && ty >= p.y - mitadIcono && ty <= p.y + mitadIcono) {
                        if (listener != null) listener.onNivelSeleccionado(nivel);
                        return true;
                    }
                }
            }
        }
        return true;
    }

    private float dpToPx(float dp) { return TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, dp, getResources().getDisplayMetrics()); }
    private int dpToPxInt(float dp) { return (int) dpToPx(dp); }

    public float obtenerPosicionYDeNivel(int nivel) {
        if (puntosNiveles.isEmpty() || nivel < 1 || nivel > puntosNiveles.size()) {
            return 0;
        }
        return puntosNiveles.get(nivel - 1).y;
    }

    // porcentajeX: 0.1f = +10% a la derecha | -0.1f = -10% a la izquierda
    // dpY: píxeles fijos en vertical
    private void corregirPosicionRelativa(int numeroNivel, float porcentajeX, float dpY, float anchoUtil) {
        int indice = numeroNivel - 1;
        if (indice >= 0 && indice < puntosNiveles.size()) {
            PointF punto = puntosNiveles.get(indice);
            punto.x += (anchoUtil * porcentajeX); // Movimiento elástico
            punto.y += dpToPx(dpY); // Movimiento fijo
        }
    }

    public void limpiarCacheNombres() {
        cacheNombres.clear();
        invalidate();
    }

    private void calcularRectMapaSecreto() {
        float size = sizeIcono; // mismo tamaño que niveles
        float margin = dpToPx(24);

        float x = margin;
        float y = getHeight() - size - margin - dpToPx(120);

        rectMapaSecreto = new RectF(x, y, x + size, y + size);
    }

    private void dibujarMapaSecreto(Canvas canvas) {
        if (rectMapaSecreto == null) return;

        // Fondo
        canvas.drawRoundRect(
                rectMapaSecreto,
                dpToPx(8),
                dpToPx(8),
                paintMapaSecreto
        );

        // Marco
        canvas.drawRoundRect(
                rectMapaSecreto,
                dpToPx(8),
                dpToPx(8),
                paintMarcoExterior
        );

        // Icono centrado
        if (iconoMapaSecreto != null) {
            Paint paintBitmap = new Paint(Paint.ANTI_ALIAS_FLAG);
            paintBitmap.setFilterBitmap(false); // pixel art friendly

            canvas.drawBitmap(
                    iconoMapaSecreto,
                    null,
                    rectMapaSecreto,
                    paintBitmap
            );
        }

        // Brillo especial
        canvas.drawRect(rectMapaSecreto, paintBordeActual);
    }

}