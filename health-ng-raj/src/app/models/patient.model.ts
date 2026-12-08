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

export interface GeneralPatient {
  fullname: string;
  idno: string;
  details?: string;
  
}

export interface PatientSearch extends GeneralPatient {
  age?: number;
}

export interface PatientSearchEncounter extends GeneralPatient {
  dependant?: string;
}