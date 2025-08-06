package com.haers.finance.utils;

import java.io.*;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

/**
 * @author
 * @date 2023/6/26$ 15:16$
 * @description
 * @see
 * @since
 */
public class ZipUtils {


    static void test01() throws IOException {
        String compresspath = "D:\\temporary\\222222\\111123";
        ZipOutputStream zipOutputStream = new ZipOutputStream(new FileOutputStream(compresspath + "121哈.zip"));
        File file = new File(compresspath);
        compressZip(zipOutputStream, file, "");
        //必须关闭,否则压缩后的zip包有问题,不能解压
        zipOutputStream.closeEntry();
        zipOutputStream.close();
    }

    public static void compressZip(ZipOutputStream zipOutput, File file, String suffixpath) {
        File[] listFiles = file.listFiles();// 列出所有的文件
        for (File fi : listFiles) {
            if (-1!=fi.getName().indexOf(".zip")){
                continue;
            }
            if (fi.isDirectory()) {
                if (suffixpath.equals("")) {
                    compressZip(zipOutput, fi, fi.getName());
                } else {
                    compressZip(zipOutput, fi, suffixpath + File.separator + fi.getName());
                }
            } else {
                zip(zipOutput, fi, suffixpath);
            }
        }
    }

    public static void zip(ZipOutputStream zipOutput, File file, String suffixpath) {
        try {
            ZipEntry zEntry = null;
            if (suffixpath.equals("")) {
                zEntry = new ZipEntry(file.getName());
            } else {
                zEntry = new ZipEntry(suffixpath + File.separator + file.getName());
            }
            //核心代码
            zipOutput.putNextEntry(zEntry);
            //将给定文件写入到压缩包中
            BufferedInputStream bis = new BufferedInputStream(new FileInputStream(file));
            byte[] buffer = new byte[1024];
            int read = 0;
            while ((read = bis.read(buffer)) != -1) {
                //会自动压缩流数据
                zipOutput.write(buffer, 0, read);
            }
            bis.close();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }


    //测试方法
    public static void main(String[] args) throws IOException {
        test01();
        //zipFileTree(new File("D:\\temporary\\222222\\111123"), "zip");
    }

}
