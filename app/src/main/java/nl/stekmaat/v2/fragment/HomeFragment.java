package nl.stekmaat.v2.fragment;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.content.res.ColorStateList;
import android.graphics.Typeface;
import android.net.Uri;
import android.os.Bundle;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.cardview.widget.CardView;
import androidx.core.app.ActivityCompat;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentTransaction;

import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationServices;

import org.osmdroid.config.Configuration;
import org.osmdroid.tileprovider.tilesource.TileSourceFactory;
import org.osmdroid.util.GeoPoint;
import org.osmdroid.views.MapView;
import org.osmdroid.views.overlay.Marker;

import java.time.LocalDate;
import java.time.format.TextStyle;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import nl.stekmaat.v2.R;
import nl.stekmaat.v2.advice.FeederAdvies;
import nl.stekmaat.v2.advice.SessiePlan;
import nl.stekmaat.v2.data.AppDatabase;
import nl.stekmaat.v2.data.SessieDao;
import nl.stekmaat.v2.data.Viswater;
import nl.stekmaat.v2.data.ViswaterData;
import nl.stekmaat.v2.service.CompetitieService;
import nl.stekmaat.v2.weather.WeatherDay;
import nl.stekmaat.v2.weather.WeatherService;

public class HomeFragment extends Fragment {

    private static final String PREF_UI = "stekmaat_ui";
    private static final String PREF_WATER = "home_water";
    private static final String PREF_DAGDEEL = "home_dagdeel";
    private static final String PREF_WEER_DAG = "weer_dag";

    // Kaart
    private MapView mapView;

    // Weather views
    private TextView tvDatum, tvStatJaar, tvLocatie, tvTempNu, tvMinMax;
    private TextView tvOmschrijving, tvEmojiNu, tvWind, tvNeerslag;
    private LinearLayout ll5Dagen;

    // Visweer
    private TextView tvVisscoretSterren, tvVisscoretLabel;
    private TextView tvWsTemp, tvWsWind, tvWsRegen, tvWsConditie, tvWsTip;

    // Stats
    private TextView tvStatVangsten, tvStatSessies, tvStatGemiddeld;

    // Water selector
    private LinearLayout llWaterChips;
    private TextView tvGeselecteerdWater, tvFilterFav, tvFilterAlle;

    // Dagdeel
    private Button btnOchtend, btnMiddag, btnAvond;

    // Kaart + maps
    private TextView tvWaterCoords;
    private Button btnGoogleMaps;

    // Waterinfo
    private CardView cardWaterinfo;
    private TextView tvFavToggle, tvWiType, tvWiDiepte, tvWiBreedte, tvWiHengel, tvWiKorf, tvWiAas, tvWiStek;

    // Feederadvies
    private TextView tvWaterNaam, tvDagdeelTip, tvHengel, tvKorfAdvies, tvAasAdvies, tvWeerReactie, tvVoerplek;

    // Sessieplan
    private TextView btnPlanToggle, tvPlanSamenvatting;
    private LinearLayout llPlanDetails;
    private TextView tvStartAfstand, tvTweedeLijn, tvClip, tvTiming, tvRig, tvKorfSet;
    private TextView tvHooklength, tvBaitPlan, tvDoelvis, tvBrasem, tvVoorn;
    private TextView tvEersteUur, tvVoeropbouw, tvRitme, tvPlanB, tvChecklist;

    // Wedstrijd
    private CardView cardWedstrijd;
    private TextView tvWedstrijdResultaat;

    private String dagdeel = "Ochtend";
    private TextView tvTechniekFeeder, tvTechniekStok;
    private String vistechniek = "feeder"; // "feeder" of "stok"
    private static final String PREF_TECHNIEK = "vistechniek";
    private List<Viswater> alleWateren = new ArrayList<>();
    private Viswater geselecteerdWater = null;
    private WeatherService.WeatherResult huidigWeer = null;
    private WeatherDay geselecteerdeWeerDag = null;
    private boolean planZichtbaar = false;
    private boolean toonAlleWateren = true;

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        Configuration.getInstance().setUserAgentValue(requireContext().getPackageName());
        View view = inflater.inflate(R.layout.fragment_home, container, false);

        bindViews(view);
        setupMap(view);
        setupDagdeelKnoppen();
        vistechniek = requireContext().getSharedPreferences(PREF_UI, 0).getString(PREF_TECHNIEK, "feeder");
        updateTechniekKnoppen();
        laadDatum();
        laadWeer();
        laadStats();
        laadViswateren();

        view.findViewById(R.id.btn_start_sessie).setOnClickListener(v -> openStekTimer());
        view.findViewById(R.id.btn_open_logboek).setOnClickListener(v -> openLogboek());
        view.findViewById(R.id.btn_open_stekken).setOnClickListener(v -> openStekken());

        btnPlanToggle.setOnClickListener(v -> {
            planZichtbaar = !planZichtbaar;
            llPlanDetails.setVisibility(planZichtbaar ? View.VISIBLE : View.GONE);
            btnPlanToggle.setText(planZichtbaar ? "Verberg ▲" : "Toon ▼");
        });

        return view;
    }

    private void bindViews(View v) {
        tvDatum = v.findViewById(R.id.tv_datum);
        tvStatJaar = v.findViewById(R.id.tv_stat_jaar);
        tvLocatie = v.findViewById(R.id.tv_locatie);
        tvTempNu = v.findViewById(R.id.tv_temp_nu);
        tvMinMax = v.findViewById(R.id.tv_min_max);
        tvOmschrijving = v.findViewById(R.id.tv_omschrijving);
        tvEmojiNu = v.findViewById(R.id.tv_emoji_nu);
        tvWind = v.findViewById(R.id.tv_wind);
        tvNeerslag = v.findViewById(R.id.tv_neerslag);
        ll5Dagen = v.findViewById(R.id.ll_5dagen);

        tvVisscoretSterren = v.findViewById(R.id.tv_visscore_sterren);
        tvVisscoretLabel = v.findViewById(R.id.tv_visscore_label);
        tvWsTemp = v.findViewById(R.id.tv_ws_temp);
        tvWsWind = v.findViewById(R.id.tv_ws_wind);
        tvWsRegen = v.findViewById(R.id.tv_ws_regen);
        tvWsConditie = v.findViewById(R.id.tv_ws_conditie);
        tvWsTip = v.findViewById(R.id.tv_ws_tip);

        tvStatVangsten = v.findViewById(R.id.tv_stat_vangsten);
        tvStatSessies = v.findViewById(R.id.tv_stat_sessies);
        tvStatGemiddeld = v.findViewById(R.id.tv_stat_gemiddeld);

        llWaterChips = v.findViewById(R.id.ll_water_chips);
        llWaterChips.setVisibility(View.GONE);
        tvGeselecteerdWater = v.findViewById(R.id.tv_geselecteerd_water);
        tvFilterFav = v.findViewById(R.id.tv_filter_fav);
        tvFilterAlle = v.findViewById(R.id.tv_filter_alle);
        tvFilterFav.setVisibility(View.GONE);
        tvFilterAlle.setVisibility(View.GONE);
        v.findViewById(R.id.ll_water_kies).setOnClickListener(x -> toonWaterZoekDialog());

        btnOchtend = v.findViewById(R.id.btn_ochtend);
        btnMiddag = v.findViewById(R.id.btn_middag);
        btnAvond = v.findViewById(R.id.btn_avond);

        tvTechniekFeeder = v.findViewById(R.id.tv_techniek_feeder);
        tvTechniekStok = v.findViewById(R.id.tv_techniek_stok);
        v.findViewById(R.id.ll_techniek_selector).setOnClickListener(null); // container, geen actie
        tvTechniekFeeder.setOnClickListener(x -> selecteerTechniek("feeder"));
        tvTechniekStok.setOnClickListener(x -> selecteerTechniek("stok"));

        tvWaterCoords = v.findViewById(R.id.tv_water_coords);
        btnGoogleMaps = v.findViewById(R.id.btn_google_maps);

        cardWaterinfo = v.findViewById(R.id.card_waterinfo);
        tvFavToggle = v.findViewById(R.id.tv_fav_toggle);
        tvWiType = v.findViewById(R.id.tv_wi_type);
        tvWiDiepte = v.findViewById(R.id.tv_wi_diepte);
        tvWiBreedte = v.findViewById(R.id.tv_wi_breedte);
        tvWiHengel = v.findViewById(R.id.tv_wi_hengel);
        tvWiKorf = v.findViewById(R.id.tv_wi_korf);
        tvWiAas = v.findViewById(R.id.tv_wi_aas);
        tvWiStek = v.findViewById(R.id.tv_wi_stek);

        tvWaterNaam = v.findViewById(R.id.tv_water_naam);
        tvDagdeelTip = v.findViewById(R.id.tv_dagdeel_tip);
        tvHengel = v.findViewById(R.id.tv_hengel);
        tvKorfAdvies = v.findViewById(R.id.tv_korf_advies);
        tvAasAdvies = v.findViewById(R.id.tv_aas_advies);
        tvWeerReactie = v.findViewById(R.id.tv_weer_reactie);
        tvVoerplek = v.findViewById(R.id.tv_voerplek);

        btnPlanToggle = v.findViewById(R.id.btn_plan_toggle);
        tvPlanSamenvatting = v.findViewById(R.id.tv_plan_samenvatting);
        llPlanDetails = v.findViewById(R.id.ll_plan_details);
        tvStartAfstand = v.findViewById(R.id.tv_start_afstand);
        tvTweedeLijn = v.findViewById(R.id.tv_tweede_lijn);
        tvClip = v.findViewById(R.id.tv_clip);
        tvTiming = v.findViewById(R.id.tv_timing);
        tvRig = v.findViewById(R.id.tv_rig);
        tvKorfSet = v.findViewById(R.id.tv_korf_set);
        tvHooklength = v.findViewById(R.id.tv_hooklength);
        tvBaitPlan = v.findViewById(R.id.tv_bait_plan);
        tvDoelvis = v.findViewById(R.id.tv_doelvis);
        tvBrasem = v.findViewById(R.id.tv_brasem);
        tvVoorn = v.findViewById(R.id.tv_voorn);
        tvEersteUur = v.findViewById(R.id.tv_eerste_uur);
        tvVoeropbouw = v.findViewById(R.id.tv_voeropbouw);
        tvRitme = v.findViewById(R.id.tv_ritme);
        tvPlanB = v.findViewById(R.id.tv_plan_b);
        tvChecklist = v.findViewById(R.id.tv_checklist);

        cardWedstrijd = v.findViewById(R.id.card_wedstrijd);
        tvWedstrijdResultaat = v.findViewById(R.id.tv_wedstrijd_resultaat);
        v.findViewById(R.id.btn_hercheck_wedstrijd).setOnClickListener(x -> autoCheckWedstrijd());
    }

    private void setupMap(View view) {
        mapView = view.findViewById(R.id.map);
        if (mapView == null) return;
        mapView.setTileSource(TileSourceFactory.MAPNIK);
        mapView.setMultiTouchControls(true);
        mapView.getController().setZoom(10.5);
        mapView.getController().setCenter(new GeoPoint(52.37, 4.90));
    }

    private void laadDatum() {
        LocalDate nu = LocalDate.now();
        String dag = nu.getDayOfWeek().getDisplayName(TextStyle.FULL, new Locale("nl"));
        String maand = nu.getMonth().getDisplayName(TextStyle.FULL, new Locale("nl"));
        tvDatum.setText(dag + " " + nu.getDayOfMonth() + " " + maand);
        tvStatJaar.setText(String.valueOf(nu.getYear()));
    }

    private void setupDagdeelKnoppen() {
        dagdeel = requireContext().getSharedPreferences(PREF_UI, 0).getString(PREF_DAGDEEL, "Ochtend");
        View.OnClickListener listener = v -> {
            int id = v.getId();
            dagdeel = id == R.id.btn_ochtend ? "Ochtend" : id == R.id.btn_middag ? "Middag" : "Avond";
            requireContext().getSharedPreferences(PREF_UI, 0).edit().putString(PREF_DAGDEEL, dagdeel).apply();
            updateDagdeelKnoppen();
            updateAdvies();
        };
        btnOchtend.setOnClickListener(listener);
        btnMiddag.setOnClickListener(listener);
        btnAvond.setOnClickListener(listener);
        updateDagdeelKnoppen();
    }

    private void updateDagdeelKnoppen() {
        int actief = 0xFF2E6B4F, inactief = 0xFFCCCCCC;
        btnOchtend.setBackgroundTintList(ColorStateList.valueOf("Ochtend".equals(dagdeel) ? actief : inactief));
        btnMiddag.setBackgroundTintList(ColorStateList.valueOf("Middag".equals(dagdeel) ? actief : inactief));
        btnAvond.setBackgroundTintList(ColorStateList.valueOf("Avond".equals(dagdeel) ? actief : inactief));
        btnOchtend.setTextColor("Ochtend".equals(dagdeel) ? 0xFFFFFFFF : 0xFF444444);
        btnMiddag.setTextColor("Middag".equals(dagdeel) ? 0xFFFFFFFF : 0xFF444444);
        btnAvond.setTextColor("Avond".equals(dagdeel) ? 0xFFFFFFFF : 0xFF444444);
    }

    private void laadViswateren() {
        ExecutorService ex = Executors.newSingleThreadExecutor();
        ex.execute(() -> {
            AppDatabase db = AppDatabase.get(requireContext());
            ViswaterData.zorgIngebouwdeWateren(db);
            List<Viswater> bron = db.viswaterDao().getAll();
            java.util.LinkedHashMap<String, Viswater> uniek = new java.util.LinkedHashMap<>();
            for (Viswater water : bron) {
                String sleutel = water.naam == null ? "" : water.naam.trim().toLowerCase(Locale.ROOT);
                if (sleutel.isEmpty()) sleutel = "water-" + water.id;
                if (!uniek.containsKey(sleutel)) uniek.put(sleutel, water);
            }
            List<Viswater> lijst = new ArrayList<>(uniek.values());
            if (getActivity() == null) return;
            getActivity().runOnUiThread(() -> {
                alleWateren.clear();
                alleWateren.addAll(lijst);

                // herstel geselecteerd water
                String opgeslagenWater = requireContext().getSharedPreferences(PREF_UI, 0).getString(PREF_WATER, "");
                for (Viswater w : alleWateren) {
                    if (w.naam.equals(opgeslagenWater)) {
                        geselecteerdWater = w;
                        break;
                    }
                }

                bouwWaterLijst();
                if (geselecteerdWater != null) {
                    tvGeselecteerdWater.setText(geselecteerdWater.naam);
                    tvGeselecteerdWater.setTextColor(0xFF17362C);
                    tvGeselecteerdWater.setTypeface(null, Typeface.BOLD);
                    updateWaterSelectie(geselecteerdWater);
                    laadWeerVoorWater(geselecteerdWater);
                    autoCheckWedstrijd();
                }
            });
        });
        ex.shutdown();
    }

    // Toont favorieten als kleine snelkeuze chips onder de dropdown
    private void bouwWaterLijst() {
        if (llWaterChips == null) return;
        llWaterChips.removeAllViews();
        llWaterChips.setVisibility(View.GONE);

        List<Viswater> favorieten = new ArrayList<>();
        for (Viswater w : alleWateren) if (w.favoriet) favorieten.add(w);
        llWaterChips.setVisibility(favorieten.isEmpty() ? View.GONE : View.VISIBLE);
        if (favorieten.isEmpty()) return;

        TextView label = new TextView(getContext());
        label.setText("★ Favorieten");
        label.setTextSize(10);
        label.setTextColor(0xFF2E6B4F);
        label.setTypeface(null, Typeface.BOLD);
        label.setPadding(0, 0, 0, dpToPx(4));
        llWaterChips.addView(label);

        LinearLayout rij = new LinearLayout(getContext());
        rij.setOrientation(LinearLayout.HORIZONTAL);
        llWaterChips.addView(rij);

        for (Viswater w : favorieten) {
            boolean geselecteerd = geselecteerdWater != null && geselecteerdWater.id == w.id;
            TextView chip = new TextView(getContext());
            chip.setText(w.naam);
            chip.setTextSize(12);
            chip.setTextColor(geselecteerd ? 0xFFFFFFFF : 0xFF2E6B4F);
            chip.setBackgroundColor(geselecteerd ? 0xFF2E6B4F : 0xFFE8F5EE);
            int p = dpToPx(8); int pv = dpToPx(5);
            chip.setPadding(p, pv, p, pv);
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT);
            lp.setMargins(0, 0, dpToPx(6), 0);
            chip.setLayoutParams(lp);
            final Viswater water = w;
            chip.setOnClickListener(v -> selecteerWater(water));
            rij.addView(chip);
        }
    }

    private void toonWaterZoekDialog() {
        if (getContext() == null) return;

        // Bouw de dialog view
        LinearLayout root = new LinearLayout(getContext());
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(0xFFFFFFFF);

        // Zoekbalk
        android.widget.EditText zoek = new android.widget.EditText(getContext());
        zoek.setHint("Zoek water...");
        zoek.setSingleLine(true);
        zoek.setBackgroundColor(0xFFF5F5F5);
        int zp = dpToPx(14);
        zoek.setPadding(zp, dpToPx(12), zp, dpToPx(12));
        root.addView(zoek);

        // Scheidingslijn
        View lijn = new View(getContext());
        lijn.setBackgroundColor(0xFFDDDDDD);
        lijn.setLayoutParams(new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, dpToPx(1)));
        root.addView(lijn);

        // Scrollbare lijst
        android.widget.ScrollView scroll = new android.widget.ScrollView(getContext());
        scroll.setLayoutParams(new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, dpToPx(400)));
        LinearLayout lijst = new LinearLayout(getContext());
        lijst.setOrientation(LinearLayout.VERTICAL);
        scroll.addView(lijst);
        root.addView(scroll);

        androidx.appcompat.app.AlertDialog dialog = new androidx.appcompat.app.AlertDialog.Builder(requireContext())
                .setTitle("Kies viswater")
                .setView(root)
                .setNegativeButton("Annuleren", null)
                .create();

        // Vul lijst initieel
        vulZoekLijst(lijst, alleWateren, dialog);

        // Filter bij typen
        zoek.addTextChangedListener(new android.text.TextWatcher() {
            public void beforeTextChanged(CharSequence s, int a, int b, int c) {}
            public void onTextChanged(CharSequence s, int a, int b, int c) {
                String q = s.toString().toLowerCase(Locale.ROOT).trim();
                List<Viswater> gefilterd = new ArrayList<>();
                for (Viswater w : alleWateren) {
                    if (q.isEmpty() || w.naam.toLowerCase(Locale.ROOT).contains(q)
                            || (w.type != null && w.type.toLowerCase(Locale.ROOT).contains(q))) {
                        gefilterd.add(w);
                    }
                }
                vulZoekLijst(lijst, gefilterd, dialog);
            }
            public void afterTextChanged(android.text.Editable s) {}
        });

        dialog.show();
    }

    private void vulZoekLijst(LinearLayout lijst, List<Viswater> wateren,
                               androidx.appcompat.app.AlertDialog dialog) {
        lijst.removeAllViews();
        for (Viswater w : wateren) {
            boolean geselecteerd = geselecteerdWater != null && geselecteerdWater.id == w.id;

            LinearLayout rij = new LinearLayout(getContext());
            rij.setOrientation(LinearLayout.VERTICAL);
            int pad = dpToPx(14);
            rij.setPadding(pad, dpToPx(10), pad, dpToPx(10));
            rij.setBackgroundColor(geselecteerd ? 0xFFE8F5EE : 0xFFFFFFFF);

            // Naam + ster
            LinearLayout naamRij = new LinearLayout(getContext());
            naamRij.setOrientation(LinearLayout.HORIZONTAL);

            TextView tvNaam = new TextView(getContext());
            tvNaam.setText((w.favoriet ? "★ " : "") + w.naam);
            tvNaam.setTextSize(15);
            tvNaam.setTextColor(geselecteerd ? 0xFF2E6B4F : 0xFF17362C);
            tvNaam.setTypeface(null, geselecteerd ? Typeface.BOLD : Typeface.NORMAL);
            LinearLayout.LayoutParams lpN = new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1);
            tvNaam.setLayoutParams(lpN);
            naamRij.addView(tvNaam);

            if (geselecteerd) {
                TextView check = new TextView(getContext());
                check.setText("✓");
                check.setTextSize(16);
                check.setTextColor(0xFF2E6B4F);
                naamRij.addView(check);
            }
            rij.addView(naamRij);

            // Sub: type · diepte · breedte
            String sub = joinn(w.type,
                    w.diepte != null && !w.diepte.isEmpty() ? w.diepte : null,
                    w.breedte != null && !w.breedte.isEmpty() ? w.breedte : null);
            if (!sub.isEmpty()) {
                TextView tvSub = new TextView(getContext());
                tvSub.setText(sub);
                tvSub.setTextSize(12);
                tvSub.setTextColor(0xFF888888);
                rij.addView(tvSub);
            }

            // Scheidingslijn
            View lijn = new View(getContext());
            lijn.setBackgroundColor(0xFFEEEEEE);
            lijn.setLayoutParams(new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, dpToPx(1)));

            final Viswater water = w;
            rij.setOnClickListener(v -> {
                dialog.dismiss();
                selecteerWater(water);
            });
            rij.setOnLongClickListener(v -> { toggleFavoriet(water); return true; });

            lijst.addView(rij);
            lijst.addView(lijn);
        }
    }

    private void selecteerWater(Viswater water) {
        geselecteerdWater = water;
        requireContext().getSharedPreferences(PREF_UI, 0).edit()
                .putString(PREF_WATER, water.naam).apply();
        tvGeselecteerdWater.setText(water.naam);
        tvGeselecteerdWater.setTextColor(0xFF17362C);
        tvGeselecteerdWater.setTypeface(null, Typeface.BOLD);
        bouwWaterLijst();
        updateWaterSelectie(water);
        laadWeerVoorWater(water);
        updateAdvies();
        autoCheckWedstrijd();
    }

    private String joinn(String... parts) {
        StringBuilder sb = new StringBuilder();
        for (String p : parts) if (p != null && !p.isEmpty()) { if (sb.length() > 0) sb.append(" · "); sb.append(p); }
        return sb.toString();
    }

    private int dpToPx(int dp) {
        return (int) (dp * getResources().getDisplayMetrics().density);
    }

    private void toggleFavoriet(Viswater water) {
        ExecutorService ex = Executors.newSingleThreadExecutor();
        ex.execute(() -> {
            water.favoriet = !water.favoriet;
            AppDatabase.get(requireContext()).viswaterDao().update(water);
            if (getActivity() != null) {
                getActivity().runOnUiThread(() -> {
                    String msg = water.favoriet ? water.naam + " toegevoegd aan favorieten" : water.naam + " verwijderd uit favorieten";
                    Toast.makeText(getContext(), msg, Toast.LENGTH_SHORT).show();
                    bouwWaterLijst();
                    if (geselecteerdWater != null && geselecteerdWater.id == water.id) {
                        updateWaterInfoKaart(water);
                    }
                });
            }
        });
        ex.shutdown();
    }

    private void updateWaterSelectie(Viswater water) {
        tvGeselecteerdWater.setText("📍 " + water.naam);
        toonWaterOpKaart(water);
        updateWaterInfoKaart(water);
    }

    private void toonWaterOpKaart(Viswater water) {
        if (mapView == null) return;
        if (water.lat != 0 || water.lon != 0) {
            GeoPoint punt = new GeoPoint(water.lat, water.lon);
            mapView.getController().setCenter(punt);
            mapView.getController().setZoom(16.0);
            mapView.getOverlays().clear();
            Marker m = new Marker(mapView);
            m.setPosition(punt);
            m.setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM);
            m.setTitle(water.naam);
            mapView.getOverlays().add(m);
            mapView.invalidate();

            tvWaterCoords.setText(String.format(Locale.US, "%.4f, %.4f", water.lat, water.lon));
            btnGoogleMaps.setVisibility(View.VISIBLE);
            btnGoogleMaps.setOnClickListener(v -> openGoogleMaps(water));
        } else {
            tvWaterCoords.setText("Geen coördinaten bekend");
            btnGoogleMaps.setVisibility(View.GONE);
        }
    }

    private void openGoogleMaps(Viswater water) {
        Uri uri = Uri.parse("geo:" + water.lat + "," + water.lon + "?q=" + water.lat + "," + water.lon + "(" + Uri.encode(water.naam) + ")");
        Intent intent = new Intent(Intent.ACTION_VIEW, uri);
        intent.setPackage("com.google.android.apps.maps");
        if (intent.resolveActivity(requireActivity().getPackageManager()) != null) {
            startActivity(intent);
        } else {
            // Fallback: open in browser
            Uri fallback = Uri.parse("https://maps.google.com/?q=" + water.lat + "," + water.lon);
            startActivity(new Intent(Intent.ACTION_VIEW, fallback));
        }
    }

    private void updateWaterInfoKaart(Viswater water) {
        cardWaterinfo.setVisibility(View.VISIBLE);
        tvFavToggle.setText(water.favoriet ? "★ Favoriet" : "☆ Favoriet");
        tvFavToggle.setTextColor(water.favoriet ? 0xFFE6A817 : 0xFF2E6B4F);
        tvFavToggle.setOnClickListener(v -> toggleFavoriet(water));

        tvWiType.setText(water.type != null && !water.type.isEmpty() ? water.type : "—");
        tvWiDiepte.setText(water.diepte != null && !water.diepte.isEmpty() ? water.diepte : "—");
        tvWiBreedte.setText(water.breedte != null && !water.breedte.isEmpty() ? water.breedte : "—");
        tvWiHengel.setText(water.hengel != null && !water.hengel.isEmpty() ? water.hengel : "—");
        tvWiKorf.setText(water.korf != null && !water.korf.isEmpty() ? water.korf : "—");
        tvWiAas.setText(water.aas != null && !water.aas.isEmpty() ? water.aas : "—");
        tvWiStek.setText(water.stekTip != null && !water.stekTip.isEmpty() ? water.stekTip : "—");
    }

    private void laadWeer() {
        if (geselecteerdWater != null && heeftCoords(geselecteerdWater)) {
            laadWeerVoorWater(geselecteerdWater);
            return;
        }
        if (ActivityCompat.checkSelfPermission(requireContext(), Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            fetchWeer(52.37, 4.90, "Nederland");
            requestPermissions(new String[]{Manifest.permission.ACCESS_FINE_LOCATION}, 1);
            return;
        }
        FusedLocationProviderClient client = LocationServices.getFusedLocationProviderClient(requireActivity());
        client.getLastLocation().addOnSuccessListener(location -> {
            if (location == null) {
                fetchWeer(52.37, 4.90, "Nederland");
            } else {
                fetchWeer(location.getLatitude(), location.getLongitude(), "Jouw locatie");
                if (mapView != null && geselecteerdWater == null) {
                    GeoPoint punt = new GeoPoint(location.getLatitude(), location.getLongitude());
                    mapView.getController().setCenter(punt);
                    mapView.getController().setZoom(12.0);
                }
            }
        });
    }

    private boolean heeftCoords(Viswater water) {
        return water != null && (water.lat != 0 || water.lon != 0);
    }

    private void laadWeerVoorWater(Viswater water) {
        if (!heeftCoords(water)) {
            laadWeer();
            return;
        }
        fetchWeer(water.lat, water.lon, water.naam);
    }

    private void fetchWeer(double lat, double lon, String locatieNaam) {
        if (tvLocatie != null) tvLocatie.setText(locatieNaam);
        ExecutorService ex = Executors.newSingleThreadExecutor();
        ex.execute(() -> {
            try {
                WeatherService.WeatherResult result = WeatherService.fetch(lat, lon);
                if (getActivity() != null) {
                    getActivity().runOnUiThread(() -> {
                        huidigWeer = result;
                        vulWeerIn(result);
                        updateAdvies();
                    });
                }
            } catch (Exception e) {
                if (getActivity() != null && tvOmschrijving != null) {
                    getActivity().runOnUiThread(() -> tvOmschrijving.setText("Weer niet beschikbaar"));
                }
            }
        });
        ex.shutdown();
    }

    private void vulWeerIn(WeatherService.WeatherResult r) {
        WeatherDay vandaag = new WeatherDay();
        vandaag.weatherCode = r.codeNu;
        tvTempNu.setText((int) r.tempNu + "°C");
        tvMinMax.setText(String.format(Locale.getDefault(), "Min %.0f° / Max %.0f°", r.tempMin, r.tempMax));
        tvOmschrijving.setText(vandaag.omschrijving());
        tvEmojiNu.setText(vandaag.emoji());
        tvWind.setText(String.format(Locale.getDefault(), "💨 %.0f km/u", r.windNu));
        tvNeerslag.setText(String.format(Locale.getDefault(), "🌧 %.1f mm", r.neerslagVandaag));
        if (r.watertemp > 0) {
            tvNeerslag.setText(tvNeerslag.getText() + "   🌊 " + String.format(Locale.getDefault(), "%.0f°C water", r.watertemp));
        }

        if (ll5Dagen == null) return;
        ll5Dagen.removeAllViews();
        herstelGeselecteerdeWeerDag(r);
        int dagPad = dpToPx(6);
        int maxDagen = Math.min(5, r.dagen.size());
        for (int index = 0; index < maxDagen; index++) {
            WeatherDay dag = r.dagen.get(index);
            boolean geselecteerd = geselecteerdeWeerDag != null && dag.datum.equals(geselecteerdeWeerDag.datum);
            LinearLayout col = new LinearLayout(getContext());
            col.setOrientation(LinearLayout.VERTICAL);
            col.setGravity(Gravity.CENTER);
            col.setBackgroundColor(geselecteerd ? 0xFF7DBA43 : 0x22FFFFFF); // lichte witte overlay zodat emoji's poppen
            col.setPadding(dagPad, dagPad, dagPad, dagPad);
            col.setMinimumHeight(dpToPx(96));
            LinearLayout.LayoutParams colLp = new LinearLayout.LayoutParams(0, dpToPx(96), 1);
            colLp.setMargins(dpToPx(2), 0, dpToPx(2), 0);
            col.setLayoutParams(colLp);

            TextView d = new TextView(getContext()); d.setText(dag.dag); d.setTextColor(0xFFCCFFDD); d.setTextSize(12); d.setGravity(Gravity.CENTER); col.addView(d);
            TextView e = new TextView(getContext()); e.setText(dag.emoji()); e.setTextSize(32); e.setGravity(Gravity.CENTER); col.addView(e);
            TextView t = new TextView(getContext()); t.setText(String.format(Locale.getDefault(), "%.0f°/%.0f°", dag.tempMin, dag.tempMax)); t.setTextColor(0xFFFFFFFF); t.setTextSize(12); t.setTypeface(null, Typeface.BOLD); t.setGravity(Gravity.CENTER); col.addView(t);
            TextView w = new TextView(getContext()); w.setText(String.format(Locale.getDefault(), "%.0f km/u", dag.windMax)); w.setTextColor(0xFFBBEECC); w.setTextSize(11); w.setGravity(Gravity.CENTER); col.addView(w);

            col.setOnClickListener(v -> selecteerWeerDag(dag));
            ll5Dagen.addView(col);
        }
        vulVisscoreIn(actiefWeerVoorAdvies());
    }

    private void herstelGeselecteerdeWeerDag(WeatherService.WeatherResult r) {
        String opgeslagen = requireContext().getSharedPreferences(PREF_UI, 0).getString(PREF_WEER_DAG, "");
        geselecteerdeWeerDag = null;
        for (WeatherDay dag : r.dagen) {
            if (dag.datum.equals(opgeslagen)) {
                geselecteerdeWeerDag = dag;
                return;
            }
        }
        if (!r.dagen.isEmpty()) {
            geselecteerdeWeerDag = r.dagen.get(0);
            requireContext().getSharedPreferences(PREF_UI, 0).edit()
                    .putString(PREF_WEER_DAG, geselecteerdeWeerDag.datum)
                    .apply();
        }
    }

    private void selecteerWeerDag(WeatherDay dag) {
        geselecteerdeWeerDag = dag;
        requireContext().getSharedPreferences(PREF_UI, 0).edit().putString(PREF_WEER_DAG, dag.datum).apply();
        if (huidigWeer != null) {
            vulWeerIn(huidigWeer);
        }
        updateAdvies();
        autoCheckWedstrijd();
    }

    private WeatherService.WeatherResult actiefWeerVoorAdvies() {
        if (huidigWeer == null || geselecteerdeWeerDag == null) {
            return huidigWeer;
        }
        WeatherService.WeatherResult r = new WeatherService.WeatherResult();
        r.tempNu = (geselecteerdeWeerDag.tempMin + geselecteerdeWeerDag.tempMax) / 2.0;
        r.codeNu = geselecteerdeWeerDag.weatherCode;
        r.windNu = geselecteerdeWeerDag.windMax;
        r.tempMin = geselecteerdeWeerDag.tempMin;
        r.tempMax = geselecteerdeWeerDag.tempMax;
        r.neerslagVandaag = geselecteerdeWeerDag.neerslag;
        r.watertemp = huidigWeer.watertemp;
        r.dagen = huidigWeer.dagen;
        return r;
    }

    private void vulVisscoreIn(WeatherService.WeatherResult r) {
        int score = berekenVisscore(r);
        String sterren = sterren(score);

        tvVisscoretSterren.setText(sterren);
        tvVisscoretSterren.setTextColor(score >= 4 ? 0xFF2E6B4F : score >= 2 ? 0xFFB8860B : 0xFFCC4444);

        String label;
        int labelColor;
        if (score >= 5) { label = "Uitstekend visweer!"; labelColor = 0xFF2E6B4F; }
        else if (score == 4) { label = "Goed visweer"; labelColor = 0xFF4A8F6A; }
        else if (score == 3) { label = "Redelijk visweer"; labelColor = 0xFF8B6914; }
        else if (score == 2) { label = "Matig visweer"; labelColor = 0xFFCC5500; }
        else { label = "Slecht visweer"; labelColor = 0xFFCC0000; }
        tvVisscoretLabel.setText(label);
        tvVisscoretLabel.setTextColor(labelColor);

        tvWsTemp.setText((int) r.tempNu + "°C");
        tvWsWind.setText(String.format(Locale.getDefault(), "%.0f km/u", r.windNu));
        tvWsRegen.setText(String.format(Locale.getDefault(), "%.1f mm", r.neerslagVandaag));
        tvWsConditie.setText(conditieTekst(r));

        tvWsTip.setText(visWeerTip(r, score));
    }

    private int berekenVisscore(WeatherService.WeatherResult r) {
        int score = 5;
        // Wind
        if (r.windNu > 45) score -= 3;
        else if (r.windNu > 30) score -= 2;
        else if (r.windNu > 20) score -= 1;
        // Temperatuur
        if (r.tempNu < 3) score -= 2;
        else if (r.tempNu < 8) score -= 1;
        else if (r.tempNu > 30) score -= 1;
        // Neerslag
        if (r.neerslagVandaag > 8) score -= 1;
        // Bonus ideale omstandigheden
        if (r.tempNu >= 10 && r.tempNu <= 22 && r.windNu < 12) score = Math.min(5, score + 1);
        return Math.max(1, Math.min(5, score));
    }

    private String conditieTekst(WeatherService.WeatherResult r) {
        if (r.windNu > 30) return "Veel wind";
        if (r.neerslagVandaag > 5) return "Veel neerslag";
        if (r.tempNu < 8) return "Koud water";
        if (r.tempNu > 25) return "Warm, traag";
        if (r.windNu < 10 && r.tempNu >= 12) return "Ideaal";
        return "Normaal";
    }

    private String visWeerTip(WeatherService.WeatherResult r, int score) {
        if (r.windNu > 30) return "Harde wind: gebruik zwaardere korf, clip en laag werpen. Vis korter dan normaal.";
        if (r.tempNu < 8) return "Koud water: vis langzamer, kleinere aasjes (pinky, 2 maden), lange onderlijn.";
        if (r.neerslagVandaag > 5) return "Veel regen: vis bij luwte, bindender voer. Vis zijn actief in regen.";
        if (r.tempNu > 25) return "Warm water: vis dieper, vroeg of laat op de dag. Kleine aasjes werken beter.";
        if (score >= 4) return "Prima omstandigheden. Normale aanpak werkt goed. Opbouwen en ontdekken.";
        return "Pas aanpak aan op actuele omstandigheden.";
    }

    private String sterren(int score) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < score; i++) sb.append("★");
        for (int i = score; i < 5; i++) sb.append("☆");
        return sb.toString();
    }

    private void laadStats() {
        ExecutorService ex = Executors.newSingleThreadExecutor();
        ex.execute(() -> {
            SessieDao dao = AppDatabase.get(requireContext()).sessieDao();
            String jaar = String.valueOf(LocalDate.now().getYear());
            int vangsten = dao.vissenDitJaar(jaar);
            int sessies = dao.totaalSessies();
            double gemiddeld = dao.gemiddeld();
            if (getActivity() != null) {
                getActivity().runOnUiThread(() -> {
                    tvStatVangsten.setText(String.valueOf(vangsten));
                    tvStatSessies.setText(String.valueOf(sessies));
                    tvStatGemiddeld.setText(gemiddeld > 0 ? String.format(Locale.getDefault(), "%.1f", gemiddeld) : "0");
                });
            }
        });
        ex.shutdown();
    }

    private void selecteerTechniek(String techniek) {
        vistechniek = techniek;
        requireContext().getSharedPreferences(PREF_UI, 0).edit().putString(PREF_TECHNIEK, techniek).apply();
        updateTechniekKnoppen();
        updateAdvies();
    }

    private void updateTechniekKnoppen() {
        boolean feeder = "feeder".equals(vistechniek);
        styleKnop(tvTechniekFeeder, feeder);
        styleKnop(tvTechniekStok, !feeder);
    }

    private void styleKnop(TextView tv, boolean actief) {
        android.graphics.drawable.GradientDrawable bg = new android.graphics.drawable.GradientDrawable();
        if (actief) {
            bg.setColor(0xFF7DBA43);
            bg.setStroke(dpToPx(2), 0xFF7DBA43);
            tv.setTextColor(0xFF17362C);
        } else {
            bg.setColor(0xFFEEF3F0);
            bg.setStroke(dpToPx(1), 0xFF2E6B4F);
            tv.setTextColor(0xFF2E6B4F);
        }
        bg.setCornerRadius(dpToPx(6));
        tv.setBackground(bg);
        tv.setTypeface(null, actief ? android.graphics.Typeface.BOLD : android.graphics.Typeface.NORMAL);
    }

    private void updateAdvies() {
        WeatherService.WeatherResult adviesWeer = actiefWeerVoorAdvies();
        FeederAdvies advies = FeederAdvies.genereer(geselecteerdWater, adviesWeer, dagdeel, vistechniek);
        tvWaterNaam.setText(geselecteerdWater != null ? geselecteerdWater.naam : "");
        tvDagdeelTip.setText(advies.dagdeelTip);
        tvHengel.setText(advies.hengelAdvies);
        tvKorfAdvies.setText(advies.korfAdvies);
        tvAasAdvies.setText(advies.aasAdvies);
        tvWeerReactie.setText(advies.weerReactie);
        tvVoerplek.setText(advies.voerplek);

        SessiePlan plan = SessiePlan.maak(geselecteerdWater, adviesWeer, dagdeel, vistechniek);
        tvPlanSamenvatting.setText(plan.samenvatting);
        tvStartAfstand.setText(plan.startAfstand);
        tvTweedeLijn.setText(plan.tweedeLijn);
        tvClip.setText(plan.clip);
        tvTiming.setText(plan.timing);
        tvRig.setText(plan.rig);
        tvKorfSet.setText(plan.korfSet);
        tvHooklength.setText(plan.hooklength);
        tvBaitPlan.setText(plan.bait);
        tvDoelvis.setText(plan.doelvis);
        tvBrasem.setText(plan.brasemAanpak);
        tvVoorn.setText(plan.voornAanpak);
        tvEersteUur.setText(plan.eersteUur);
        tvVoeropbouw.setText(plan.voeropbouw);
        tvRitme.setText(plan.ritme);
        tvPlanB.setText(plan.planB);
        tvChecklist.setText(plan.checklist);
    }

    private void autoCheckWedstrijd() {
        if (geselecteerdWater == null) {
            tvWedstrijdResultaat.setText("Selecteer een viswater om wedstrijdinformatie te laden.");
            tvWedstrijdResultaat.setTextColor(0xFF888888);
            return;
        }
        tvWedstrijdResultaat.setText("Ophalen voor " + geselecteerdWater.naam + "…");
        tvWedstrijdResultaat.setTextColor(0xFF888888);
        String waterNaam = geselecteerdWater.naam;
        LocalDate datum = actieveWedstrijdDatum();
        ExecutorService ex = Executors.newSingleThreadExecutor();
        ex.execute(() -> {
            CompetitieService.Resultaat r = CompetitieService.check(waterNaam, datum);
            if (getActivity() != null) {
                getActivity().runOnUiThread(() -> {
                    if (tvWedstrijdResultaat == null) return;
                    tvWedstrijdResultaat.setText(r.details);
                    // Kleur rood als er een wedstrijd is, groen als vrij
                    boolean wedstrijd = r.details != null
                            && !r.details.toLowerCase(Locale.ROOT).contains("geen")
                            && !r.details.toLowerCase(Locale.ROOT).contains("vrij");
                    tvWedstrijdResultaat.setTextColor(wedstrijd ? 0xFFCC4400 : 0xFF2E6B4F);
                });
            }
        });
        ex.shutdown();
    }

    private LocalDate actieveWedstrijdDatum() {
        if (geselecteerdeWeerDag != null && geselecteerdeWeerDag.datum != null && !geselecteerdeWeerDag.datum.isEmpty()) {
            try { return LocalDate.parse(geselecteerdeWeerDag.datum); } catch (Exception ignored) {}
        }
        String opgeslagen = requireContext().getSharedPreferences(PREF_UI, 0).getString(PREF_WEER_DAG, "");
        if (opgeslagen != null && !opgeslagen.isEmpty()) {
            try { return LocalDate.parse(opgeslagen); } catch (Exception ignored) {}
        }
        return LocalDate.now();
    }

    private void openLogboek() {
        requireActivity().getSupportFragmentManager()
                .beginTransaction()
                .replace(R.id.fragment_container, new LogboekFragment())
                .addToBackStack(null)
                .setTransition(FragmentTransaction.TRANSIT_FRAGMENT_OPEN)
                .commit();
    }

    private void openStekTimer() {
        requireActivity().getSupportFragmentManager()
                .beginTransaction()
                .replace(R.id.fragment_container, new StekTimerFragment())
                .addToBackStack(null)
                .setTransition(FragmentTransaction.TRANSIT_FRAGMENT_OPEN)
                .commit();
    }

    private void openStekken() {
        requireActivity().getSupportFragmentManager()
                .beginTransaction()
                .replace(R.id.fragment_container, new StekkenFragment())
                .addToBackStack(null)
                .setTransition(FragmentTransaction.TRANSIT_FRAGMENT_OPEN)
                .commit();
    }

    @Override
    public void onResume() {
        super.onResume();
        if (mapView != null) mapView.onResume();
        laadStats();
        dagdeel = requireContext().getSharedPreferences(PREF_UI, 0).getString(PREF_DAGDEEL, dagdeel);
        updateDagdeelKnoppen();
        if (huidigWeer != null) {
            vulWeerIn(huidigWeer);
            updateAdvies();
        }
        // herlaad wateren om favorieten bij te werken
        laadViswateren();
    }

    @Override
    public void onPause() {
        super.onPause();
        if (mapView != null) mapView.onPause();
    }

    @Override
    public void onRequestPermissionsResult(int req, @NonNull String[] perms, @NonNull int[] results) {
        if (req == 1 && results.length > 0 && results[0] == PackageManager.PERMISSION_GRANTED) laadWeer();
    }
}

