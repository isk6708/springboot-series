package my.com.heitech.health_app_raj;

import java.util.List;
import org.springframework.stereotype.Component;

@Component
public class Grades {
    
    private List<String> grades;

    public List<String> getGrades() {
        System.out.println("Senarai Grades: " + grades);
        return this.grades;
    }
}
