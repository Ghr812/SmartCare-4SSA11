package com.awd.user.Config;

import com.awd.user.Entities.Role;
import com.awd.user.Repositories.RoleRepository;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

@Component
public class RoleDataInitializer implements ApplicationRunner {

    private final RoleRepository roleRepository;

    public RoleDataInitializer(RoleRepository roleRepository) {
        this.roleRepository = roleRepository;
    }

    @Override
    public void run(ApplicationArguments args) {
        if (!roleRepository.existsByNameIgnoreCase("USER")) {
            roleRepository.save(new Role("USER"));
        }
        if (!roleRepository.existsByNameIgnoreCase("ADMIN")) {
            roleRepository.save(new Role("ADMIN"));
        }
    }
}
