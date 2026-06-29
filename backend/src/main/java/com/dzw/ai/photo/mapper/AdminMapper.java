package com.dzw.ai.photo.mapper;

import com.dzw.ai.photo.pojo.admin;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

@Mapper
public interface AdminMapper {
    admin selectByIdAndPassword(admin admin);


    Boolean insertAdmin(admin admin);

    Boolean deleteAdmin(Integer id);

    Boolean updateById(admin admin);
}
