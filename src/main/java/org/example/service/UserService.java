package org.example.service;

import org.example.model.User;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class UserService
{
    private Map<Integer, User> userDB;

    public  UserService()
    {
        userDB = new HashMap<Integer, User>();
    }

    public User createUser(User userReq)
    {
        userDB.put(userReq.getId(), userReq);
        return userReq;
    }

    public List<User> getAllUsers()
    {
        return new ArrayList<>(userDB.values());
    }

    public User findById(Integer id)
    {
       return userDB.getOrDefault(id, null);
    }

    public User updateUser(Integer id, User updatedUser)
    {
        if (!userDB.containsKey(id)) return null;

        updatedUser.setId(id);
        userDB.put(id, updatedUser);
        return updatedUser;
    }

    public User deleteUser(Integer id)
    {
        return userDB.remove(id);
    }
}