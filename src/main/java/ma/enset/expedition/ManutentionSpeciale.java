package ma.enset.expedition;

public final class ManutentionSpeciale extends OptionTarifaire {
    public ManutentionSpeciale(PolitiqueTarifaire politique) { super(politique); }

    @Override
    protected double supplement() { return 7; }
}
