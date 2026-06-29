package com.dzw.ai.photo.controller;

import com.dzw.ai.photo.pojo.photo;
import com.dzw.ai.photo.service.MinioStorageService;
import com.dzw.ai.photo.service.photoService;
import jakarta.servlet.http.HttpSession;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/photo")
public class photoController {
    private final photoService photoService;
    private final MinioStorageService minioStorageService;

    public photoController(photoService photoService, MinioStorageService minioStorageService) {
        this.photoService = photoService;
        this.minioStorageService = minioStorageService;
    }

    @GetMapping("/my")
    public ResponseEntity<Map<String, Object>> myPhoto(HttpSession session) {
        if (session.getAttribute("user") == null) {
            return ResponseEntity.status(401).body(Map.of("success", false, "message", "请先登录用户账号"));
        }

        Integer userId = (Integer) session.getAttribute("userId");
        List<photo> photos = photoService.selectAllPhotosByUserId(userId);
        return ResponseEntity.ok(Map.of("success", true, "message", "查询成功", "photos", photos));
    }

    @PostMapping("/upload")
    public ResponseEntity<Map<String, Object>> uploadPhoto(@RequestParam("file") MultipartFile file,
                                                           HttpSession session) {
        try {
            if (session.getAttribute("user") == null) {
                return ResponseEntity.status(401).body(Map.of("success", false, "message", "请先登录用户账号"));
            }

            if (file.isEmpty()) {
                return ResponseEntity.badRequest().body(Map.of("success", false, "message", "请选择图片"));
            }

            String contentType = file.getContentType();
            if (contentType == null || !contentType.startsWith("image/")) {
                return ResponseEntity.badRequest().body(Map.of("success", false, "message", "只能上传图片文件"));
            }

            Integer userId = (Integer) session.getAttribute("userId");
            String originalName = file.getOriginalFilename();
            String suffix = getFileSuffix(originalName);
            String objectName = "photos/user-" + userId + "/" + UUID.randomUUID() + suffix;
            String photoUrl = minioStorageService.upload(file, objectName);

            photo photo = new photo();
            photo.setUserId(userId);
            photo.setPhotoName(originalName);
            photo.setPhotoUrl(photoUrl);
            photo.setPhotoType(contentType);
            photo.setPhotoSize(file.getSize());
            photo.setStatus(0);

            photoService.insertPhoto(photo);

            return ResponseEntity.ok(Map.of("success", true, "message", "上传成功，等待管理员审核"));
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body(Map.of("success", false, "message", e.getMessage()));
        }
    }

    @GetMapping("/admin/pending")
    public ResponseEntity<Map<String, Object>> pendingPhoto(HttpSession session) {
        if (session.getAttribute("admin") == null) {
            return ResponseEntity.status(401).body(Map.of("success", false, "message", "请先登录管理员账号"));
        }

        List<photo> photos = photoService.selectPendingPhotos();
        return ResponseEntity.ok(Map.of("success", true, "message", "查询成功", "photos", photos));
    }

    @PutMapping("/admin/approve")
    public ResponseEntity<Map<String, Object>> approvePhoto(@RequestParam Integer id, HttpSession session) {
        if (session.getAttribute("admin") == null) {
            return ResponseEntity.status(401).body(Map.of("success", false, "message", "请先登录管理员账号"));
        }

        Integer adminId = (Integer) session.getAttribute("adminId");
        if (photoService.approvePhoto(id, adminId)) {
            return ResponseEntity.ok(Map.of("success", true, "message", "审核通过"));
        }

        return ResponseEntity.badRequest().body(Map.of("success", false, "message", "审核失败"));
    }

    @PutMapping("/admin/reject")
    public ResponseEntity<Map<String, Object>> rejectPhoto(@RequestParam Integer id,
                                                           @RequestParam(required = false, defaultValue = "") String rejectReason,
                                                           HttpSession session) {
        if (session.getAttribute("admin") == null) {
            return ResponseEntity.status(401).body(Map.of("success", false, "message", "请先登录管理员账号"));
        }

        Integer adminId = (Integer) session.getAttribute("adminId");
        if (photoService.rejectPhoto(id, adminId, rejectReason)) {
            return ResponseEntity.ok(Map.of("success", true, "message", "已拒绝"));
        }

        return ResponseEntity.badRequest().body(Map.of("success", false, "message", "审核失败"));
    }

    @DeleteMapping("/admin/delete")
    public ResponseEntity<Map<String, Object>> deletePhoto(@RequestParam Integer id, HttpSession session) {
        if (session.getAttribute("admin") == null) {
            return ResponseEntity.status(401).body(Map.of("success", false, "message", "请先登录管理员账号"));
        }

        return deletePhotoById(id, null);
    }

    @DeleteMapping("/user/delete")
    public ResponseEntity<Map<String, Object>> userDeletePhoto(@RequestParam Integer id, HttpSession session) {
        if (session.getAttribute("userId") == null) {
            return ResponseEntity.status(401).body(Map.of("success", false, "message", "请先登录用户账号"));
        }

        Integer userId = (Integer) session.getAttribute("userId");
        return deletePhotoById(id, userId);
    }

    private ResponseEntity<Map<String, Object>> deletePhotoById(Integer id, Integer ownerUserId) {
        photo targetPhoto = photoService.selectPhotoById(id);
        if (targetPhoto == null) {
            return ResponseEntity.badRequest().body(Map.of("success", false, "message", "照片不存在"));
        }

        if (ownerUserId != null && !ownerUserId.equals(targetPhoto.getUserId())) {
            return ResponseEntity.status(403).body(Map.of("success", false, "message", "不能删除其他用户的照片"));
        }

        if (photoService.deletePhoto(id)) {
            try {
                minioStorageService.deleteByUrl(targetPhoto.getPhotoUrl());
            } catch (RuntimeException ignored) {
            }
            return ResponseEntity.ok(Map.of("success", true, "message", "照片删除成功"));
        }

        return ResponseEntity.badRequest().body(Map.of("success", false, "message", "照片删除失败"));
    }

    private String getFileSuffix(String originalName) {
        if (originalName != null && originalName.contains(".")) {
            return originalName.substring(originalName.lastIndexOf("."));
        }
        return "";
    }
}
