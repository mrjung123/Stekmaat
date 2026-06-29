package nl.stekmaat.v2.fragment;

import android.content.Context;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;

import com.bumptech.glide.Glide;
import com.bumptech.glide.load.resource.bitmap.RoundedCorners;
import com.bumptech.glide.request.RequestOptions;

import nl.stekmaat.v2.R;

public class VisEncyclopedieFragment extends Fragment {

    private static final int KLEUR_ACHTERGROND  = 0xFFF0F5F2;
    private static final int KLEUR_GROEN_HEADER = 0xFF2E6B4F;
    private static final int KLEUR_DONKERGROEN  = 0xFF17362C;
    private static final int KLEUR_WIT          = 0xFFFFFFFF;
    private static final int KLEUR_SCHEIDING    = 0xFFDDEEE5;
    private static final int KLEUR_LABEL        = 0xFF4A8B6A;
    private static final int KLEUR_ACHTERGROND_DETAIL = 0xFFF5FAF7;

    // ── Visdata ───────────────────────────────────────────────────

    private static class Vis {
        final String naam;
        final int fotoRes;
        final String fotoUrl;
        final int kleur;
        final String samenvatting;
        final String standplaats;
        final String aas;
        final String techniek;
        final String tip;

        Vis(String naam, int fotoRes, String fotoUrl, int kleur, String samenvatting,
            String standplaats, String aas, String techniek, String tip) {
            this.naam        = naam;
            this.fotoRes     = fotoRes;
            this.fotoUrl     = fotoUrl;
            this.kleur       = kleur;
            this.samenvatting = samenvatting;
            this.standplaats = standplaats;
            this.aas         = aas;
            this.techniek    = techniek;
            this.tip         = tip;
        }
    }

    private static final Vis[] VISSEN = {
        new Vis("Brasem", R.drawable.fish_brasem,
                "https://upload.wikimedia.org/wikipedia/commons/f/fb/Carp_bream1.jpg", 0xFF1B6B3A,
                "Apr – Okt · Groot · Bodemvis",
                "Diepe rustige plekken: kanalen, meren; 1–4 m diep",
                "Maïs, rode wormen, bloodworm, vismeel pasta",
                "Zware feeder op bodem; lange staart 50–80 cm",
                "Gooi exact op dezelfde plek — brasem verzamelt zich op één punt"),

        new Vis("Karper", R.drawable.fish_karper,
                "https://upload.wikimedia.org/wikipedia/commons/3/3b/Cyprinus_carpio_2008_G1_%28cropped%29.jpg", 0xFF8B4513,
                "Mei – Okt · Groot · Actief 18–24°C",
                "Ondiep bij oeverbegroeiing, kreken en vijvers; 0,5–3 m",
                "Boilies, sweetcorn, tigernoten, pellets, maïs",
                "Method feeder of inline met korte staart 10–20 cm",
                "Pre-baiten loont: strooi 's avonds al voer voor een ochtendsessie"),

        new Vis("Ruisvoorn", R.drawable.fish_voorn,
                "https://upload.wikimedia.org/wikipedia/commons/4/41/Scardinius_erythropthalmus_2009_G1.jpg", 0xFF2E6B9F,
                "Heel jaar · Middelgroot · Schuchter",
                "Langzaam water bij waterplanten en obstakels; 0,5–2 m",
                "Rode wormen, maïs, brood, maden",
                "Lichte feeder of vaste stok; dunne onderlijn 0,10 mm",
                "Bijt snel en schuchtig — aanslaan zodra de tip beweegt"),

        new Vis("Pos", R.drawable.fish_pos,
                "https://upload.wikimedia.org/wikipedia/commons/4/4f/Gymnocephalus_cernuus_P%C3%A4rnu_River_Estonia_2010-01-06.jpg", 0xFF5C7A3E,
                "Heel jaar · Klein · Ook in winter actief",
                "Modderige bodem in meren en kanalen; 1–4 m",
                "Rode wormen, bloodworm, kleine maden",
                "Kleine feeder; gevoelige quivertip (0,5 oz)",
                "Pos bijt zacht en langzaam — gebruik een lichte tip"),

        new Vis("Snoekbaars", R.drawable.fish_snoekbaars,
                "https://upload.wikimedia.org/wikipedia/commons/6/63/Sander_lucioperca_1.jpg", 0xFF4A5568,
                "Sep – Mrt · Groot roofvis · Schemerviser",
                "Diep open water bij bodemstructuren; 3–8 m",
                "Dode vis (sprot, spiering), grote worm, visstrip",
                "Zware ledger met grote haak; lange staart 60–100 cm",
                "Voedt in schemering — vroeg ochtend of rond zonsondergang"),

        new Vis("Baars", R.drawable.fish_baars,
                "https://upload.wikimedia.org/wikipedia/commons/0/0f/Barsche_im_See_%28Jungfische%29.jpg", 0xFF2D6A4F,
                "Heel jaar · Middelgroot · Schoolvis",
                "Bij structuur: palen, bruggen, oever; ondiep tot 3 m",
                "Rode wormen, kleine vis, maden",
                "Lichte feeder of vaste stok bij obstakels",
                "Eén vangst betekent meer — baars zwemt in scholen"),

        new Vis("Blankvoorn", R.drawable.fish_blankvoorn,
                "https://upload.wikimedia.org/wikipedia/commons/d/dd/Rutilus_rutilus_by_Algirdas_cropped.jpg", 0xFF457B9D,
                "Apr – Okt · Klein · Schoolvis",
                "Ondiep 30 cm–2 m; bij oevervegetatie in scholen",
                "Maden, pinkies, brood, kleine stukjes worm",
                "Lichte feeder; haak maat 16–18 met 1–2 maden",
                "Maak je voer los en fijn — blankvoorn wil zwevend voer"),

        new Vis("Zeelt", R.drawable.fish_zeelt,
                "https://upload.wikimedia.org/wikipedia/commons/thumb/4/42/Tinca_tinca_Natural_History_Museum_University_of_Pisa.jpg/3840px-Tinca_tinca_Natural_History_Museum_University_of_Pisa.jpg", 0xFF386641,
                "Jun – Aug · Middelgroot · Schuw",
                "Modderige, begroeide vijvers bij waterplanten; 0,5–1,5 m",
                "Rode wormen, bloodworm, brood, maïs",
                "Open end feeder met zacht voer; korte staart",
                "Erg schuw — beweeg rustig en maak geen geluid op de oever"),

        new Vis("Kolblei", R.drawable.fish_kolblei,
                "https://upload.wikimedia.org/wikipedia/commons/0/01/Blicca_bjoerkna_underwater.jpg", 0xFF6B4226,
                "Apr – Sep · Middelgroot · Lijkt op brasem",
                "Kanalen en trage rivieren; 1–3 m",
                "Maïs, wormen, maden, pasta",
                "Zware feeder op bodem; korte tot middellange staart",
                "Bijt vaak samen met brasem — geduld loont"),

        new Vis("Winde", R.drawable.fish_winde,
                "https://upload.wikimedia.org/wikipedia/commons/c/cd/LeuciscusIdusWindeIde56cm_21-4-2009_16-46-58.JPG", 0xFF2D6A8F,
                "Apr – Aug · Middelgroot · Stromend water",
                "Rivieren en kanalen; mid-water tot bodem",
                "Maïs, wormen, insecten, brood",
                "Stroomfeeder met zwaarder gewicht",
                "Bijt goed op warm zonnig water — kies een heldere dag")
    };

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
        tvTitel.setText("Vissoorten");
        tvTitel.setTextColor(KLEUR_WIT);
        tvTitel.setTextSize(20f);
        tvTitel.setTypeface(null, Typeface.BOLD);

        header.addView(tvTerug);
        header.addView(tvTitel);
        root.addView(header, mpwc());

        // Subtitel
        TextView tvSub = new TextView(ctx);
        tvSub.setText("10 vissoorten voor feeder én vaste stok in Nederland");
        tvSub.setTextColor(KLEUR_LABEL);
        tvSub.setTextSize(13f);
        tvSub.setPadding(dp(ctx, 16), dp(ctx, 12), dp(ctx, 16), dp(ctx, 6));
        root.addView(tvSub, mpwc());

        // ── Vis kaarten ───────────────────────────────────────────
        for (Vis vis : VISSEN) {
            root.addView(maakVisKaart(ctx, vis), marginKaartLp(ctx));
        }

        // Voet
        TextView tvVoet = new TextView(ctx);
        tvVoet.setText("StekMaat · Vissoorten gids");
        tvVoet.setTextSize(11f);
        tvVoet.setTextColor(KLEUR_LABEL);
        tvVoet.setGravity(Gravity.CENTER);
        tvVoet.setPadding(0, dp(ctx, 16), 0, dp(ctx, 24));
        root.addView(tvVoet, mpwc());

        return scroll;
    }

    private LinearLayout maakVisKaart(Context ctx, Vis vis) {
        LinearLayout kaart = new LinearLayout(ctx);
        kaart.setOrientation(LinearLayout.VERTICAL);
        GradientDrawable bgKaart = new GradientDrawable();
        bgKaart.setColor(KLEUR_WIT);
        bgKaart.setCornerRadius(dp(ctx, 12));
        kaart.setBackground(bgKaart);
        kaart.setElevation(dp(ctx, 3));

        // Sober gesloten item; foto staat pas in de open detailweergave.
        LinearLayout banner = new LinearLayout(ctx);
        banner.setOrientation(LinearLayout.HORIZONTAL);
        banner.setGravity(Gravity.CENTER_VERTICAL);
        banner.setPadding(dp(ctx, 16), dp(ctx, 16), dp(ctx, 16), dp(ctx, 16));
        // Afgeronde bovenkant
        GradientDrawable bgBanner = new GradientDrawable();
        bgBanner.setColor(KLEUR_WIT);
        bgBanner.setCornerRadii(new float[]{
            dp(ctx,12), dp(ctx,12), dp(ctx,12), dp(ctx,12), 0, 0, 0, 0});
        banner.setBackground(bgBanner);
        banner.setClickable(true);
        banner.setFocusable(true);

        // Vis-foto links
        ImageView ivFoto = new ImageView(ctx);
        int fotoMaat = dp(ctx, 80);
        LinearLayout.LayoutParams fotoLp = new LinearLayout.LayoutParams(fotoMaat, fotoMaat);
        fotoLp.setMargins(0, 0, dp(ctx, 14), 0);
        ivFoto.setLayoutParams(fotoLp);
        ivFoto.setScaleType(ImageView.ScaleType.FIT_CENTER);
        GradientDrawable fotoPlaceholder = new GradientDrawable();
        fotoPlaceholder.setColor(0x33000000);
        fotoPlaceholder.setCornerRadius(dp(ctx, 8));
        ivFoto.setBackground(fotoPlaceholder);
        ivFoto.setVisibility(View.GONE);
        Object fotoBron = vis.fotoUrl == null || vis.fotoUrl.isEmpty() ? vis.fotoRes : vis.fotoUrl;
        Glide.with(ctx)
                .load(fotoBron)
                .apply(new RequestOptions()
                        .transform(new RoundedCorners(dp(ctx, 8)))
                        .placeholder(fotoPlaceholder)
                        .error(fotoPlaceholder))
                .into(ivFoto);
        banner.addView(ivFoto);

        // Naam + samenvatting rechts
        LinearLayout info = new LinearLayout(ctx);
        info.setOrientation(LinearLayout.VERTICAL);
        LinearLayout.LayoutParams infoLp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        info.setLayoutParams(infoLp);

        TextView tvNaam = new TextView(ctx);
        tvNaam.setText(vis.naam);
        tvNaam.setTextSize(20f);
        tvNaam.setTypeface(null, Typeface.BOLD);
        tvNaam.setTextColor(KLEUR_DONKERGROEN);
        info.addView(tvNaam, mpwc());

        TextView tvSamenvatting = new TextView(ctx);
        tvSamenvatting.setText(vis.samenvatting);
        tvSamenvatting.setTextSize(12f);
        tvSamenvatting.setTextColor(KLEUR_LABEL);
        info.addView(tvSamenvatting, mpwc());

        banner.addView(info);

        // Pijl rechts
        TextView tvPijl = new TextView(ctx);
        tvPijl.setText("›");
        tvPijl.setTextSize(24f);
        tvPijl.setTextColor(KLEUR_LABEL);
        tvPijl.setPadding(dp(ctx, 8), 0, 0, 0);
        banner.addView(tvPijl);

        kaart.addView(banner);

        // Detail blok (initieel verborgen)
        LinearLayout detail = new LinearLayout(ctx);
        detail.setOrientation(LinearLayout.VERTICAL);
        detail.setVisibility(View.GONE);
        detail.setBackgroundColor(KLEUR_ACHTERGROND_DETAIL);
        detail.setPadding(dp(ctx, 16), dp(ctx, 12), dp(ctx, 16), dp(ctx, 16));

        ImageView detailFoto = new ImageView(ctx);
        detailFoto.setScaleType(ImageView.ScaleType.FIT_CENTER);
        GradientDrawable detailFotoBg = new GradientDrawable();
        detailFotoBg.setColor(0xFFE8F5EE);
        detailFotoBg.setCornerRadius(dp(ctx, 8));
        detailFoto.setBackground(detailFotoBg);
        detailFoto.setPadding(dp(ctx, 8), dp(ctx, 8), dp(ctx, 8), dp(ctx, 8));
        Glide.with(ctx)
                .load(fotoBron)
                .apply(new RequestOptions()
                        .transform(new RoundedCorners(dp(ctx, 8)))
                        .placeholder(detailFotoBg)
                        .error(detailFotoBg))
                .into(detailFoto);
        LinearLayout.LayoutParams detailFotoLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(ctx, 220));
        detailFotoLp.setMargins(0, 0, 0, dp(ctx, 10));
        detail.addView(detailFoto, detailFotoLp);

        detail.addView(infRegel(ctx, "📍 Standplaats",  vis.standplaats));
        detail.addView(infRegel(ctx, "🪱 Aas",          vis.aas));
        detail.addView(infRegel(ctx, "🎣 Techniek",     vis.techniek));
        detail.addView(infRegel(ctx, "💡 Tip",          vis.tip));

        kaart.addView(detail);

        // Toggle
        banner.setOnClickListener(v -> {
            boolean open = detail.getVisibility() == View.VISIBLE;
            detail.setVisibility(open ? View.GONE : View.VISIBLE);
            tvPijl.setText(open ? "›" : "⌄");
        });

        return kaart;
    }

    private LinearLayout infRegel(Context ctx, String label, String waarde) {
        LinearLayout rij = new LinearLayout(ctx);
        rij.setOrientation(LinearLayout.VERTICAL);
        rij.setPadding(0, dp(ctx, 6), 0, dp(ctx, 2));

        TextView tvLabel = new TextView(ctx);
        tvLabel.setText(label);
        tvLabel.setTextSize(11f);
        tvLabel.setTypeface(null, Typeface.BOLD);
        tvLabel.setTextColor(KLEUR_LABEL);
        rij.addView(tvLabel, mpwc());

        TextView tvWaarde = new TextView(ctx);
        tvWaarde.setText(waarde);
        tvWaarde.setTextSize(13f);
        tvWaarde.setTextColor(KLEUR_DONKERGROEN);
        rij.addView(tvWaarde, mpwc());

        return rij;
    }

    private View scheiding(Context ctx) {
        View v = new View(ctx);
        v.setBackgroundColor(KLEUR_SCHEIDING);
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(ctx, 1));
        p.setMargins(0, 0, 0, dp(ctx, 8));
        v.setLayoutParams(p);
        return v;
    }

    private android.graphics.drawable.Drawable selectableBackground(Context ctx) {
        int[] attrs = new int[]{android.R.attr.selectableItemBackground};
        android.content.res.TypedArray ta = ctx.obtainStyledAttributes(attrs);
        android.graphics.drawable.Drawable d = ta.getDrawable(0);
        ta.recycle();
        return d;
    }

    private LinearLayout.LayoutParams mpwc() {
        return new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT);
    }

    private LinearLayout.LayoutParams marginKaartLp(Context ctx) {
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT);
        p.setMargins(dp(ctx, 16), dp(ctx, 8), dp(ctx, 16), 0);
        return p;
    }

    private int dp(Context ctx, int dp) {
        return Math.round(dp * ctx.getResources().getDisplayMetrics().density);
    }
}

