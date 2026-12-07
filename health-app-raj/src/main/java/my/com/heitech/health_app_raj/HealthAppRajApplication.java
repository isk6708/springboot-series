package my.com.heitech.health_app_raj;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.ApplicationContext;

@SpringBootApplication
public class HealthAppRajApplication {

	public static void main(String[] args) {
		SpringApplication.run(HealthAppRajApplication.class, args);
		// ApplicationContext context = SpringApplication.run(HealthAppRajApplication.class, args);

		// Student student = context.getBean(Student.class);
		// student.retrieveGrades();

		// Grades grades = new Grades();		
		// Student student = new Student(grades);
		// student.retrieveGrades();
	}

}
