package nl.stekmaat.v2.fragment;

public class StekkenFragment extends SimpleRecordFragment {

    @Override protected String prefsSleutel() { return "stekken"; }
    @Override protected String schermTitel() { return "Stekken"; }
    @Override protected String schermIntro() { return "Leg per water vaste feederstekken vast: bodem, afstand, wind, bereikbaarheid en aanpak."; }

    @Override
    protected VeldDef[] velden() {
        return new VeldDef[]{
                new VeldDef("water", "Water", "bijv. Leidsevaart", false, false,
                        "Leidsevaart", "Oude Rijn", "Amstel-Drechtkanaal"),
                new VeldDef("naam", "Steknaam", "bijv. brug, bocht, overzijde", false, false,
                        "brug", "bocht", "overzijde", "luwte", "talud"),
                new VeldDef("afstand", "Afstand / clip", "bijv. 28m, clip 3 wraps", false, false,
                        "12 m", "20 m", "28 m", "35 m", "overzijde"),
                new VeldDef("bodem", "Bodem", "bijv. harde klei, modder", false, false,
                        "harde bodem", "modder", "talud", "mosselbank", "wier", "kleefbodem"),
                new VeldDef("wind", "Wind op stek", "bijv. zijwind links, beschut", false, false,
                        "wind in de rug", "wind op kop", "zijwind links", "zijwind rechts", "beschut"),
                new VeldDef("notitie", "Notitie", "parkeerplek, bereikbaarheid, aanpak...", true, true,
                        "parkeerplek dichtbij", "moeilijk bereikbaar", "nat gras", "overkant boot")
        };
    }
}

