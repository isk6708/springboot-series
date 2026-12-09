package my.com.heitech.health_app_raj.mcp;

import lombok.RequiredArgsConstructor;
import my.com.heitech.health_app_raj.entity.Patient;
import my.com.heitech.health_app_raj.service.PatientService;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class PatientMcpTools {

    private final PatientService patientService;

    @Tool(description = "Get a list of all registered patients in the health system")
    public List<Patient> getAllPatients() {
        return patientService.getAllPatients();
    }

    @Tool(description = "Find a specific patient by their database ID")
    public Patient getPatientById(
            @ToolParam(description = "The numeric database ID of the patient") Long id) {
        return patientService.getPatientById(id);
    }

    @Tool(description = "Find a specific patient by their IC or ID number (idno)")
    public Patient getPatientByIdno(
            @ToolParam(description = "The patient's unique IC or ID number, e.g., 900101-14-1234") String idno) {
        return patientService.getPatientByIdno(idno);
    }

    @Tool(description = "Search patients by full or partial name")
    public List<Patient> searchPatientsByName(
            @ToolParam(description = "Full or partial name of the patient to search for") String fullname) {
        return patientService.searchPatientsByName(fullname);
    }

    @Tool(description = "Register a new patient with fullname, unique idno, and optional JSON details")
    public Patient registerPatient(
            @ToolParam(description = "Full name of the patient") String fullname,
            @ToolParam(description = "Unique IC or ID number") String idno,
            @ToolParam(description = "Additional medical details as a JSON string, or null if none") String details) {
        Patient patient = new Patient(null, fullname, idno, null, details);
        return patientService.createPatient(patient);
    }

    @Tool(description = "Update an existing patient's fullname, idno, or medical details by ID")
    public Patient updatePatient(
            @ToolParam(description = "The numeric database ID of the patient to update") Long id,
            @ToolParam(description = "Updated full name") String fullname,
            @ToolParam(description = "Updated IC or ID number") String idno,
            @ToolParam(description = "Updated medical details as a JSON string") String details) {
        Patient updated = new Patient(id, fullname, idno,null, details);
        return patientService.updatePatient(id, updated);
    }

    @Tool(description = "Delete a patient record by their database ID")
    public String deletePatient(
            @ToolParam(description = "The numeric database ID of the patient to delete") Long id) {
        patientService.deletePatient(id);
        return "Patient with ID " + id + " has been deleted.";
    }
}
