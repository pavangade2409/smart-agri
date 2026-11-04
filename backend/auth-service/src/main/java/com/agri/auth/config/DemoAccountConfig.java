package com.agri.auth.config;

import com.agri.auth.entity.User;
import com.agri.auth.enums.Role;
import com.agri.auth.repository.UserRepository;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
@ConditionalOnProperty(name = "demo-account.enabled", havingValue = "true")
public class DemoAccountConfig implements ApplicationRunner {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final String email;
    private final String password;
    private final String phone;

    public DemoAccountConfig(
            UserRepository userRepository,
            PasswordEncoder passwordEncoder,
            @Value("${demo-account.email}") String email,
            @Value("${demo-account.password}") String password,
            @Value("${demo-account.phone:+10000000000}") String phone) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.email = email.trim().toLowerCase();
        this.password = password;
        this.phone = phone;
    }

    @Override
    public void run(ApplicationArguments args) {
        if (userRepository.existsByEmail(email)) {
            return;
        }

        User user = new User();
        user.setEmail(email);
        user.setPassword(passwordEncoder.encode(password));
        user.setFirstName("Demo");
        user.setLastName("Farmer");
        user.setPhone(phone);
        user.setRole(Role.FARMER);
        user.setEnabled(true);
        user.setAccountLocked(false);
        userRepository.save(user);
    }
}
