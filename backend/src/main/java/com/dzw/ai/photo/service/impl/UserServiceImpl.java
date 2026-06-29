package com.dzw.ai.photo.service.impl;

import com.dzw.ai.photo.mapper.UserMapper;
import com.dzw.ai.photo.pojo.User;
import com.dzw.ai.photo.service.UserService;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class UserServiceImpl implements UserService {

    private final UserMapper userMapper;

    public UserServiceImpl(UserMapper userMapper) {
        this.userMapper = userMapper;
    }

    @Override
    public User login(User user) {
        return userMapper.selectByIdAndPassword(user);
    }

    @Override
    public java.util.List<User> selectAllUsers() {
        return userMapper.selectAllUsers();
    }

    @Override
    public Boolean insertUser(User user) {
        return userMapper.insertUser(user);
    }

    @Override
    public Boolean deleteUser(Integer id) {
        return userMapper.deleteUser(id);
    }

    @Override
    public Boolean updateById(User user) {
        return userMapper.updateById(user);
    }
}
