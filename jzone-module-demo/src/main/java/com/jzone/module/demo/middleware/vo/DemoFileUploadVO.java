package com.jzone.module.demo.middleware.vo;

import lombok.Data;

/**
 * MinIO 文件上传结果 VO
 */
@Data
public class DemoFileUploadVO {

    private String originalFilename;
    private String bucketName;
    private String folderPath;
    private String objectName;
    private String url;
    private Long size;
    private String contentType;
}
