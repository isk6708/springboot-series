package my.com.heitech.health_app_raj.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "genders")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Gender {

    @Id
    @Column(name = "code", nullable = false, length = 10)
    private String code;

    @Column(name = "descr", nullable = false, length = 50)
    private String descr;

    @Column(name = "sort", nullable = false)
    private Integer sort;
}