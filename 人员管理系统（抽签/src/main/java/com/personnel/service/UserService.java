package com.personnel.service;

import com.personnel.entity.User;
import java.util.List;

public interface UserService {
    User getUserByUsername(String username);
    List<User> getAllUsers();
    User saveUser(User user);
    User updateUser(User user);
    void deleteUserById(Long id);
    User changeUserStatus(Long id, Boolean enabled);
}