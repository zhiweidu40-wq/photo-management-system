package com.dzw.ai.photo.service.impl;

import com.dzw.ai.photo.mapper.photoMapper;
import com.dzw.ai.photo.pojo.photo;
import com.dzw.ai.photo.service.photoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class photoServiceImpl implements photoService {
    @Autowired
    private photoMapper photoMapper;

    @Override
    public List<photo> selectAllPhotosByUserId(Integer userId) {
        return photoMapper.selectAllPhotosByUserId(userId);
    }

    @Override
    public List<photo> selectPendingPhotos() {
        return photoMapper.selectPendingPhotos();
    }

    @Override
    public photo selectPhotoById(Integer id) {
        return photoMapper.selectPhotoById(id);
    }

    @Override
    public Boolean insertPhoto(photo photo) {
        return photoMapper.insertPhoto(photo);
    }

    @Override
    public Boolean approvePhoto(Integer id, Integer adminId) {
        return photoMapper.approvePhoto(id, adminId);
    }

    @Override
    public Boolean rejectPhoto(Integer id, Integer adminId, String rejectReason) {
        return photoMapper.rejectPhoto(id, adminId, rejectReason);
    }

    @Override
    public Boolean deletePhoto(Integer id) {
        return photoMapper.deletePhoto(id);
    }
}
