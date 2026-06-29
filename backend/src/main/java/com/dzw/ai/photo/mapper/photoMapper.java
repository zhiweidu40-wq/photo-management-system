package com.dzw.ai.photo.mapper;

import com.dzw.ai.photo.pojo.photo;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface photoMapper {
    List<photo> selectAllPhotosByUserId(Integer userId);

    List<photo> selectPendingPhotos();

    photo selectPhotoById(Integer id);

    Boolean insertPhoto(photo photo);

    Boolean approvePhoto(@Param("id") Integer id, @Param("adminId") Integer adminId);

    Boolean rejectPhoto(
            @Param("id") Integer id,
            @Param("adminId") Integer adminId,
            @Param("rejectReason") String rejectReason
    );

    Boolean deletePhoto(Integer id);
}
