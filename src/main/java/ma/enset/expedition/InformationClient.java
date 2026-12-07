package ma.enset.expedition;

/** Démonstration console : aucun message externe n'est envoyé. */
public final class InformationClient implements Abonne {
    @Override public void actualiser(Expedition expedition) {
        System.out.println("[Observer - information client] " + expedition.getColis().reference()
                + " : " + expedition.getEtat());
    }
}
