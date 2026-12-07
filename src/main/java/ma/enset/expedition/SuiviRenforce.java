package ma.enset.expedition;

public final class SuiviRenforce extends OptionTarifaire {
    public SuiviRenforce(PolitiqueTarifaire politique) { super(politique); }

    @Override
    protected double supplement() { return 3; }
}
