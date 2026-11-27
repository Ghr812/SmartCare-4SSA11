package com.awd.user.Services;

import com.awd.user.DTOS.RoleRequest;
import com.awd.user.DTOS.RoleResponse;
import com.awd.user.Entities.Role;
import com.awd.user.Repositories.RoleRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class RoleServiceImpl implements RoleService {

    private final RoleRepository roleRepository;

    public RoleServiceImpl(RoleRepository roleRepository) {
        this.roleRepository = roleRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public List<RoleResponse> findAll() {
        return roleRepository.findAll().stream()
                .map(RoleResponse::from)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public RoleResponse findById(Long id) {
        return RoleResponse.from(findEntityById(id));
    }

    @Override
    @Transactional
    public RoleResponse create(RoleRequest request) {
        String name = normalizeName(request.name());
        if (roleRepository.existsByNameIgnoreCase(name)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "A role with this name already exists");
        }
        return RoleResponse.from(roleRepository.save(new Role(name)));
    }

    @Override
    @Transactional
    public RoleResponse update(Long id, RoleRequest request) {
        Role role = findEntityById(id);
        String name = normalizeName(request.name());
        if (!name.equalsIgnoreCase(role.getName()) && roleRepository.existsByNameIgnoreCase(name)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "A role with this name already exists");
        }
        role.setName(name);
        return RoleResponse.from(roleRepository.save(role));
    }

    @Override
    @Transactional
    public void delete(Long id) {
        Role role = findEntityById(id);
        if (!role.getUsers().isEmpty()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Cannot delete a role assigned to users");
        }
        roleRepository.delete(role);
    }

    private Role findEntityById(Long id) {
        return roleRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Role not found"));
    }

    private String normalizeName(String name) {
        return name.trim().toUpperCase();
    }
}
