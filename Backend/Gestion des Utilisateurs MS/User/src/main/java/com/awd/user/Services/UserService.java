package com.awd.user.Services;

import com.awd.user.DTOS.CreateUserRequest;
import com.awd.user.DTOS.UpdateUserRequest;
import com.awd.user.DTOS.UserResponse;

import java.util.List;

public interface UserService {
    List<UserResponse> findAll();
    UserResponse findById(Long id);
    UserResponse create(CreateUserRequest request);
    UserResponse update(Long id, UpdateUserRequest request);
    void delete(Long id);
}
