package ma.dentalPro.repository.memoryDataBase;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import ma.dentalPro.domain.Patient;

public class VirtualDataBase {

    public static List<Patient> patients() {
        return new ArrayList<>(
                Arrays.asList(
                        Patient.builder().idPatient(1L).nom("Benali").prenom("Fadoua").build(),
                        Patient.builder().idPatient(2L).nom("Alaoui").prenom("Omar").build(),
                        Patient.builder().idPatient(4L).nom("Tazi").prenom("Souhail").build()
                )
        );
    }
}
