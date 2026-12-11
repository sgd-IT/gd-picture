package com.company.gdpicturebackend.service;

import com.company.gdpicturebackend.model.dto.file.UploadPictureResult;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

/**
 * 文件服务
 */
public interface FileService {

    /**
     * 上传文件
     * @param file
     * @param uploadPath
     * @return
     */
    UploadPictureResult uploadPicture(MultipartFile file,String uploadPath);
}
