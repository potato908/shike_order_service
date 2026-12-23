package com.hope.controller;

import com.hope.common.result.Result;
import com.hope.service.ImageUploadService;
import com.hope.vo.ImageUploadVO;
import jakarta.annotation.Resource;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

/**
 * 商家端 - 图片上传（店铺头像、菜品图片共用）
 */
@RestController
@RequestMapping("/api/merchant/files")
public class MerchantFileController {

    @Resource
    private ImageUploadService imageUploadService;

    /**
     * 上传图片（multipart/form-data，表单字段名 file），返回图片 URL
     */
    @PostMapping(value = "/upload", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public Result<ImageUploadVO> upload(@RequestParam("file") MultipartFile file) {
        return Result.success(new ImageUploadVO(imageUploadService.uploadImage(file)));
    }
}
