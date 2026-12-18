package com.airbnbmini.config;

import com.airbnbmini.auth.User;
import com.airbnbmini.auth.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * Khi khoi dong lan dau o moi truong dev, tu dong bam BCrypt cho cac tai khoan mau
 * co password_hash = 'PENDING_BCRYPT_INIT' (tu database_init.sql).
 * Khong bao gio ghi de mat khau da bam cua tai khoan that.
 */
@Component
public class DataInitializer implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DataInitializer.class);
    private static final String PLACEHOLDER = "PENDING_BCRYPT_INIT";

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final boolean seedEnabled;
    private final String defaultPassword;

    public DataInitializer(
            UserRepository userRepository,
            PasswordEncoder passwordEncoder,
            @Value("${app.seed.enabled:false}") boolean seedEnabled,
            @Value("${app.seed.default-password:}") String defaultPassword
    ) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.seedEnabled = seedEnabled;
        this.defaultPassword = defaultPassword;
    }

    @Override
    public void run(String... args) {
        if (!seedEnabled) {
            return;
        }
        List<User> pendingUsers = userRepository.findByPasswordHash(PLACEHOLDER);
        if (pendingUsers.isEmpty()) {
            return;
        }
        if (defaultPassword == null || defaultPassword.length() < 6) {
            log.warn("Bo qua khoi tao mat khau mau vi app.seed.default-password qua ngan (< 6 ky tu).");
            return;
        }
        for (User user : pendingUsers) {
            user.setPasswordHash(passwordEncoder.encode(defaultPassword));
        }
        userRepository.saveAll(pendingUsers);
        log.info("Da bam BCrypt thanh cong cho {} tai khoan mau tu database_init.sql.", pendingUsers.size());
    }
}
