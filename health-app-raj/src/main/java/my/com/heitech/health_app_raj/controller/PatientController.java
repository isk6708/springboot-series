package my.com.heitech.health_app_raj.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import my.com.heitech.health_app_raj.dto.PatientDTO;
import my.com.heitech.health_app_raj.dto.PatientAdminDTO;
import my.com.heitech.health_app_raj.entity.Patient;
import my.com.heitech.health_app_raj.service.PatientService;
import org.modelmapper.ModelMapper;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
// @RequestMapping("/api/patients")
// @CrossOrigin(origins = "*")
@RequiredArgsConstructor
public class PatientController {

    private final PatientService patientService;
    private final ModelMapper modelMapper;

    // 1. Create a new patient (DTO -> Entity -> DTO)
    @PostMapping("/api/patients")
    public ResponseEntity<PatientDTO> createPatient(@Valid @RequestBody PatientDTO patientDTO) {
        Patient patientRequest = modelMapper.map(patientDTO, Patient.class);
        Patient savedPatient = patientService.createPatient(patientRequest);
        PatientDTO responseDTO = modelMapper.map(savedPatient, PatientDTO.class);
        return new ResponseEntity<>(responseDTO, HttpStatus.CREATED);
    }

    
    // 2. Get all patients (List<Entity> -> List<DTO>)
    @GetMapping("/api/patients")
    public ResponseEntity<List<PatientDTO>> getAllPatients() {
        List<PatientDTO> patients = patientService.getAllPatients()
                .stream()
                .map(patient -> modelMapper.map(patient, PatientDTO.class))
                .collect(Collectors.toList());
        return ResponseEntity.ok(patients);
    }

    @GetMapping("/api/admin/patients")
    public ResponseEntity<List<PatientAdminDTO>> getAllPatientsForAdmin() {
        List<PatientAdminDTO> patients = patientService.getAllPatients()
                .stream()
                .map(patient -> modelMapper.map(patient, PatientAdminDTO.class))
                .collect(Collectors.toList());
        return ResponseEntity.ok(patients);
    }

    // 3. Get patient by ID
    @GetMapping("/api/patients/{id}")
    public ResponseEntity<PatientDTO> getPatientById(@PathVariable Long id) {
        Patient patient = patientService.getPatientById(id);
        return ResponseEntity.ok(modelMapper.map(patient, PatientDTO.class));
    }

    // 4. Get patient by IC / ID No
    @GetMapping("/api/patients/idno/{idno}")
    public ResponseEntity<PatientDTO> getPatientByIdno(@PathVariable String idno) {
        Patient patient = patientService.getPatientByIdno(idno);
        return ResponseEntity.ok(modelMapper.map(patient, PatientDTO.class));
    }

    // 5. Search patients by name
    @GetMapping("/api/patients/search")
    public ResponseEntity<List<PatientDTO>> searchPatients(@RequestParam String name) {
        List<PatientDTO> results = patientService.searchPatientsByName(name)
                .stream()
                .map(patient -> modelMapper.map(patient, PatientDTO.class))
                .collect(Collectors.toList());
        return ResponseEntity.ok(results);
    }

    // 6. Update patient
    @PutMapping("/api/patients/{id}")
    public ResponseEntity<PatientDTO> updatePatient(@PathVariable Long id,
                                                    @Valid @RequestBody PatientDTO patientDTO) {
        Patient patientRequest = modelMapper.map(patientDTO, Patient.class);
        Patient updatedPatient = patientService.updatePatient(id, patientRequest);
        return ResponseEntity.ok(modelMapper.map(updatedPatient, PatientDTO.class));
    }

    // 7. Delete patient
    @DeleteMapping("/api/patients/{id}")
    public ResponseEntity<Void> deletePatient(@PathVariable Long id) {
        patientService.deletePatient(id);
        return ResponseEntity.noContent().build();
    }
}
