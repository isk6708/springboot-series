package my.com.heitech.health_app_raj;

public class Student {

    private Grades grades;

    public Student(Grades grades) {
        this.grades = grades;
    }
    
    public void retrieveGrades() {
        grades.getGrades();
    }
}
