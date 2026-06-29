package nl.stekmaat.v2.fragment;

public class MateriaalFragment extends SimpleRecordFragment {

    @Override protected String prefsSleutel() { return "materiaal"; }
    @Override protected String schermTitel() { return "Materiaal"; }
    @Override protected String schermIntro() { return "Beheer je feederuitrusting en vaste paklijst. Basis: feeders, korven 20-60g, onderlijnen, haken 12-18, wartels."; }

    @Override
    protected VeldDef[] velden() {
        return new VeldDef[]{
                new VeldDef("categorie", "Categorie", "bijv. hengel, korf, aas, onderlijn", false, false,
                        "hengel", "korf", "onderlijn", "aas", "voer", "montage", "accessoire", "wedstrijd"),
                new VeldDef("item", "Item", "naam van het materiaal", false, false),
                new VeldDef("maat", "Maat / gewicht / merk", "bijv. 30g, haak 14, Guru", false, false),
                new VeldDef("notitie", "Notitie / status", "voorraad, wanneer gebruiken...", true, true,
                        "mee", "aanvullen", "controleren", "reserve", "kapot", "nieuw")
        };
    }
}

