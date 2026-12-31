package org.stw.services.user;

import org.stw.infra.caching.DynamoDbCache;
import org.stw.interfaces.caching.DbCache;
import org.stw.interfaces.user.UserService;
import org.stw.models.Constants;
import org.stw.models.User;

import java.util.List;

public class UserServiceImpl implements UserService {
    private DbCache dto;
    private String userT;

    public UserServiceImpl(){
        dto = new DynamoDbCache();
        userT = Constants.DynamoTables.Users;
    }

    @Override
    public User addNewUser(User user) {
        dto.storeObjectWithUniquePk(User.class, userT, user, user.getRegistrationNumber());
        return user;
    }

    @Override
    public User getUser(String registrationNumber) {
        return dto.getObject(registrationNumber, userT, User.class);
    }

    @Override
    public List<User> getAllUsers() {
        return dto.getAllObjects(userT, User.class);
    }

    @Override
    public User updateUser(User user) {
        dto.updateObject(User.class, userT, user);
        return user;
    }
}
