package com.dzw.ai.photo.service;

import com.dzw.ai.photo.pojo.User;
import org.apache.ibatis.annotations.Update;

import java.util.List;

public interface UserService {
    User login(User user);
    List<User> selectAllUsers();
    Boolean insertUser(User user);

    Boolean deleteUser(Integer id);

    Boolean updateById(User user);
}
