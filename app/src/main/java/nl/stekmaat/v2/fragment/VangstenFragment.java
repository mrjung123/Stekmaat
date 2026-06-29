package nl.stekmaat.v2.fragment;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import nl.stekmaat.v2.R;
import nl.stekmaat.v2.data.AppDatabase;
import nl.stekmaat.v2.data.Vangst;
import nl.stekmaat.v2.data.VangstDao;

public class VangstenFragment extends Fragment {

    private RecyclerView rv;
    private TextView tvGeen;
    private EditText etZoek;
    private VangstAdapter adapter;
    private List<Vangst> vangsten = new ArrayList<>();

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_vangsten, container, false);

        rv = view.findViewById(R.id.rv_vangsten);
        tvGeen = view.findViewById(R.id.tv_geen_vangsten);
        etZoek = view.findViewById(R.id.et_zoek);

        adapter = new VangstAdapter(vangsten, this::verwijderVangst);
        rv.setLayoutManager(new LinearLayoutManager(getContext()));
        rv.setAdapter(adapter);

        etZoek.addTextChangedListener(new TextWatcher() {
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            public void onTextChanged(CharSequence s, int start, int before, int count) { laadVangsten(s.toString()); }
            public void afterTextChanged(Editable s) {}
        });

        FloatingActionButton fab = view.findViewById(R.id.fab_toevoegen);
        fab.setOnClickListener(v -> toonToevoegenDialog());

        laadVangsten("");
        return view;
    }

    private void laadVangsten(String zoek) {
        ExecutorService ex = Executors.newSingleThreadExecutor();
        ex.execute(() -> {
            VangstDao dao = AppDatabase.get(requireContext()).vangstDao();
            List<Vangst> lijst = zoek.isEmpty() ? dao.getAll() : dao.zoekOpWater(zoek);
            if (getActivity() != null) {
                getActivity().runOnUiThread(() -> {
                    vangsten.clear();
                    vangsten.addAll(lijst);
                    adapter.notifyDataSetChanged();
                    tvGeen.setVisibility(vangsten.isEmpty() ? View.VISIBLE : View.GONE);
                    rv.setVisibility(vangsten.isEmpty() ? View.GONE : View.VISIBLE);
                });
            }
        });
        ex.shutdown();
    }

    private void toonToevoegenDialog() {
        View dialogView = LayoutInflater.from(getContext()).inflate(R.layout.dialog_add_vangst, null);
        EditText etVissoort = dialogView.findViewById(R.id.et_vissoort);
        EditText etGewicht = dialogView.findViewById(R.id.et_gewicht);
        EditText etWater = dialogView.findViewById(R.id.et_water);
        EditText etAas = dialogView.findViewById(R.id.et_aas);
        EditText etNotitie = dialogView.findViewById(R.id.et_notitie);

        new AlertDialog.Builder(requireContext())
                .setTitle("Vangst toevoegen")
                .setView(dialogView)
                .setPositiveButton("Opslaan", (dialog, which) -> {
                    String vissoort = etVissoort.getText().toString().trim();
                    String gewichtStr = etGewicht.getText().toString().trim();
                    if (vissoort.isEmpty() || gewichtStr.isEmpty()) {
                        Toast.makeText(getContext(), "Vissoort en gewicht zijn verplicht", Toast.LENGTH_SHORT).show();
                        return;
                    }
                    double gewicht;
                    try { gewicht = Double.parseDouble(gewichtStr); }
                    catch (NumberFormatException e) {
                        Toast.makeText(getContext(), "Ongeldig gewicht", Toast.LENGTH_SHORT).show();
                        return;
                    }
                    Vangst v = new Vangst();
                    v.datum = LocalDate.now().toString();
                    v.vissoort = vissoort;
                    v.gewicht = gewicht;
                    v.water = etWater.getText().toString().trim();
                    v.aas = etAas.getText().toString().trim();
                    v.notitie = etNotitie.getText().toString().trim();
                    slaVangstOp(v);
                })
                .setNegativeButton("Annuleren", null)
                .show();
    }

    private void slaVangstOp(Vangst v) {
        ExecutorService ex = Executors.newSingleThreadExecutor();
        ex.execute(() -> {
            AppDatabase.get(requireContext()).vangstDao().insert(v);
            if (getActivity() != null) {
                getActivity().runOnUiThread(() -> {
                    Toast.makeText(getContext(), "Vangst opgeslagen!", Toast.LENGTH_SHORT).show();
                    laadVangsten(etZoek.getText().toString());
                });
            }
        });
        ex.shutdown();
    }

    private void verwijderVangst(Vangst v) {
        new AlertDialog.Builder(requireContext())
                .setTitle("Verwijderen?")
                .setMessage("Weet je zeker dat je deze vangst wilt verwijderen?")
                .setPositiveButton("Verwijderen", (d, w) -> {
                    ExecutorService ex = Executors.newSingleThreadExecutor();
                    ex.execute(() -> {
                        AppDatabase.get(requireContext()).vangstDao().delete(v);
                        if (getActivity() != null) {
                            getActivity().runOnUiThread(() -> laadVangsten(etZoek.getText().toString()));
                        }
                    });
                    ex.shutdown();
                })
                .setNegativeButton("Annuleren", null)
                .show();
    }

    // --- Adapter ---

    static class VangstAdapter extends RecyclerView.Adapter<VangstAdapter.VH> {
        private final List<Vangst> lijst;
        private final OnVerwijderListener listener;

        interface OnVerwijderListener { void onVerwijder(Vangst v); }

        VangstAdapter(List<Vangst> lijst, OnVerwijderListener listener) {
            this.lijst = lijst;
            this.listener = listener;
        }

        @NonNull
        @Override
        public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_vangst, parent, false);
            return new VH(v);
        }

        @Override
        public void onBindViewHolder(@NonNull VH h, int pos) {
            Vangst v = lijst.get(pos);
            h.tvGewicht.setText(String.format(Locale.getDefault(), "%.1f", v.gewicht));
            h.tvVissoort.setText(v.vissoort);
            h.tvWater.setText(v.water.isEmpty() ? "" : "📍 " + v.water);
            h.tvAas.setText(v.aas.isEmpty() ? "" : "🪱 " + v.aas);
            h.tvDatum.setText(v.datum);
            h.itemView.setOnLongClickListener(lv -> { listener.onVerwijder(v); return true; });
        }

        @Override
        public int getItemCount() { return lijst.size(); }

        static class VH extends RecyclerView.ViewHolder {
            TextView tvGewicht, tvVissoort, tvWater, tvAas, tvDatum;
            VH(View v) {
                super(v);
                tvGewicht = v.findViewById(R.id.tv_gewicht);
                tvVissoort = v.findViewById(R.id.tv_vissoort);
                tvWater = v.findViewById(R.id.tv_water);
                tvAas = v.findViewById(R.id.tv_aas);
                tvDatum = v.findViewById(R.id.tv_datum);
            }
        }
    }
}

