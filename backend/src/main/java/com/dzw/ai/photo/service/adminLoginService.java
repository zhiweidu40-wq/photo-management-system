package com.dzw.ai.photo.service;

import com.dzw.ai.photo.pojo.admin;

import java.util.List;

public interface adminLoginService {
    admin Loginadmin(admin admin);

    Boolean insertAdmin(admin admin);

    Boolean deleteAdmin(Integer id);

    Boolean updateById(admin admin);
}
