package com.hotel.hotelbooking;

import java.time.LocalDateTime;

import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.ApplicationContext;
import org.springframework.context.annotation.Bean;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.transaction.annotation.EnableTransactionManagement;

import com.hotel.hotelbooking.model.Role;
import com.hotel.hotelbooking.model.User;
import com.hotel.hotelbooking.repository.UserRepo;

@SpringBootApplication
@EnableTransactionManagement 
@EnableScheduling 
public class HotelbookingApplication {

	public static void main(String[] args) {
		SpringApplication.run(HotelbookingApplication.class, args);
	}

	@Bean
    public CommandLineRunner initAdmin(UserRepo userRepo, PasswordEncoder passwordEncoder) {
        return args -> {
            String defaultAdminEmail = "admin@gmail.com";
            String defaultAdminPassword = "admin123_"; 
    
            userRepo.findByEmail(defaultAdminEmail).ifPresentOrElse(
                u -> System.out.println("ℹ️ Default admin already exists."),
                () -> {
                    User adminUser = new User();
                    adminUser.setName("Admin");
                    adminUser.setEmail(defaultAdminEmail);
                    adminUser.setPassword(passwordEncoder.encode(defaultAdminPassword)); 
                    adminUser.setRole(Role.ADMIN);
                    adminUser.setVerified(true);
                    adminUser.setCreatedAt(LocalDateTime.now());
    
                    userRepo.save(adminUser);
                }
            );
        };
    }
    @Bean
    public CommandLineRunner checkBeans(ApplicationContext ctx) {
        return args -> {
            System.out.println("====== LIST BEANS ======");
            String[] beans = ctx.getBeanDefinitionNames();
            for (String bean : beans) {
                if (bean.toLowerCase().contains("auth") || bean.toLowerCase().contains("email")) {
                    System.out.println(bean);
                }
            }
        };
    }

}
