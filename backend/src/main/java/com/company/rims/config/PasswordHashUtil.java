package com.company.rims.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

public class PasswordHashUtil {

    private static final Logger log =
            LoggerFactory.getLogger(PasswordHashUtil.class);

    public static void main(String[] args) {
        log.info(
                "BCrypt hash = {}",
                new BCryptPasswordEncoder().encode("ChangeMe123!")
        );
    }
}
