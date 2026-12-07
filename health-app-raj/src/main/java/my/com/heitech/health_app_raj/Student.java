package my.com.heitech.health_app_raj;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
@Component
public class Student {
    @Autowired
    private Grades grades;

    // public Student(Grades grades) {
    //     this.grades = grades;
    // }
    
    // public void setGrades(Grades grades) {
    //     this.grades = grades;
    // }
    // public Grades getGrades() {
    //     return grades;
    // }

    public void retrieveGrades() {
        grades.getGrades();
    }
}
