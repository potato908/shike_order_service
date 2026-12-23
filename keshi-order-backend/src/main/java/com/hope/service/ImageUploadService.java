package com.hope.service;

import org.springframework.web.multipart.MultipartFile;

/**
 * 商家端图片上传服务（店铺头像、菜品图片共用）
 */
public interface ImageUploadService {

    /**
     * 保存上传的图片文件，返回可直接访问的相对 URL
     *
     * @param file 上传的图片文件（JPG / PNG / GIF / WEBP，最大 5MB）
     * @return 图片访问地址，形如 /api/files/image/xxx.png
     */
    String uploadImage(MultipartFile file);
}
