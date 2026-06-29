package nl.stekmaat.v2.fragment;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import nl.stekmaat.v2.R;
import nl.stekmaat.v2.data.AppDatabase;
import nl.stekmaat.v2.data.Viswater;

public class ViswaterenFragment extends Fragment {

    private LinearLayout llWateren;
    private TextView tvGeenWateren;

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_viswateren, container, false);

        llWateren = view.findViewById(R.id.ll_wateren);
        tvGeenWateren = view.findViewById(R.id.tv_geen_wateren);

        view.findViewById(R.id.btn_water_toevoegen).setOnClickListener(v -> toonToevoegenDialog());
        view.findViewById(R.id.fab_water).setOnClickListener(v -> toonToevoegenDialog());
        view.findViewById(R.id.btn_terug).setOnClickListener(v -> requireActivity().getSupportFragmentManager().popBackStack());

        laadWateren();
        return view;
    }

    @Override
    public void onResume() {
        super.onResume();
        laadWateren();
    }

    private void laadWateren() {
        ExecutorService ex = Executors.newSingleThreadExecutor();
        ex.execute(() -> {
            List<Viswater> bron = AppDatabase.get(requireContext()).viswaterDao().getAll();
            Map<String, Viswater> uniek = new LinkedHashMap<>();
            for (Viswater water : bron) {
                String sleutel = water.naam == null ? "" : water.naam.trim().toLowerCase(Locale.ROOT);
                if (sleutel.isEmpty()) sleutel = "water-" + water.id;
                if (!uniek.containsKey(sleutel)) uniek.put(sleutel, water);
            }
            List<Viswater> lijst = new java.util.ArrayList<>(uniek.values());
            if (getActivity() != null) {
                getActivity().runOnUiThread(() -> {
                    if (llWateren == null) return;
                    llWateren.removeAllViews();
                    if (lijst.isEmpty()) {
                        tvGeenWateren.setVisibility(View.VISIBLE);
                    } else {
                        tvGeenWateren.setVisibility(View.GONE);
                        for (Viswater w : lijst) voegWaterKaartToe(w);
                    }
                });
            }
        });
        ex.shutdown();
    }

    private void voegWaterKaartToe(Viswater w) {
        LinearLayout ll = new LinearLayout(getContext());
        ll.setOrientation(LinearLayout.VERTICAL);
        int pad = dpToPx(16);
        ll.setPadding(pad, dpToPx(12), pad, dpToPx(12));
        ll.setBackgroundColor(0xFFFFFFFF);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        lp.setMargins(dpToPx(12), 0, dpToPx(12), dpToPx(6));
        ll.setLayoutParams(lp);

        // Naam + favoriet ster
        LinearLayout naamRij = new LinearLayout(getContext());
        naamRij.setOrientation(LinearLayout.HORIZONTAL);

        TextView naam = new TextView(getContext());
        naam.setText((w.ingebouwd ? "" : "👤 ") + w.naam);
        naam.setTextSize(15);
        naam.setTextColor(0xFF17362C);
        naam.setTypeface(null, android.graphics.Typeface.BOLD);
        LinearLayout.LayoutParams lpN = new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1);
        naam.setLayoutParams(lpN);
        naamRij.addView(naam);

        TextView ster = new TextView(getContext());
        ster.setText(w.favoriet ? "★" : "☆");
        ster.setTextSize(18);
        ster.setTextColor(w.favoriet ? 0xFFFFCC00 : 0xFFCCCCCC);
        ster.setPadding(dpToPx(8), 0, 0, 0);
        ster.setOnClickListener(v -> toggleFavoriet(w));
        naamRij.addView(ster);
        ll.addView(naamRij);

        // Sub-info
        String sub = joinn(w.type,
                w.diepte != null && !w.diepte.isEmpty() ? "Diepte: " + w.diepte : null,
                w.breedte != null && !w.breedte.isEmpty() ? "Breedte: " + w.breedte : null);
        if (!sub.isEmpty()) {
            TextView tvSub = new TextView(getContext()); tvSub.setText(sub); tvSub.setTextSize(12); tvSub.setTextColor(0xFF888888); ll.addView(tvSub);
        }
        if (w.hengel != null && !w.hengel.isEmpty()) {
            TextView tv = new TextView(getContext()); tv.setText("🎣 " + w.hengel); tv.setTextSize(12); tv.setTextColor(0xFF555555); ll.addView(tv);
        }
        if (w.aas != null && !w.aas.isEmpty()) {
            TextView tv = new TextView(getContext()); tv.setText("🪱 " + w.aas); tv.setTextSize(12); tv.setTextColor(0xFF555555); ll.addView(tv);
        }
        if (w.stekTip != null && !w.stekTip.isEmpty()) {
            TextView tv = new TextView(getContext()); tv.setText("💡 " + w.stekTip); tv.setTextSize(12); tv.setTextColor(0xFF555555); ll.addView(tv);
        }

        if (w.lat != 0 || w.lon != 0) {
            TextView tv = new TextView(getContext());
            tv.setText(String.format(java.util.Locale.US, "%.4f, %.4f", w.lat, w.lon));
            tv.setTextSize(11);
            tv.setTextColor(0xFF66736A);
            ll.addView(tv);
        }

        ll.setOnClickListener(v -> toonBewerkenDialog(w));
        if (!w.ingebouwd) {
            ll.setOnLongClickListener(vw -> { verwijderWater(w); return true; });
        }

        llWateren.addView(ll);

        // Scheidingslijn
        View lijn = new View(getContext());
        lijn.setBackgroundColor(0xFFEEEEEE);
        LinearLayout.LayoutParams llijnp = new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, dpToPx(1));
        llijnp.setMargins(dpToPx(12), 0, dpToPx(12), 0);
        lijn.setLayoutParams(llijnp);
        llWateren.addView(lijn);
    }

    private void toggleFavoriet(Viswater water) {
        ExecutorService ex = Executors.newSingleThreadExecutor();
        ex.execute(() -> {
            water.favoriet = !water.favoriet;
            AppDatabase.get(requireContext()).viswaterDao().update(water);
            if (getActivity() != null) getActivity().runOnUiThread(this::laadWateren);
        });
        ex.shutdown();
    }

    private void verwijderWater(Viswater water) {
        new AlertDialog.Builder(requireContext())
            .setTitle("Water verwijderen?")
            .setMessage(water.naam + " verwijderen uit jouw lijst?")
            .setPositiveButton("Verwijderen", (d, w) -> {
                ExecutorService ex = Executors.newSingleThreadExecutor();
                ex.execute(() -> {
                    AppDatabase.get(requireContext()).viswaterDao().delete(water);
                    if (getActivity() != null) getActivity().runOnUiThread(this::laadWateren);
                });
                ex.shutdown();
            })
            .setNegativeButton("Annuleren", null)
            .show();
    }

    private void toonToevoegenDialog() {
        toonWaterDialog(null);
    }

    private void toonBewerkenDialog(Viswater water) {
        toonWaterDialog(water);
    }

    private void toonWaterDialog(Viswater bestaand) {
        View dv = LayoutInflater.from(getContext()).inflate(R.layout.dialog_add_viswater, null);
        EditText etNaam     = dv.findViewById(R.id.et_naam);
        EditText etType     = dv.findViewById(R.id.et_type);
        EditText etDiepte   = dv.findViewById(R.id.et_diepte);
        EditText etBreedte  = dv.findViewById(R.id.et_breedte);
        EditText etLat      = dv.findViewById(R.id.et_lat);
        EditText etLon      = dv.findViewById(R.id.et_lon);
        EditText etHengel   = dv.findViewById(R.id.et_hengel);
        EditText etKorf     = dv.findViewById(R.id.et_korf);
        EditText etAas      = dv.findViewById(R.id.et_aas);
        EditText etStekTip  = dv.findViewById(R.id.et_stek_tip);

        if (bestaand != null) {
            etNaam.setText(bestaand.naam);
            etType.setText(bestaand.type);
            etDiepte.setText(bestaand.diepte);
            etBreedte.setText(bestaand.breedte);
            if (bestaand.lat != 0) etLat.setText(String.valueOf(bestaand.lat));
            if (bestaand.lon != 0) etLon.setText(String.valueOf(bestaand.lon));
            etHengel.setText(bestaand.hengel);
            etKorf.setText(bestaand.korf);
            etAas.setText(bestaand.aas);
            etStekTip.setText(bestaand.stekTip);
        }

        new AlertDialog.Builder(requireContext())
            .setTitle(bestaand == null ? "Viswater toevoegen" : "Viswater bewerken")
            .setView(dv)
            .setPositiveButton(bestaand == null ? "Opslaan" : "Bijwerken", (dialog, which) -> {
                String naam = etNaam.getText().toString().trim();
                if (naam.isEmpty()) { Toast.makeText(getContext(), "Vul minimaal de naam in", Toast.LENGTH_SHORT).show(); return; }
                Viswater vw = bestaand == null ? new Viswater() : bestaand;
                vw.naam = naam;
                vw.type = etType.getText().toString().trim();
                vw.diepte = etDiepte.getText().toString().trim();
                vw.breedte = etBreedte.getText().toString().trim();
                vw.lat = parseDouble(etLat.getText().toString());
                vw.lon = parseDouble(etLon.getText().toString());
                vw.hengel = etHengel.getText().toString().trim();
                vw.korf = etKorf.getText().toString().trim();
                vw.aas = etAas.getText().toString().trim();
                vw.stekTip = etStekTip.getText().toString().trim();
                if (bestaand == null) vw.ingebouwd = false;
                slaWaterOp(vw);
            })
            .setNegativeButton("Annuleren", null)
            .show();
    }

    private void slaWaterOp(Viswater vw) {
        ExecutorService ex = Executors.newSingleThreadExecutor();
        ex.execute(() -> {
            if (vw.id > 0) {
                AppDatabase.get(requireContext()).viswaterDao().update(vw);
            } else {
                AppDatabase.get(requireContext()).viswaterDao().insert(vw);
            }
            if (getActivity() != null) getActivity().runOnUiThread(this::laadWateren);
        });
        ex.shutdown();
    }

    private double parseDouble(String waarde) {
        try { return Double.parseDouble(waarde.trim().replace(",", ".")); } catch (Exception e) { return 0.0; }
    }

    private String joinn(String... parts) {
        StringBuilder sb = new StringBuilder();
        for (String p : parts) if (p != null && !p.isEmpty()) { if (sb.length() > 0) sb.append(" · "); sb.append(p); }
        return sb.toString();
    }

    private int dpToPx(int dp) {
        return (int) (dp * getResources().getDisplayMetrics().density);
    }
}

