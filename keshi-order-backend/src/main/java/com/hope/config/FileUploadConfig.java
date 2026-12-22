package com.hope.config;

import jakarta.annotation.PostConstruct;
import jakarta.servlet.MultipartConfigElement;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

/**
 * 本地上传文件配置。
 * <p>
 * 头像文件保存在 app.upload.avatar-dir 指定的目录（默认 ${user.home}/shike-uploads/avatar），
 * 通过 /api/files/avatar/** 对外提供访问；
 * 商家图片（店铺头像、菜品图片）保存在 app.upload.image-dir（默认 ${user.home}/shike-uploads/image），
 * 通过 /api/files/image/** 对外提供访问。数据库里只存相对 URL，便于换机器/换域名。
 */
@Slf4j
@Configuration
public class FileUploadConfig implements WebMvcConfigurer {

    /** 头像上传目录，可在配置文件中用 app.upload.avatar-dir 覆盖 */
    private final Path avatarDir;

    /** 商家图片上传目录，可在配置文件中用 app.upload.image-dir 覆盖 */
    private final Path imageDir;

    public FileUploadConfig(
            @Value("${app.upload.avatar-dir:${user.home}/shike-uploads/avatar}") String avatarDir,
            @Value("${app.upload.image-dir:${user.home}/shike-uploads/image}") String imageDir) {
        this.avatarDir = Paths.get(avatarDir).toAbsolutePath().normalize();
        this.imageDir = Paths.get(imageDir).toAbsolutePath().normalize();
    }

    @PostConstruct
    public void init() throws IOException {
        Files.createDirectories(avatarDir);
        Files.createDirectories(imageDir);
        log.info("头像上传目录：{}", avatarDir);
        log.info("商家图片上传目录：{}", imageDir);
    }

    public Path getAvatarDir() {
        return avatarDir;
    }

    public Path getImageDir() {
        return imageDir;
    }

    /**
     * 静态资源映射：
     * /api/files/avatar/xxx.png -> 头像上传目录
     * /api/files/image/xxx.png  -> 商家图片上传目录
     */
    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        registry.addResourceHandler("/api/files/avatar/**")
                .addResourceLocations(toLocation(avatarDir));
        registry.addResourceHandler("/api/files/image/**")
                .addResourceLocations(toLocation(imageDir));
    }

    private String toLocation(Path dir) {
        String location = dir.toUri().toString();
        return location.endsWith("/") ? location : location + "/";
    }

    /**
     * 放开 multipart 大小限制：业务层限制头像 2MB、商家图片 5MB，这里留出余量，
     * 超过限制时由 GlobalExceptionHandler 统一转为友好提示。
     */
    @Bean
    public MultipartConfigElement multipartConfigElement() {
        String tempDir = System.getProperty("java.io.tmpdir");
        return new MultipartConfigElement(tempDir,
                10L * 1024 * 1024,
                11L * 1024 * 1024,
                0);
    }
}
