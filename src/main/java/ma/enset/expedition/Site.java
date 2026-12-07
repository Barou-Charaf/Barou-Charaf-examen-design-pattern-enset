package ma.enset.expedition;

import java.util.Objects;

public record Site(String code, String nom, TypeSite type) {
    public Site {
        if (code == null || code.isBlank() || nom == null || nom.isBlank()) {
            throw new IllegalArgumentException("Le code et le nom du site sont obligatoires");
        }
        Objects.requireNonNull(type, "Le type du site est obligatoire");
    }
}
