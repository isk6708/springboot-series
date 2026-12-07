package my.com.heitech.health_app_raj.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Data;

@Entity
@Table(name = "patients")
@Data
public class Pesakit {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 150)
    private String fullname;

    @Column(name = "id_no", nullable = false, unique = true, length = 20)
    private String idno;

    @Column(columnDefinition = "TEXT")
    private String details;

    // 1. Replaces @NoArgsConstructor (Required by JPA/Hibernate)
    public Pesakit() {
    }

    // 2. Replaces @AllArgsConstructor
    public Pesakit(Long id, String fullname, String idno, String details) {
        this.id = id;
        this.fullname = fullname;
        this.idno = idno;
        this.details = details;
    }

    // 3. Optional convenience constructor without 'id' for creating new records
    public Pesakit(String fullname, String idno, String details) {
        this.fullname = fullname;
        this.idno = idno;
        this.details = details;
    }
}
