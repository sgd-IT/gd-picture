package com.company.gdpicturebackend.manager;

import com.company.gdpicturebackend.model.CosProperties;
import com.qcloud.cos.COSClient;
import com.qcloud.cos.model.COSObject;
import com.qcloud.cos.model.GetObjectRequest;
import com.qcloud.cos.model.PutObjectRequest;
import com.qcloud.cos.model.PutObjectResult;
import com.qcloud.cos.model.ciModel.persistence.PicOperations;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.io.File;
import java.io.IOException;

@Component
public class CosManager {

    @Resource
    private CosProperties cosProperties;

    @Resource
    private COSClient cosClient;

    // ... 一些操作 COS 的方法


    /**
     * 上传文件
     *
     * @param file
     * @param key
     * @return
     * @throws IOException
     */
    public PutObjectResult putLocalFile(File file, String key) {
        PutObjectRequest putObjectRequest = new PutObjectRequest(cosProperties.getBucket(), key, file);
        return cosClient.putObject(putObjectRequest);
    }

    /**
     * 上传文件（附带图片信息）
     */
    public PutObjectResult putPictureObject(String key, File file) {
        PutObjectRequest putObjectRequest = new PutObjectRequest(cosProperties.getBucket(), key,
                file);
        // 对图片进行处理（获取基本信息也被视作为一种处理）
        PicOperations picOperations = new PicOperations();
        // 1 表示返回原图信息
        picOperations.setIsPicInfo(1);
        // 构造处理参数
        putObjectRequest.setPicOperations(picOperations);
        return cosClient.putObject(putObjectRequest);
    }

    /**
     * 下载文件
     */
    public COSObject downloadFile(String key) {
        GetObjectRequest getObjectRequest = new GetObjectRequest(cosProperties.getBucket(), key);
        return cosClient.getObject(getObjectRequest);
    }




}

