package my.com.heitech.health_app_raj;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class HealthAppRajApplication {

	public static void main(String[] args) {
		SpringApplication.run(HealthAppRajApplication.class, args);

		Grades grades = new Grades();		
		Student student = new Student(grades);
		student.retrieveGrades();
	}

}
