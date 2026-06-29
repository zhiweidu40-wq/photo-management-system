package com.dzw.ai.photo.mapper;

import com.dzw.ai.photo.pojo.User;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Update;

import java.util.List;

@Mapper
public interface UserMapper {
    User selectByIdAndPassword(User user);
    List<User> selectAllUsers();

    Boolean insertUser(User user);

    Boolean deleteUser(Integer id);

    Boolean updateById(User user);
}
