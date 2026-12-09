package my.com.heitech.health_app_raj.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "patients")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Patient {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 150)
    private String fullname;

    @Column(name = "id_no", nullable = false, unique = true, length = 20)
    private String idno;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "gender_code", referencedColumnName = "code", nullable = true)
    private Gender gender;

    @Column(columnDefinition = "TEXT")
    private String details;
}
