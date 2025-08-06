package com.haers.finance.utils;


import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.*;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLDecoder;
import java.net.URLEncoder;
import java.nio.channels.FileChannel;
import java.nio.charset.StandardCharsets;
import java.util.Date;
import java.util.List;

/**
 * @program: haers-customization
 * @description:
 * @author: hdxj_lx
 * @Date: 2020-07-15 15:42
 **/
@Slf4j
public class FileUtil {

    private static String[] IEBrowserSignals = {"MSIE", "Trident", "Edge"};

    //MultipartFile转File
    public static File transferToFile(MultipartFile multipartFile) {
        File file = null;
        try {
            String originalFilename = multipartFile.getOriginalFilename();
            if (StringUtils.isNotBlank(originalFilename)) {
                String[] filename = originalFilename.split("\\.");
                file = File.createTempFile(filename[0] + new Date().getTime(), "." + filename[1]);
                multipartFile.transferTo(file);
                file.deleteOnExit();
            }

        } catch (IOException e) {
            e.printStackTrace();
        }
        return file;
    }


    public static void deleteFile(File file) {
        if (file.exists()) {
            if (file.isDirectory()) {
                File[] files = file.listFiles();
                for (File value : files) {
                    deleteFile(value);
                }
            }
        }
        file.delete();
    }

    public static void fileWrite(String str, String fileNamePath) throws IOException {
        FileWriter writer = null;
        try {
            File file = new File(fileNamePath);
            if (!file.getParentFile().exists()) {
                file.getParentFile().mkdirs();
                file.createNewFile();
            }
            writer = new FileWriter(file, true);
            writer.write(str + System.getProperty("line.separator"));

        } catch (IOException e) {
            log.error(e.getMessage());
        } finally {
            if (writer != null) {
                writer.close();
            }
        }
    }


    public static void copyFile(File source, File dest) throws IOException {
        FileChannel inputChannel = null;
        FileChannel outputChannel = null;
        try {
            inputChannel = new FileInputStream(source).getChannel();
            outputChannel = new FileOutputStream(dest).getChannel();
            outputChannel.transferFrom(inputChannel, 0, inputChannel.size());
        } finally {
            inputChannel.close();
            outputChannel.close();
        }
    }

    /**
     * @param srcFile     Unzipped file
     * @param destDirPath Unzipped destination folder
     * @throws RuntimeException
     * @throws IOException
     * @author panchaoyuan
     */
//    public static void unZip(MultipartFile srcFile, String destDirPath, String savePath) throws RuntimeException, IOException {
//        long startTime = System.currentTimeMillis();
//        ModelPathVo vo = new ModelPathVo();
//        File file = null;
//        InputStream ins = srcFile.getInputStream();
//        file = new File(savePath + srcFile.getOriginalFilename());
//        log.info(">>>>>>>>>>MultipartFile transform to File,MultipartFile name:" + srcFile.getOriginalFilename());
//        inputStreamToFile(ins, file);
//
//        if (!file.exists()) {
//            throw new RuntimeException(file.getPath() + ",file is not found");
//        }
//        ZipFile zipFile = null;
//        try {
//            zipFile = new ZipFile(file);
//            Enumeration<?> entries = zipFile.entries();
//            while (entries.hasMoreElements()) {
//                ZipEntry entry = (ZipEntry) entries.nextElement();
//                log.info(">>>>>>>>>>zipFile context name:" + entry.getName());
//                if (entry.isDirectory()) {
//                    String dirPath = destDirPath + File.separator + entry.getName();
//                    File dir = new File(dirPath);
//                    dir.mkdirs();
//                } else {
//                    File targetFile = new File(destDirPath + File.separator + entry.getName());
//                    targetFile.setExecutable(true);
//                    if (!targetFile.getParentFile().exists()) {
//                        targetFile.getParentFile().mkdirs();
//                    }
//                    targetFile.createNewFile();
//                    InputStream is = zipFile.getInputStream(entry);
//                    FileOutputStream fos = new FileOutputStream(targetFile);
//                    int len;
//                    byte[] buf = new byte[1024];
//                    while ((len = is.read(buf)) != -1) {
//                        fos.write(buf, 0, len);
//                    }
//                    fos.close();
//                    is.close();
//
//                }
//            }
//            long endTime = System.currentTimeMillis();
//            log.info(">>>>>>>>>>unZip time-->" + (endTime - startTime) + " ms");
//        } catch (Exception e) {
//            throw new RuntimeException("unzip error from FileUtil", e);
//        } finally {
//            if (zipFile != null) {
//                try {
//                    zipFile.close();
//                } catch (IOException e) {
//                    e.printStackTrace();
//                }
//            }
//
//            //MultipartFile change to file may create a temp file in the project root folder(delete the temp file)
//            File del = new File(file.toURI());
//            del.delete();
//        }
//    }

    /**
     * MultipartFile changed to File
     *
     * @return
     * @author panchaoyuan
     */
    public static void inputStreamToFile(InputStream ins, File file) {
        try {
            OutputStream os = new FileOutputStream(file);
            int bytesRead = 0;
            byte[] buffer = new byte[8192];
            while ((bytesRead = ins.read(buffer, 0, 8192)) != -1) {
                os.write(buffer, 0, bytesRead);
            }
            os.close();
            ins.close();
            log.info(">>>>>>>>>>MultipartFile transform to File completed!");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static List<File> getSubFiles(String desFile, List<File> fileList) {
        File file = new File(desFile);
        File[] files = file.listFiles();
        for (File fileIndex : files) {
            if (!fileIndex.exists()) {
                throw new NullPointerException("Cannot find " + fileIndex);
            } else if (fileIndex.isFile()) {
                fileList.add(fileIndex);
            } else {
                if (fileIndex.isDirectory()) {
                    getSubFiles(fileIndex.getAbsolutePath(), fileList);
                }
            }
        }
        return fileList;
    }

//    public static String readJsonFile(String filePath) throws IOException {
//        String content = null;
//        try {
//            content = FileUtils.readFileToString(new File(filePath), "UTF-8");
//        } catch (IOException e) {
//            throw e;
//        }
//        return content;
//    }
//
//    //写文件
//    public static String writeJsonfile(String content, String filePath) throws IOException {
//        try {
//            FileUtils.writeStringToFile(new File(filePath), content, "UTF-8");
//        } catch (IOException e) {
//            throw e;
//        }
//        return "success";
//    }

    public static File createJsonFile(String jsonString, String filePath, String fileName) {
        String fullPath = filePath + File.separator + fileName + ".json";
        File file = new File(fullPath);

        try {
            if (!file.getParentFile().exists()) {
                file.getParentFile().mkdirs();
            }
            if (file.exists()) {
                file.delete();
            }
            file.createNewFile();
            Writer write = new OutputStreamWriter(new FileOutputStream(file), "UTF-8");
            write.write(jsonString);
            write.flush();
            write.close();
        } catch (Exception var6) {
            var6.printStackTrace();
        }
        return file;
    }


    public static void getFiles(HttpServletResponse response, HttpServletRequest request, String path, String fileName) throws IOException {
        String urlString = URLDecoder.decode(path, "UTF-8");
        setResponse(response, request, fileName, "application/octet-stream");
        urlString = urlString.replace("\\", "/");
        URL url = new URL(urlString);
        /*String host = url.getHost();
        Pattern reg = Pattern.compile(ipReg);
        Matcher match = reg.matcher(host);
        if (match.find()) {
            throw new IllegalStateException("下载时屏蔽内网地址");
        }*/
        HttpURLConnection conn = (HttpURLConnection) url.openConnection();
        // 设置超时间为5秒
        conn.setConnectTimeout(5 * 1000);
        // 防止屏蔽程序抓取而返回403错误
        conn.setRequestProperty("User-Agent", "Mozilla/4.0 (compatible; MSIE 5.0; Windows NT; DigExt)");
        // 得到输入流
        InputStream in = conn.getInputStream();
        OutputStream os = response.getOutputStream();
        byte[] b = new byte[8192];
        int length;
        while ((length = in.read(b)) != -1) {
            os.write(b, 0, length);
        }
        in.close();
        os.close();
    }

    private static void setResponse(HttpServletResponse response, HttpServletRequest request, String fileName, String contentType) throws IOException {
        boolean isMSIE = isMSBrowser(request);
        if (isMSIE) {
            fileName = URLEncoder.encode(fileName, "UTF-8");
        } else {
            fileName = new String(fileName.getBytes(StandardCharsets.UTF_8), StandardCharsets.ISO_8859_1);
        }
        response.reset();
        response.setCharacterEncoding("UTF-8");
        response.setContentType(contentType);
        response.setHeader("Content-Disposition", "attachment;fileName=" + fileName);
    }

    public static boolean isMSBrowser(HttpServletRequest request) {
        String userAgent = request.getHeader("User-Agent");
        for (String signal : IEBrowserSignals) {
            if (userAgent.contains(signal)) {
                return true;
            }
        }
        return false;
    }

}

