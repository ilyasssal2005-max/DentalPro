package ma.dentalPro.domain;

import java.time.LocalDate;
import java.util.Objects;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

// Java Bean
@Data @AllArgsConstructor
@NoArgsConstructor @Builder
public class Patient implements Comparable<Patient> {

    private Long idPatient;
    private String nom;
    private String prenom;
    private String telephone;
    private String email;
    private String adresse;
    private LocalDate dateNaissance;

    @Override
    public boolean equals(Object o) {
        if (!(o instanceof Patient patient)) return false;
        return Objects.equals(idPatient, patient.idPatient);
    }

    @Override
    public int hashCode() {
        return Objects.hash(idPatient, nom, prenom);
    }

    @Override
    public int compareTo(Patient autre) {
        int parNom = nom.compareToIgnoreCase(autre.nom);
        return parNom != 0 ? parNom : prenom.compareToIgnoreCase(autre.prenom);
    }
}