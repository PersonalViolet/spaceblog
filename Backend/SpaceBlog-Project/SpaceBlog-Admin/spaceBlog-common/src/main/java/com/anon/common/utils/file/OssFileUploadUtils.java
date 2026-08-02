package com.anon.common.utils.file;

import java.io.IOException;
import java.io.InputStream;
import java.net.URL;
import com.aliyun.oss.OSS;
import com.anon.common.config.oss.AliyunOssProperties;
import com.anon.common.exception.file.FileNameLengthLimitExceededException;
import com.anon.common.exception.file.FileSizeLimitExceededException;
import com.anon.common.exception.file.InvalidExtensionException;
import com.anon.common.utils.DateUtils;
import com.anon.common.utils.StringUtils;
import com.anon.common.utils.spring.SpringUtils;
import com.anon.common.utils.uuid.IdUtils;
import org.springframework.web.multipart.MultipartFile;

/**
 * 阿里云 OSS 文件上传工具类
 *
 * @author anon
 */
public class OssFileUploadUtils
{
    /** 管端上传到 OSS 的基础路径前缀（与用户端区分） */
    private static final String BASE_PATH = "spaceblog/admin-upload/";

    private OssFileUploadUtils()
    {
    }

    private static OSS ossClient()
    {
        return SpringUtils.getBean(OSS.class);
    }

    private static AliyunOssProperties ossProperties()
    {
        return SpringUtils.getBean(AliyunOssProperties.class);
    }

    /**
     * 以默认配置上传文件（允许全部默认扩展名）
     *
     * @param file 上传的文件
     * @return 文件的完整访问 URL
     * @throws FileSizeLimitExceededException 如果超出最大大小
     * @throws FileNameLengthLimitExceededException 文件名太长
     * @throws InvalidExtensionException 文件校验异常
     * @throws IOException 读写文件出错时
     */
    public static final String upload(MultipartFile file)
            throws FileSizeLimitExceededException, FileNameLengthLimitExceededException, InvalidExtensionException,
            IOException
    {
        return upload(file, MimeTypeUtils.DEFAULT_ALLOWED_EXTENSION);
    }

    /**
     * 上传文件到阿里云 OSS
     *
     * @param file 上传的文件
     * @param allowedExtension 允许的扩展名列表
     * @return 文件的完整访问 URL
     * @throws FileSizeLimitExceededException 如果超出最大大小
     * @throws FileNameLengthLimitExceededException 文件名太长
     * @throws InvalidExtensionException 文件校验异常
     * @throws IOException 读写文件出错时
     */
    public static final String upload(MultipartFile file, String[] allowedExtension)
            throws FileSizeLimitExceededException, FileNameLengthLimitExceededException, InvalidExtensionException,
            IOException
    {
        FileUploadUtils.assertAllowed(file, allowedExtension);

        String objectKey = BASE_PATH + DateUtils.datePath() + "/" + IdUtils.fastSimpleUUID() + "."
                + FileUploadUtils.getExtension(file);
        AliyunOssProperties properties = ossProperties();
        try (InputStream in = file.getInputStream())
        {
            ossClient().putObject(properties.getBucketName(), objectKey, in);
        }
        return buildObjectUrl(objectKey);
    }

    /**
     * 根据对象 key 拼接完整访问 URL，优先使用配置的自定义域名
     *
     * @param objectKey 对象 key
     * @return 完整访问 URL
     */
    public static final String buildObjectUrl(String objectKey)
    {
        AliyunOssProperties properties = ossProperties();
        if (StringUtils.isNotEmpty(properties.getDomain()))
        {
            String domain = properties.getDomain();
            if (!domain.endsWith("/"))
            {
                domain = domain + "/";
            }
            return domain + objectKey;
        }
        return "https://" + properties.getBucketName() + "." + properties.getEndpoint() + "/" + objectKey;
    }

    /**
     * 从完整 URL 中提取 OSS 对象 key
     *
     * @param url 完整访问 URL
     * @return 对象 key
     */
    public static final String extractObjectKeyFromUrl(String url)
    {
        if (StringUtils.isEmpty(url))
        {
            return url;
        }
        try
        {
            URL urlObj = new URL(url);
            String path = urlObj.getPath();
            return path.substring(1);
        }
        catch (Exception e)
        {
            return url;
        }
    }

    /**
     * 根据完整 URL 删除 OSS 对象
     *
     * @param url 完整访问 URL
     */
    public static final void deleteObjectByUrl(String url)
    {
        if (StringUtils.isEmpty(url))
        {
            return;
        }
        String objectKey = extractObjectKeyFromUrl(url);
        AliyunOssProperties properties = ossProperties();
        ossClient().deleteObject(properties.getBucketName(), objectKey);
    }
}
