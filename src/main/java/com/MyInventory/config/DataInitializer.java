package com.myinventory.config;

import com.myinventory.dto.CreateUserRequest;
import com.myinventory.model.Role;
import com.myinventory.service.UserService;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

/**
 * Crea las cuentas iniciales solo si se define su contraseña por variable
 * de entorno. No hay contraseñas escritas en el código.
 */
@Component
public class DataInitializer implements CommandLineRunner {

    private static final Logger log =
            LoggerFactory.getLogger(DataInitializer.class);

    private final UserService userService;

    private final String adminPassword;

    private final String supervisorPassword;

    private final String employeePassword;

    public DataInitializer(
            UserService userService,
            @Value("${ADMIN_PASSWORD:}") String adminPassword,
            @Value("${SUPERVISOR_PASSWORD:}") String supervisorPassword,
            @Value("${EMPLOYEE_PASSWORD:}") String employeePassword
    ) {
        this.userService = userService;
        this.adminPassword = adminPassword;
        this.supervisorPassword = supervisorPassword;
        this.employeePassword = employeePassword;
    }

    @Override
    public void run(String... args) {

        seed("Administrator", "admin@myinventory.com", adminPassword, Role.ADMIN);
        seed("Supervisor", "supervisor@myinventory.com", supervisorPassword, Role.SUPERVISOR);
        seed("Employee", "employee@myinventory.com", employeePassword, Role.EMPLOYEE);
    }

    private void seed(String name, String email, String password, Role role) {

        if (userService.findByEmail(email).isPresent()) {
            return;
        }

        if (password.length() < 8) {
            log.warn("No se creó {}: define su contraseña (mínimo 8 caracteres)", email);
            return;
        }

        userService.createUser(
                new CreateUserRequest(name, email, password, role)
        );
    }
}
