package nl.stekmaat.v2.fragment;

import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.os.VibrationEffect;
import android.os.Vibrator;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;

import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import nl.stekmaat.v2.data.AppDatabase;
import nl.stekmaat.v2.data.Sessie;
import nl.stekmaat.v2.data.Viswater;

public class StekTimerFragment extends Fragment {

    private static final String PREF_UI = "stekmaat_ui";
    private static final String PREF_WATER = "home_water";
    private static final String PREF_WEER_DAG = "weer_dag";
    private static final String PREF_DAGDEEL = "home_dagdeel";
    private static final String PREF_TECHNIEK = "vistechniek";

    private static final int KLEUR_ACHTERGROND  = 0xFFF0F5F2;
    private static final int KLEUR_GROEN_HEADER = 0xFF2E6B4F;
    private static final int KLEUR_DONKERGROEN  = 0xFF17362C;
    private static final int KLEUR_WIT          = 0xFFFFFFFF;
    private static final int KLEUR_KNOP_GROEN   = 0xFF2E6B4F;
    private static final int KLEUR_KNOP_ROOD    = 0xFFCC3333;
    private static final int KLEUR_KNOP_GRIJS   = 0xFF888888;
    private static final int KLEUR_SCHEIDING    = 0xFFDDEEE5;

    // Voer timer state (static zodat ze overleven bij fragment replace)
    private static long   sVoerMillisOver   = 10 * 60 * 1000L;
    private static long   sVoerIngesteld    = 10 * 60 * 1000L;
    private static boolean sVoerLoopt       = false;
    private static long   sVoerStartTijd    = 0;

    // Sessie timer state
    private static boolean sSessieLoopt     = false;
    private static long    sSessieStart     = 0;
    private static String  sSessieStartStr  = "";

    private final Handler handler = new Handler(Looper.getMainLooper());
    private Runnable voerRunnable;
    private Runnable sessieRunnable;

    private TextView tvVoerDisplay;
    private TextView tvSessieDisplay;
    private TextView tvSessieStartTijd;
    private TextView tvBtnSessie;

    @Override
    public View onCreateView(@NonNull android.view.LayoutInflater inflater,
                             ViewGroup container, Bundle savedInstanceState) {
        Context ctx = requireContext();

        ScrollView scroll = new ScrollView(ctx);
        scroll.setBackgroundColor(KLEUR_ACHTERGROND);

        LinearLayout root = new LinearLayout(ctx);
        root.setOrientation(LinearLayout.VERTICAL);
        scroll.addView(root, new ScrollView.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT));

        // ── Header ────────────────────────────────────────────────
        LinearLayout header = new LinearLayout(ctx);
        header.setOrientation(LinearLayout.HORIZONTAL);
        header.setBackgroundColor(KLEUR_GROEN_HEADER);
        header.setGravity(Gravity.CENTER_VERTICAL);
        header.setPadding(dp(ctx, 12), dp(ctx, 14), dp(ctx, 16), dp(ctx, 14));

        TextView tvTerug = new TextView(ctx);
        tvTerug.setText("←");
        tvTerug.setTextColor(KLEUR_WIT);
        tvTerug.setTextSize(22f);
        tvTerug.setPadding(0, 0, dp(ctx, 12), 0);
        tvTerug.setOnClickListener(v -> requireActivity().getSupportFragmentManager().popBackStack());

        TextView tvTitel = new TextView(ctx);
        tvTitel.setText("Stek Timer");
        tvTitel.setTextColor(KLEUR_WIT);
        tvTitel.setTextSize(20f);
        tvTitel.setTypeface(null, Typeface.BOLD);

        header.addView(tvTerug);
        header.addView(tvTitel);
        root.addView(header, mpwc());

        // ── Voer Timer kaart ──────────────────────────────────────
        LinearLayout voerKaart = maakKaart(ctx);
        LinearLayout.LayoutParams voerKaartLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        voerKaartLp.setMargins(dp(ctx, 16), dp(ctx, 16), dp(ctx, 16), 0);
        root.addView(voerKaart, voerKaartLp);

        TextView tvVoerTitel = new TextView(ctx);
        tvVoerTitel.setText("VOER TIMER");
        tvVoerTitel.setTextColor(KLEUR_GROEN_HEADER);
        tvVoerTitel.setTextSize(12f);
        tvVoerTitel.setTypeface(null, Typeface.BOLD);
        tvVoerTitel.setPadding(dp(ctx, 16), dp(ctx, 14), dp(ctx, 16), dp(ctx, 6));
        voerKaart.addView(tvVoerTitel);

        voerKaart.addView(scheiding(ctx));

        // Snelkeuze knoppen
        LinearLayout snelRij = new LinearLayout(ctx);
        snelRij.setOrientation(LinearLayout.HORIZONTAL);
        snelRij.setPadding(dp(ctx, 10), dp(ctx, 10), dp(ctx, 10), dp(ctx, 4));
        int[] minuten = {5, 8, 10, 15, 20};
        for (int min : minuten) {
            TextView btn = maakSnelBtn(ctx, min + "m");
            int finalMin = min;
            btn.setOnClickListener(v -> {
                if (!sVoerLoopt) {
                    sVoerIngesteld = (long) finalMin * 60 * 1000L;
                    sVoerMillisOver = sVoerIngesteld;
                    updateVoerDisplay();
                }
            });
            LinearLayout.LayoutParams sp = new LinearLayout.LayoutParams(0, dp(ctx, 34), 1f);
            sp.setMargins(dp(ctx, 3), 0, dp(ctx, 3), 0);
            snelRij.addView(btn, sp);
        }
        voerKaart.addView(snelRij);

        // Grote display
        tvVoerDisplay = new TextView(ctx);
        tvVoerDisplay.setTextSize(60f);
        tvVoerDisplay.setTypeface(null, Typeface.BOLD);
        tvVoerDisplay.setTextColor(KLEUR_DONKERGROEN);
        tvVoerDisplay.setGravity(Gravity.CENTER);
        tvVoerDisplay.setPadding(0, dp(ctx, 8), 0, dp(ctx, 8));
        voerKaart.addView(tvVoerDisplay, mpwc());
        updateVoerDisplay();

        // Start / Stop / Reset
        LinearLayout btnRij = new LinearLayout(ctx);
        btnRij.setOrientation(LinearLayout.HORIZONTAL);
        btnRij.setPadding(dp(ctx, 12), dp(ctx, 4), dp(ctx, 12), dp(ctx, 14));

        TextView btnStart = maakActieKnop(ctx, "START", KLEUR_KNOP_GROEN);
        TextView btnStop  = maakActieKnop(ctx, "STOP",  KLEUR_KNOP_ROOD);
        TextView btnReset = maakActieKnop(ctx, "RESET", KLEUR_KNOP_GRIJS);

        btnStart.setOnClickListener(v -> startVoerTimer());
        btnStop.setOnClickListener(v  -> stopVoerTimer());
        btnReset.setOnClickListener(v -> resetVoerTimer());

        LinearLayout.LayoutParams blp = new LinearLayout.LayoutParams(0, dp(ctx, 44), 1f);
        blp.setMargins(dp(ctx, 4), 0, dp(ctx, 4), 0);
        btnRij.addView(btnStart, new LinearLayout.LayoutParams(blp));
        btnRij.addView(btnStop,  new LinearLayout.LayoutParams(blp));
        btnRij.addView(btnReset, new LinearLayout.LayoutParams(blp));
        voerKaart.addView(btnRij);

        // ── Sessie Timer kaart ────────────────────────────────────
        LinearLayout sessieKaart = maakKaart(ctx);
        LinearLayout.LayoutParams sessieKaartLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        sessieKaartLp.setMargins(dp(ctx, 16), dp(ctx, 12), dp(ctx, 16), dp(ctx, 24));
        root.addView(sessieKaart, sessieKaartLp);

        TextView tvSessieTitel = new TextView(ctx);
        tvSessieTitel.setText("SESSIE TIMER");
        tvSessieTitel.setTextColor(KLEUR_GROEN_HEADER);
        tvSessieTitel.setTextSize(12f);
        tvSessieTitel.setTypeface(null, Typeface.BOLD);
        tvSessieTitel.setPadding(dp(ctx, 16), dp(ctx, 14), dp(ctx, 16), dp(ctx, 6));
        sessieKaart.addView(tvSessieTitel);

        sessieKaart.addView(scheiding(ctx));

        tvSessieDisplay = new TextView(ctx);
        tvSessieDisplay.setText("00:00:00");
        tvSessieDisplay.setTextSize(42f);
        tvSessieDisplay.setTypeface(null, Typeface.BOLD);
        tvSessieDisplay.setTextColor(KLEUR_DONKERGROEN);
        tvSessieDisplay.setGravity(Gravity.CENTER);
        tvSessieDisplay.setPadding(0, dp(ctx, 12), 0, dp(ctx, 4));
        sessieKaart.addView(tvSessieDisplay, mpwc());

        tvSessieStartTijd = new TextView(ctx);
        tvSessieStartTijd.setText(sSessieStartStr);
        tvSessieStartTijd.setTextSize(13f);
        tvSessieStartTijd.setTextColor(KLEUR_GROEN_HEADER);
        tvSessieStartTijd.setGravity(Gravity.CENTER);
        tvSessieStartTijd.setPadding(0, 0, 0, dp(ctx, 8));
        sessieKaart.addView(tvSessieStartTijd, mpwc());

        LinearLayout sessieBtnRij = new LinearLayout(ctx);
        sessieBtnRij.setOrientation(LinearLayout.HORIZONTAL);
        sessieBtnRij.setPadding(dp(ctx, 16), dp(ctx, 4), dp(ctx, 16), dp(ctx, 14));

        tvBtnSessie = maakActieKnop(ctx,
                sSessieLoopt ? "STOP SESSIE" : "START SESSIE",
                sSessieLoopt ? KLEUR_KNOP_ROOD : KLEUR_KNOP_GROEN);
        tvBtnSessie.setOnClickListener(v -> toggleSessieTimer());
        sessieBtnRij.addView(tvBtnSessie, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(ctx, 88)));
        sessieKaart.addView(sessieBtnRij);

        // Herstart lopende timers na rotate
        if (sVoerLoopt) hervatVoerTick();
        if (sSessieLoopt) hervatSessieTick();

        return scroll;
    }

    // ── Voer Timer ────────────────────────────────────────────────

    private void startVoerTimer() {
        if (sVoerLoopt) return;
        if (sVoerMillisOver <= 0) sVoerMillisOver = sVoerIngesteld;
        sVoerLoopt = true;
        sVoerStartTijd = System.currentTimeMillis();
        hervatVoerTick();
    }

    private void stopVoerTimer() {
        if (!sVoerLoopt) return;
        long verstreken = System.currentTimeMillis() - sVoerStartTijd;
        sVoerMillisOver = Math.max(0, sVoerMillisOver - verstreken);
        sVoerLoopt = false;
        if (voerRunnable != null) handler.removeCallbacks(voerRunnable);
        updateVoerDisplay();
    }

    private void resetVoerTimer() {
        sVoerLoopt = false;
        if (voerRunnable != null) handler.removeCallbacks(voerRunnable);
        sVoerMillisOver = sVoerIngesteld;
        updateVoerDisplay();
    }

    private void hervatVoerTick() {
        voerRunnable = new Runnable() {
            @Override
            public void run() {
                if (!sVoerLoopt) return;
                long verstreken = System.currentTimeMillis() - sVoerStartTijd;
                long over = sVoerMillisOver - verstreken;
                if (over <= 0) {
                    sVoerLoopt = false;
                    sVoerMillisOver = 0;
                    updateVoerDisplay();
                    timerAfgelopen();
                } else {
                    if (tvVoerDisplay != null) {
                        long totaalSec = over / 1000;
                        long min = totaalSec / 60;
                        long sec = totaalSec % 60;
                        tvVoerDisplay.setText(String.format(Locale.getDefault(), "%02d:%02d", min, sec));
                    }
                    handler.postDelayed(this, 500);
                }
            }
        };
        handler.post(voerRunnable);
    }

    private void updateVoerDisplay() {
        if (tvVoerDisplay == null) return;
        long totaalSec = sVoerMillisOver / 1000;
        long min = totaalSec / 60;
        long sec = totaalSec % 60;
        tvVoerDisplay.setText(String.format(Locale.getDefault(), "%02d:%02d", min, sec));
    }

    private void timerAfgelopen() {
        if (getContext() == null) return;
        Toast.makeText(getContext(), "Tijd om te voeren!", Toast.LENGTH_LONG).show();
        Vibrator vib = (Vibrator) requireContext().getSystemService(Context.VIBRATOR_SERVICE);
        if (vib != null && vib.hasVibrator()) {
            long[] patroon = {0, 200, 200, 200, 200, 200};
            vib.vibrate(VibrationEffect.createWaveform(patroon, -1));
        }
    }

    // ── Sessie Timer ──────────────────────────────────────────────

    private void toggleSessieTimer() {
        if (!sSessieLoopt) {
            sSessieLoopt = true;
            sSessieStart = System.currentTimeMillis();
            sSessieStartStr = "Gestart om " + new SimpleDateFormat("HH:mm", Locale.getDefault())
                    .format(new Date(sSessieStart));
            if (tvSessieStartTijd != null) tvSessieStartTijd.setText(sSessieStartStr);
            if (tvBtnSessie != null) {
                tvBtnSessie.setText("STOP SESSIE");
                setKnopKleur(tvBtnSessie, KLEUR_KNOP_ROOD);
            }
            hervatSessieTick();
        } else {
            long duurMillis = System.currentTimeMillis() - sSessieStart;
            sSessieLoopt = false;
            if (sessieRunnable != null) handler.removeCallbacks(sessieRunnable);
            if (tvBtnSessie != null) {
                tvBtnSessie.setText("START SESSIE");
                setKnopKleur(tvBtnSessie, KLEUR_KNOP_GROEN);
            }
            toonSessieOpslaanDialog(duurMillis);
        }
    }

    private void hervatSessieTick() {
        sessieRunnable = new Runnable() {
            @Override
            public void run() {
                if (!sSessieLoopt) return;
                if (tvSessieDisplay != null) {
                    long verstreken = System.currentTimeMillis() - sSessieStart;
                    long totaalSec = verstreken / 1000;
                    long uur = totaalSec / 3600;
                    long min = (totaalSec % 3600) / 60;
                    long sec = totaalSec % 60;
                    tvSessieDisplay.setText(String.format(Locale.getDefault(),
                            "%02d:%02d:%02d", uur, min, sec));
                }
                handler.postDelayed(this, 1000);
            }
        };
        handler.post(sessieRunnable);
    }

    private void toonSessieOpslaanDialog(long duurMillis) {
        if (getContext() == null) return;
        Context ctx = requireContext();
        SharedPreferences prefs = ctx.getSharedPreferences(PREF_UI, 0);

        String water = prefs.getString(PREF_WATER, "");
        String datum = prefs.getString(PREF_WEER_DAG, "");
        if (datum == null || datum.isEmpty()) datum = LocalDate.now().toString();
        String techniek = prefs.getString(PREF_TECHNIEK, "feeder");
        String dagdeel = prefs.getString(PREF_DAGDEEL, "Ochtend");

        LinearLayout form = new LinearLayout(ctx);
        form.setOrientation(LinearLayout.VERTICAL);
        form.setPadding(dp(ctx, 16), dp(ctx, 8), dp(ctx, 16), 0);

        TextView context = new TextView(ctx);
        context.setText((water == null || water.isEmpty() ? "Geen water gekozen" : water)
                + " | " + datum + " | " + techniekLabel(techniek)
                + " | " + dagdeel + " | " + duurTekst(duurMillis));
        context.setTextColor(KLEUR_DONKERGROEN);
        context.setTextSize(13f);
        context.setPadding(0, 0, 0, dp(ctx, 10));
        form.addView(context);

        EditText etVangst = dialogVeld(ctx, "Vangst", "bijv. 5 brasem, 2 blankvoorn");
        EditText etAantal = dialogVeld(ctx, "Aantal vissen", "0");
        EditText etZwaarste = dialogVeld(ctx, "Zwaarste vis in kg", "0.0");
        EditText etAas = dialogVeld(ctx, "Aas", "");
        EditText etNotitie = dialogVeld(ctx, "Notitie", "");
        form.addView(etVangst);
        form.addView(etAantal);
        form.addView(etZwaarste);
        form.addView(etAas);
        form.addView(etNotitie);

        String finalDatum = datum;
        String finalWater = water == null || water.isEmpty() ? "Onbekend water" : water;
        new AlertDialog.Builder(ctx)
                .setTitle("Sessie opslaan?")
                .setView(form)
                .setPositiveButton("Opslaan", (dialog, which) -> {
                    Sessie sessie = new Sessie();
                    sessie.datum = finalDatum;
                    sessie.water = finalWater;
                    sessie.vangst = etVangst.getText().toString().trim();
                    sessie.aantalVissen = parseInt(etAantal.getText().toString());
                    sessie.zwaarsteVis = parseDouble(etZwaarste.getText().toString());
                    sessie.aas = etAas.getText().toString().trim();
                    sessie.notitie = "Techniek: " + techniekLabel(techniek)
                            + ". Dagdeel: " + dagdeel
                            + ". Duur: " + duurTekst(duurMillis)
                            + ". " + etNotitie.getText().toString().trim();
                    slaTimerSessieOp(sessie);
                })
                .setNegativeButton("Niet opslaan", null)
                .show();
    }

    private EditText dialogVeld(Context ctx, String hint, String waarde) {
        EditText et = new EditText(ctx);
        et.setHint(hint);
        et.setText(waarde == null ? "" : waarde);
        et.setSingleLine(false);
        et.setTextSize(14f);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.setMargins(0, 0, 0, dp(ctx, 8));
        et.setLayoutParams(lp);
        return et;
    }

    private void slaTimerSessieOp(Sessie sessie) {
        Context appContext = requireContext().getApplicationContext();
        ExecutorService ex = Executors.newSingleThreadExecutor();
        ex.execute(() -> {
            vulWaterCoords(appContext, sessie);
            AppDatabase.get(appContext).sessieDao().insert(sessie);
            if (getActivity() != null) {
                getActivity().runOnUiThread(() ->
                        Toast.makeText(getContext(), "Sessie opgeslagen in logboek", Toast.LENGTH_SHORT).show());
            }
        });
        ex.shutdown();
    }

    private void vulWaterCoords(Context appContext, Sessie sessie) {
        try {
            List<Viswater> wateren = AppDatabase.get(appContext).viswaterDao().getAll();
            for (Viswater water : wateren) {
                if (water.naam != null && water.naam.equals(sessie.water)) {
                    sessie.lat = water.lat;
                    sessie.lon = water.lon;
                    if ((sessie.aas == null || sessie.aas.isEmpty()) && water.aas != null) sessie.aas = water.aas;
                    if (water.korf != null && !water.korf.isEmpty()) sessie.korf = water.korf;
                    return;
                }
            }
        } catch (Exception ignored) {
        }
    }

    private String techniekLabel(String techniek) {
        return "stok".equals(techniek) ? "vaste stok" : "feeder";
    }

    private String duurTekst(long millis) {
        long totaalSec = Math.max(0, millis / 1000);
        long uur = totaalSec / 3600;
        long min = (totaalSec % 3600) / 60;
        long sec = totaalSec % 60;
        return String.format(Locale.getDefault(), "%02d:%02d:%02d", uur, min, sec);
    }

    private int parseInt(String waarde) {
        try { return Integer.parseInt(waarde.trim()); } catch (Exception e) { return 0; }
    }

    private double parseDouble(String waarde) {
        try { return Double.parseDouble(waarde.trim().replace(",", ".")); } catch (Exception e) { return 0.0; }
    }

    // ── View helpers ──────────────────────────────────────────────

    private LinearLayout maakKaart(Context ctx) {
        LinearLayout kaart = new LinearLayout(ctx);
        kaart.setOrientation(LinearLayout.VERTICAL);
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(KLEUR_WIT);
        bg.setCornerRadius(dp(ctx, 10));
        kaart.setBackground(bg);
        kaart.setElevation(dp(ctx, 2));
        return kaart;
    }

    private View scheiding(Context ctx) {
        View v = new View(ctx);
        v.setBackgroundColor(KLEUR_SCHEIDING);
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(ctx, 1));
        v.setLayoutParams(p);
        return v;
    }

    private TextView maakSnelBtn(Context ctx, String tekst) {
        TextView tv = new TextView(ctx);
        tv.setText(tekst);
        tv.setTextColor(KLEUR_DONKERGROEN);
        tv.setTextSize(12f);
        tv.setGravity(Gravity.CENTER);
        tv.setTypeface(null, Typeface.BOLD);
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(KLEUR_SCHEIDING);
        bg.setCornerRadius(dp(ctx, 6));
        tv.setBackground(bg);
        return tv;
    }

    private TextView maakActieKnop(Context ctx, String tekst, int kleur) {
        TextView tv = new TextView(ctx);
        tv.setText(tekst);
        tv.setTextColor(KLEUR_WIT);
        tv.setTextSize(13f);
        tv.setTypeface(null, Typeface.BOLD);
        tv.setGravity(Gravity.CENTER);
        setKnopKleur(tv, kleur);
        return tv;
    }

    private void setKnopKleur(TextView tv, int kleur) {
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(kleur);
        bg.setCornerRadius(dp(tv.getContext(), 8));
        tv.setBackground(bg);
    }

    private LinearLayout.LayoutParams mpwc() {
        return new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT);
    }

    private int dp(Context ctx, int dp) {
        return Math.round(dp * ctx.getResources().getDisplayMetrics().density);
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        if (voerRunnable != null)   handler.removeCallbacks(voerRunnable);
        if (sessieRunnable != null) handler.removeCallbacks(sessieRunnable);
        tvVoerDisplay     = null;
        tvSessieDisplay   = null;
        tvSessieStartTijd = null;
        tvBtnSessie       = null;
    }
}

