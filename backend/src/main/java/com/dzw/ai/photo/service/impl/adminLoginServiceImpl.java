package com.dzw.ai.photo.service.impl;

import com.dzw.ai.photo.mapper.AdminMapper;
import com.dzw.ai.photo.pojo.User;
import com.dzw.ai.photo.pojo.admin;
import com.dzw.ai.photo.service.adminLoginService;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class adminLoginServiceImpl implements adminLoginService {
    private final AdminMapper adminMapper;

    public adminLoginServiceImpl(AdminMapper adminMapper) {
        this.adminMapper = adminMapper;
    }

    @Override
    public admin Loginadmin(admin admin) {
        return adminMapper.selectByIdAndPassword(admin);
    }

    @Override
    public Boolean insertAdmin(admin admin) {
        return adminMapper.insertAdmin(admin);
    }


    @Override

    public Boolean deleteAdmin(Integer id) {
        return adminMapper.deleteAdmin(id);
    }
    @Override
    public Boolean updateById(admin admin) {
        return adminMapper.updateById(admin);
    }

}
