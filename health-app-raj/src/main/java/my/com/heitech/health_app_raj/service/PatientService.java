package my.com.heitech.health_app_raj.service;

import lombok.RequiredArgsConstructor;
import my.com.heitech.health_app_raj.entity.Patient;
import my.com.heitech.health_app_raj.repository.PatientRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class PatientService {

    private final PatientRepository PatientRepository;

    // Create a new patient (with duplicate ID No check)
    public Patient createPatient(Patient Patient) {
        if (PatientRepository.existsByIdno(Patient.getIdno())) {
            throw new IllegalArgumentException("Patient with ID No " + Patient.getIdno() + " already exists.");
        }
        return PatientRepository.save(Patient);
    }

    // Get all patients
    public List<Patient> getAllPatients() {
        return PatientRepository.findAll();
    }

    // Get a single patient by primary key ID
    public Patient getPatientById(Long id) {
        return PatientRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Patient not found with id: " + id));
    }

    // Get a single patient by IC / ID No
    public Patient getPatientByIdno(String idno) {
        return PatientRepository.findByIdno(idno)
                .orElseThrow(() -> new RuntimeException("Patient not found with ID No: " + idno));
    }

    // Search patients by name
    public List<Patient> searchPatientsByName(String fullname) {
        return PatientRepository.findByFullnameContainingIgnoreCase(fullname);
    }

    // Update existing patient details
    public Patient updatePatient(Long id, Patient updatedDetails) {
        Patient existing = getPatientById(id);
        existing.setFullname(updatedDetails.getFullname());
        existing.setIdno(updatedDetails.getIdno());
        existing.setDetails(updatedDetails.getDetails());
        return PatientRepository.save(existing);
    }

    // Delete a patient
    public void deletePatient(Long id) {
        Patient existing = getPatientById(id);
        PatientRepository.delete(existing);
    }
}
