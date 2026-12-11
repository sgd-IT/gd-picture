package com.company.gdpicturebackend.service.impl;

import cn.hutool.core.io.FileUtil;
import cn.hutool.core.util.NumberUtil;
import cn.hutool.core.util.RandomUtil;
import com.company.gdpicturebackend.exception.BusinessException;
import com.company.gdpicturebackend.exception.ErrorCode;
import com.company.gdpicturebackend.exception.ThrowUtils;
import com.company.gdpicturebackend.manager.CosManager;
import com.company.gdpicturebackend.model.CosProperties;
import com.company.gdpicturebackend.model.dto.file.UploadPictureResult;
import com.company.gdpicturebackend.service.FileService;
import com.company.gdpicturebackend.service.PictureService;
import com.company.gdpicturebackend.service.UserService;
import com.qcloud.cos.model.PutObjectResult;
import com.qcloud.cos.model.ciModel.persistence.ImageInfo;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import javax.annotation.Resource;
import java.io.File;
import java.io.IOException;
import java.util.Arrays;
import java.util.List;

@Slf4j
@Service
public class FileServiceImpl implements FileService {

    @Resource
    private CosManager cosManager;
    @Resource
    private CosProperties cosProperties;

    /**
     * 上传图片
     * @param multipartFile
     * @param uploadPathPrefix
     * @return
     */
    @Override
    public UploadPictureResult uploadPicture(MultipartFile multipartFile, String uploadPathPrefix) {
        //1.校验图片
        validPicture(multipartFile);
        //2.组装上传路径
        String uuid = RandomUtil.randomNumbers(16);
        //获取原始文件名
        String originFilename = multipartFile.getOriginalFilename();
        //组织上传文件名
        String uploadFileName = String.format("%s.%s.%s", System.currentTimeMillis(), uuid, FileUtil.getSuffix(originFilename));
        String uploadPath = String.format("%s%s", uploadPathPrefix, uploadFileName);
        File file = null;
        //3.创建临时文件
        try {
            file = File.createTempFile(uploadPath, null);
            multipartFile.transferTo(file);

            //4.上传图片
            PutObjectResult putObjectResult = cosManager.putPictureObject(uploadPath, file);
            ImageInfo imageInfo = putObjectResult.getCiUploadResult().getOriginalInfo().getImageInfo();

            //5.返回上传结果
            int picWidth = imageInfo.getWidth();
            int picHeight = imageInfo.getHeight();
            double picScale = NumberUtil.round(picWidth * 1.0 / picHeight, 2).doubleValue();

            UploadPictureResult uploadPictureResult = new UploadPictureResult();
            uploadPictureResult.setUrl(cosProperties.getHost() + "/" + uploadPath);
            uploadPictureResult.setPicName(uploadFileName);
            uploadPictureResult.setPicSize(multipartFile.getSize());
            uploadPictureResult.setPicWidth(picWidth);
            uploadPictureResult.setPicHeight(picHeight);
            uploadPictureResult.setPicScale(picScale);
            uploadPictureResult.setPicFormat(imageInfo.getFormat());

            return uploadPictureResult;
        } catch (IOException e) {
            log.error("上传图片失败", e);
            throw new BusinessException(ErrorCode.SYSTEM_ERROR, "上传图片失败");
        } finally {
            this.deleteTempFile(file);
        }
    }




    /**
     * 校验文件
     *
     * @param multipartFile multipart 文件
     */
    public void validPicture(MultipartFile multipartFile) {
        ThrowUtils.throwIf(multipartFile == null, ErrorCode.PARAMS_ERROR, "文件不能为空");
        // 1. 校验文件大小
        long fileSize = multipartFile.getSize();
        final long ONE_M = 1024 * 1024L;
        ThrowUtils.throwIf(fileSize > 10 * ONE_M, ErrorCode.PARAMS_ERROR, "文件大小不能超过 10M");
        // 2. 校验文件后缀
        String fileSuffix = FileUtil.getSuffix(multipartFile.getOriginalFilename());
        // 允许上传的文件后缀
        final List<String> ALLOW_FORMAT_LIST = Arrays.asList("jpeg", "jpg", "png", "webp");
        ThrowUtils.throwIf(!ALLOW_FORMAT_LIST.contains(fileSuffix), ErrorCode.PARAMS_ERROR, "文件类型错误");
    }

    /**
     * 删除临时文件
     *
     * @param file
     */
    public void deleteTempFile(File file) {
        if (file == null) {
            return;
        }
        boolean isDeleted = FileUtil.del(file);
        if (!isDeleted) {
            log.error("删除临时文件失败", file);
        }
    }
}
