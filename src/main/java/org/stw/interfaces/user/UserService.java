package org.stw.interfaces.user;

import org.stw.models.User;

import java.util.List;

public interface UserService {
    User addNewUser(User user);
    User getUser(String registrationNumber);
    List<User> getAllUsers();
    User updateUser(User user);
}
