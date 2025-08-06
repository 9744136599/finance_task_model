package com.haers.finance.utils;

import com.aliyun.oss.OSSClient;
import com.aliyun.oss.model.*;
import com.baomidou.mybatisplus.core.toolkit.IdWorker;
import org.apache.commons.lang3.StringUtils;
import org.apache.velocity.shaded.commons.io.FilenameUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.env.Environment;
import org.springframework.stereotype.Component;

import javax.annotation.PostConstruct;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.net.URL;
import java.util.ArrayList;
import java.util.List;

@Component
public class OSSUtil {
    private static String accessKeyId;
    private static String accessKeySecret;
    private static String bucketName;
    private static String endpoint;
    private static String uploadUrl;

    public static String getUploadUrl() {
        return uploadUrl;
    }

    @Autowired
    private Environment env;

    @PostConstruct
    public void config() {
        accessKeyId = env.getProperty("oss.accessKeyId");
        accessKeySecret = env.getProperty("oss.accessKeySecret");
        bucketName = env.getProperty("oss.bucketName");
        endpoint = env.getProperty("oss.endpoint");
        uploadUrl = env.getProperty("oss.uploadUrl");
    }


    /**
     * @return OSSClient oss客户端
     * @throws
     * @Title: getOSSClient
     * @Description: 获取oss客户端
     */
    public static OSSClient getOSSClient() {
        OSSClient ossClient = new OSSClient(endpoint, accessKeyId, accessKeySecret);
        return ossClient;
    }


    /**
     * @param url        URL
     * @param objectName 上传文件目录和（包括文件名）例如“test/index.html”
     * @return void        返回类型
     * @throws
     * @Title: uploadByNetworkStream
     * @Description: 通过网络流上传文件
     */
    public static void uploadByNetworkStream(URL url, String objectName) {
        OSSClient ossClient = getOSSClient();
        try {
            InputStream inputStream = url.openStream();
            ossClient.putObject(bucketName, objectName, inputStream);
            ossClient.shutdown();
        } catch (IOException e) {
            e.printStackTrace();
        } finally {
            ossClient.shutdown();
        }
    }

    /**
     * @param inputStream 输入流
     * @param objectName  上传文件目录和（包括文件名） 例如“test/a.jpg”
     * @return void        返回类型
     * @throws
     * @Title: uploadByInputStream
     * @Description: 通过输入流上传文件
     */
    public static String uploadByInputStream(String objectName, InputStream inputStream) {
        OSSClient ossClient = getOSSClient();
        try {
            ossClient.putObject(bucketName, objectName, inputStream);
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            ossClient.shutdown();
        }
        return uploadUrl + objectName;
    }

    /**
     * @param file       上传的文件
     * @param objectName 上传文件目录和（包括文件名） 例如“test/a.jpg”
     * @return void        返回类型
     * @throws
     * @Title: uploadByFile
     * @Description: 通过file上传文件
     */
    public static void uploadByFile(File file, String objectName) {
        OSSClient ossClient = getOSSClient();
        try {
            ossClient.putObject(bucketName, objectName, file);
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            ossClient.shutdown();
        }
    }


    /**
     * @param key 文件路径/名称，例如“test/a.txt”
     * @return void            返回类型
     * @throws
     * @Title: deleteFile
     * @Description: 根据key删除oss服务器上的文件
     */
    public static void deleteFile(String key) {
        OSSClient ossClient = getOSSClient();
        ossClient.deleteObject(bucketName, key);
    }

    /**
     * @param key 文件路径和名称
     * @return InputStream    文件输入流
     * @throws
     * @Title: getInputStreamByOSS
     * @Description:根据key获取服务器上的文件的输入流
     */
    public static InputStream getInputStreamByOSS(String key) {
        InputStream content = null;
        OSSClient ossClient = getOSSClient();
        try {
            OSSObject ossObj = ossClient.getObject(bucketName, key);
            content = ossObj.getObjectContent();
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            ossClient.shutdown();
        }
        return content;
    }

    /**
     * @return List<String>  文件路径和大小集合
     * @throws
     * @Title: queryAllObject
     * @Description: 查询某个bucket里面的所有文件
     */
    public static List<String> queryAllObject() {
        List<String> results = new ArrayList<String>();
        OSSClient ossClient = getOSSClient();
        try {
            // ossClient.listObjects返回ObjectListing实例，包含此次listObject请求的返回结果。
            ObjectListing objectListing = ossClient.listObjects(bucketName);
            // objectListing.getObjectSummaries获取所有文件的描述信息。
            for (OSSObjectSummary objectSummary : objectListing.getObjectSummaries()) {
                results.add(" - " + objectSummary.getKey() + "  " + "(size = " + objectSummary.getSize() + ")");
            }
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            ossClient.shutdown();
        }
        return results;
    }


    public static void uploadFile(String objectKey, String filePath) {
        OSSClient ossClient = getOSSClient();
        ossClient.putObject(bucketName, objectKey, new File(filePath));
        ossClient.shutdown();
    }

    public static String upload(String fileName, InputStream inputStream) {
        return upload(fileName, (String) null, (InputStream) inputStream);
    }

    public static String upload(String fileName, String folder, InputStream inputStream) {
        String extension = FilenameUtils.getExtension(fileName);
        Long snowId = IdWorker.getId();
        String objectKey = (StringUtils.isNotBlank(folder) ? folder + "/" : "") + snowId + (StringUtils.isNotBlank(extension) ? "." + extension : "");
        ObjectMetadata metadata = new ObjectMetadata();
        metadata.addUserMetadata("originalFileName", fileName);
        OSSClient ossClient = getOSSClient();
        ossClient.putObject(bucketName, objectKey, inputStream, metadata);
        System.out.println("Put object:" + fileName + " successfully.");
        ossClient.shutdown();
        return objectKey;
    }

    public static String uploadGz(String objectKey, InputStream inputStream) {
        Long snowid = IdWorker.getId();
        objectKey = snowid + "/" + objectKey;
        OSSClient ossClient = getOSSClient();
        ObjectMetadata metadata = new ObjectMetadata();
        metadata.setContentType("application/json");
        ossClient.putObject(bucketName, objectKey, inputStream, metadata);
        System.out.println("Put object:" + objectKey + " successfully.");
        ossClient.shutdown();
        return objectKey;
    }

    public static String upload(File file, String objectKey) {
        OSSClient ossClient = getOSSClient();
        ObjectMetadata metadata = new ObjectMetadata();
        if (file.getName().endsWith("gz")) {
            metadata.setContentType("application/json");
            metadata.setContentEncoding("gzip");
        }
        ossClient.putObject(bucketName, objectKey, file, metadata);
        System.out.println("Put object:" + objectKey + " successfully.");
        ossClient.shutdown();
        return objectKey;
    }


    public static String upload(String fileName, File file) {
        return upload(fileName, (String) null, (File) file);
    }


    public static String upload(String fileName, String folder, File file) {
        String extension = FilenameUtils.getExtension(fileName);
        Long snowid = IdWorker.getId();
        String objectKey = "";
        objectKey = (StringUtils.isNotBlank(folder) ? folder + "/" : "") + snowid + (StringUtils.isNotBlank(extension) ? "." + extension : "");
//        if(fileName.endsWith(".json.gz")){
//             objectKey = (StringUtils.isNotBlank(folder) ? folder + "/" : "") + snowid +".json.gz";
//        }else {
//             objectKey = (StringUtils.isNotBlank(folder) ? folder + "/" : "") + snowid + (StringUtils.isNotBlank(extension) ? "." + extension : "");
//        }
        OSSClient ossClient = getOSSClient();
        ObjectMetadata metadata = new ObjectMetadata();
        if (file.getName().endsWith("gz")) {
            metadata.setContentType("application/json");
            metadata.setContentEncoding("gzip");
        }
        ossClient.putObject(bucketName, objectKey, file, metadata);
        System.out.println("Put object:" + fileName + " successfully.");
        ossClient.shutdown();
        return objectKey;
    }


    /**
     * 下载文件到本地
     *
     * @param objectName 完整文件名, 例如abc/efg/123.jpg
     * @param localFile  下载到本地文件目录
     */
    public static void downFile(String objectName, String localFile,String path) throws Exception {
        File folder = new File(path);
        if (!folder.exists() && !folder.isDirectory()) {
            folder.mkdirs();
        }
        // 创建OSSClient实例。
        OSSClient ossClient = getOSSClient();
        // 下载OSS文件到本地文件。如果指定的本地文件存在会覆盖，不存在则新建。
        ossClient.getObject(new GetObjectRequest(bucketName, objectName), new File(localFile));
        // 关闭OSSClient。
        ossClient.shutdown();
    }


    private static String downloadOSS(String bucketName, List<String> objectNames) {
        String basePath = "src/main/resources/files";
        OSSClient ossClient = null;
        try {
            //创建OSSClient实例，用于操作oss空间
            ossClient = getOSSClient();
            for (String objectName : objectNames) {
                //指定文件保存路径
                String filePath = basePath + "/" + objectName.substring(0, objectName.lastIndexOf("/"));
                //判断文件目录是否存在，不存在则创建
                File file = new File(filePath);
                if (!file.exists()) {
                    file.mkdirs();
                }
                //判断保存文件名是否加后缀
                if (objectName.contains(".")) {
                    //指定文件保存名称
                    filePath = filePath + "/" + objectName.substring(objectName.lastIndexOf("/") + 1);
                }

                //获取OSS文件并保存到本地指定路径中，此文件路径一定要存在，若保存目录不存在则报错，若保存文件名已存在则覆盖本地文件
                ossClient.getObject(new GetObjectRequest(bucketName, objectName), new File(filePath));
            }
        } catch (Exception e) {
            System.out.println(e.getMessage());
            e.printStackTrace();
            throw new RuntimeException(e.getMessage());
        } finally {
            //关闭oss连接
            if (ossClient != null) {
                ossClient.shutdown();
            }
        }
        return basePath;
    }


}

