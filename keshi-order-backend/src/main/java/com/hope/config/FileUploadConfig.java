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
 * 通过 /api/files/avatar/** 对外提供访问，数据库里只存相对 URL，便于换机器/换域名。
 */
@Slf4j
@Configuration
public class FileUploadConfig implements WebMvcConfigurer {

    /** 头像上传目录，可在配置文件中用 app.upload.avatar-dir 覆盖 */
    private final Path avatarDir;

    public FileUploadConfig(@Value("${app.upload.avatar-dir:${user.home}/shike-uploads/avatar}") String avatarDir) {
        this.avatarDir = Paths.get(avatarDir).toAbsolutePath().normalize();
    }

    @PostConstruct
    public void init() throws IOException {
        Files.createDirectories(avatarDir);
        log.info("头像上传目录：{}", avatarDir);
    }

    public Path getAvatarDir() {
        return avatarDir;
    }

    /**
     * 头像静态资源映射：/api/files/avatar/xxx.png -> 本地上传目录
     */
    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        String location = avatarDir.toUri().toString();
        if (!location.endsWith("/")) {
            location = location + "/";
        }
        registry.addResourceHandler("/api/files/avatar/**")
                .addResourceLocations(location);
    }

    /**
     * 放开 multipart 大小限制：业务层限制头像 2MB，这里留出余量，
     * 超过限制时由 GlobalExceptionHandler 统一转为友好提示。
     */
    @Bean
    public MultipartConfigElement multipartConfigElement() {
        String tempDir = System.getProperty("java.io.tmpdir");
        return new MultipartConfigElement(tempDir,
                5L * 1024 * 1024,
                6L * 1024 * 1024,
                0);
    }
}
