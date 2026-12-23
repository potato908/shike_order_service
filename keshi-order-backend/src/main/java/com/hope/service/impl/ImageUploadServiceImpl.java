package com.hope.service.impl;

import com.hope.common.exception.BusinessException;
import com.hope.common.result.ResultCode;
import com.hope.common.util.SnowflakeUtil;
import com.hope.config.FileUploadConfig;
import com.hope.service.ImageUploadService;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;

@Slf4j
@Service
public class ImageUploadServiceImpl implements ImageUploadService {

    /** 商家图片最大 5MB */
    private static final long MAX_IMAGE_SIZE = 5L * 1024 * 1024;

    /** 商家图片的访问前缀，与 FileUploadConfig 中的映射保持一致 */
    private static final String IMAGE_URL_PREFIX = "/api/files/image/";

    @Resource
    private SnowflakeUtil snowflakeUtil;

    @Resource
    private FileUploadConfig fileUploadConfig;

    @Override
    public String uploadImage(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new BusinessException(ResultCode.PARAM_ERROR.getCode(), "请选择要上传的图片");
        }
        if (file.getSize() > MAX_IMAGE_SIZE) {
            throw new BusinessException(ResultCode.PARAM_ERROR.getCode(), "图片不能超过 5MB");
        }

        byte[] content;
        try {
            content = file.getBytes();
        } catch (IOException e) {
            log.warn("读取上传图片失败", e);
            throw new BusinessException(ResultCode.FAIL.getCode(), "图片读取失败，请重试");
        }

        // 只信任文件头，不信任客户端传来的文件名和 Content-Type
        String extension = detectImageExtension(content);
        if (extension == null) {
            throw new BusinessException(ResultCode.PARAM_ERROR.getCode(), "仅支持 JPG / PNG / GIF / WEBP 格式的图片");
        }

        String fileName = snowflakeUtil.nextId() + "." + extension;
        Path imageDir = fileUploadConfig.getImageDir();
        Path target = imageDir.resolve(fileName).normalize();
        if (!target.startsWith(imageDir)) {
            throw new BusinessException(ResultCode.PARAM_ERROR.getCode(), "文件保存路径不合法");
        }

        try {
            Files.write(target, content, StandardOpenOption.CREATE_NEW, StandardOpenOption.WRITE);
        } catch (IOException e) {
            log.error("保存图片文件失败：{}", target, e);
            throw new BusinessException(ResultCode.FAIL.getCode(), "图片保存失败，请重试");
        }

        return IMAGE_URL_PREFIX + fileName;
    }

    /**
     * 通过文件头魔数识别图片格式，返回扩展名；不是受支持的图片返回 null
     */
    private String detectImageExtension(byte[] content) {
        if (content.length >= 3
                && (content[0] & 0xFF) == 0xFF
                && (content[1] & 0xFF) == 0xD8
                && (content[2] & 0xFF) == 0xFF) {
            return "jpg";
        }
        if (content.length >= 8
                && (content[0] & 0xFF) == 0x89
                && content[1] == 'P' && content[2] == 'N' && content[3] == 'G'
                && (content[4] & 0xFF) == 0x0D && (content[5] & 0xFF) == 0x0A
                && (content[6] & 0xFF) == 0x1A && (content[7] & 0xFF) == 0x0A) {
            return "png";
        }
        if (content.length >= 6
                && content[0] == 'G' && content[1] == 'I' && content[2] == 'F' && content[3] == '8'
                && (content[4] == '7' || content[4] == '9') && content[5] == 'a') {
            return "gif";
        }
        if (content.length >= 12
                && content[0] == 'R' && content[1] == 'I' && content[2] == 'F' && content[3] == 'F'
                && content[8] == 'W' && content[9] == 'E' && content[10] == 'B' && content[11] == 'P') {
            return "webp";
        }
        return null;
    }
}
