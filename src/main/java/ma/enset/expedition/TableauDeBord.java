package ma.enset.expedition;

public final class TableauDeBord implements Abonne {
    @Override public void actualiser(Expedition expedition) {
        System.out.println("[Observer - tableau de bord] " + expedition.getColis().reference()
                + " : " + expedition.getEtat());
    }
}
