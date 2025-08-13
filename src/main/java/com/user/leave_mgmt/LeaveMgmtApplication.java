package com.user.leave_mgmt;

import com.user.leave_mgmt.entity.Employee;
import com.user.leave_mgmt.enums.Role;
import com.user.leave_mgmt.repository.EmployeeRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.LocalDate;

@SpringBootApplication
public class LeaveMgmtApplication {

	public static void main(String[] args) {
		SpringApplication.run(LeaveMgmtApplication.class, args);

	}

		@Bean
		CommandLineRunner seedAdmin(EmployeeRepository repo, PasswordEncoder encoder) {
			return args -> {
				if (repo.findByEmail("admin@local").isEmpty()) {
					Employee e = new Employee();
					e.setName("Admin");
					e.setEmail("admin@local");
					e.setJoiningDate(LocalDate.now());
					e.setPassword(encoder.encode("admin123")); // store encrypted
					e.setRole(Role.MANAGER); // HR role so they can create employees
					repo.save(e);
					System.out.println("✅ Admin user created: admin@local / admin123");
				}
			};
		}

	}


