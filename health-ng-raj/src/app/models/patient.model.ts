// Matches backend PatientDTO (used for POST / PUT requests and public responses)
export interface Patient {
  fullname: string;
  idno: string;
  details?: string;
}

// Matches backend PatientAdminDto (used for GET /api/admin/patients with database ID)
export interface PatientAdmin extends Patient {
  id: number;
}