package com.dzw.ai.photo.service;

import com.dzw.ai.photo.pojo.photo;

import java.util.List;

public interface photoService {
    List<photo> selectAllPhotosByUserId(Integer userId);

    List<photo> selectPendingPhotos();

    photo selectPhotoById(Integer id);

    Boolean insertPhoto(photo photo);

    Boolean approvePhoto(Integer id,Integer adminId);

    Boolean rejectPhoto(Integer id,Integer adminId,String rejectReason);

    Boolean deletePhoto(Integer id);
}
