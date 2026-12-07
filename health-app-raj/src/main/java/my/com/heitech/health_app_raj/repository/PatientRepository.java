package my.com.heitech.health_app_raj.repository;

import my.com.heitech.health_app_raj.entity.Patient;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface PatientRepository extends JpaRepository<Patient, Long> {

    // Find a patient by exact IC / ID number
    Optional<Patient> findByIdno(String idno);

    // Search patients by name (case-insensitive partial match)
    List<Patient> findByFullnameContainingIgnoreCase(String fullname);

    // Check if an ID number already exists before saving
    boolean existsByIdno(String idno);
}
