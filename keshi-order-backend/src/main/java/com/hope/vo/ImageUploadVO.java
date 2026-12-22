package com.hope.vo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 图片上传结果
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ImageUploadVO {
    /** 图片访问地址，形如 /api/files/image/xxx.png */
    private String url;
}
