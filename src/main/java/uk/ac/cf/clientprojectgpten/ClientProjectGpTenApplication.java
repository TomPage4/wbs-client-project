package uk.ac.cf.clientprojectgpten;

import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.security.crypto.password.PasswordEncoder;
import uk.ac.cf.clientprojectgpten.user.model.UserAccount;
import uk.ac.cf.clientprojectgpten.user.model.UserRole;
import uk.ac.cf.clientprojectgpten.user.repository.UserAccountRepository;

import java.time.LocalDateTime;

@SpringBootApplication
public class ClientProjectGpTenApplication {

    public static void main(String[] args) {
        SpringApplication.run(ClientProjectGpTenApplication.class, args);
    }

//    @Bean
//    CommandLineRunner createInitialUser(UserAccountRepository userAccountRepository,
//                                        PasswordEncoder passwordEncoder) {
//        return args -> {
//
//            if (userAccountRepository.count() == 0) {
//
//                UserAccount userAccount = new UserAccount();
//                userAccount.setFirstName("WBS");
//                userAccount.setLastName("WBS-Admin");
//                userAccount.setEmail("wbs@test.com");
//                userAccount.setPassword(passwordEncoder.encode("password"));
//                userAccount.setUserRole(UserRole.WBS_ADMIN);
//                userAccount.setCreatedAt(LocalDateTime.now());
//                userAccount.setUpdatedAt(LocalDateTime.now());
//
//                userAccountRepository.save(userAccount);
//
//                System.out.println("✅ Initial admin user created");
//
//                UserAccount userAccount2 = new UserAccount();
//                userAccount2.setFirstName("Admin");
//                userAccount2.setLastName("Hospital-Admin");
//                userAccount2.setEmail("admin@test.com");
//                userAccount2.setPassword(passwordEncoder.encode("password"));
//                userAccount2.setUserRole(UserRole.HOSPITAL_ADMIN);
//                userAccount2.setCreatedAt(LocalDateTime.now());
//                userAccount2.setUpdatedAt(LocalDateTime.now());
//
//                userAccountRepository.save(userAccount2);
//
//                System.out.println("✅ Initial hospital admins user created");
//
//                UserAccount userAccount3 = new UserAccount();
//                userAccount3.setFirstName("User");
//                userAccount3.setLastName("Hospital-User");
//                userAccount3.setEmail("user@test.com");
//                userAccount3.setPassword(passwordEncoder.encode("password"));
//                userAccount3.setUserRole(UserRole.HOSPITAL_USER);
//                userAccount3.setCreatedAt(LocalDateTime.now());
//                userAccount3.setUpdatedAt(LocalDateTime.now());
//
//                userAccountRepository.save(userAccount3);
//
//                System.out.println("✅ Initial hospital user user created");
//            }
//        };
//    }
}
