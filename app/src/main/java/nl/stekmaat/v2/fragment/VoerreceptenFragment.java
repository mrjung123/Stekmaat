package nl.stekmaat.v2.fragment;

public class VoerreceptenFragment extends SimpleRecordFragment {

    @Override protected String prefsSleutel() { return "recepten"; }
    @Override protected String schermTitel() { return "Voerrecepten"; }
    @Override protected String schermIntro() { return "Feedergerichte voer- en aastactieken per situatie. Sla eigen recepten op."; }

    @Override
    protected VeldDef[] velden() {
        return new VeldDef[]{
                new VeldDef("situatie", "Situatie / water", "bijv. kanaal zomer, koud water", false, false,
                        "koud water", "vaart/kanaal", "ondiep", "methodfeeder", "brasem", "voorn", "zomer", "regen/wind"),
                new VeldDef("naam", "Naam recept", "bijv. Brasemmix basis", false, false),
                new VeldDef("samenstelling", "Samenstelling", "ingrediënten en verhoudingen", true, true,
                        "donker fijn voer", "casters", "mais", "wormdeeltjes", "pinkies"),
                new VeldDef("gebruik", "Gebruik / tip", "wanneer en hoe inzetten", true, true,
                        "bindender maken", "weinig particles", "compact voeren", "zeven",
                        "arm mengen", "vochtig maken", "losser mengen")
        };
    }
}

