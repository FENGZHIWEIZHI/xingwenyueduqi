package com.news.service;

import java.io.IOException;
import java.io.InputStream;
import java.io.FileInputStream;
import java.io.File;
import java.util.Properties;

/**
 * 配置加载器 - 从 config.properties 读取配置项
 * 优先从项目根目录读取，找不到则回退到 classpath
 */
public class ConfigLoader {

    private static final String CONFIG_FILE = "config.properties";
    private static final Properties props = new Properties();

    static {
        try {
            // 首先尝试从项目根目录加载（开发环境，与 src 同级）
            File file = new File(CONFIG_FILE);
            if (file.exists()) {
                try (FileInputStream fis = new FileInputStream(file)) {
                    props.load(fis);
                }
            } else {
                // 回退到 classpath（打包后）
                try (InputStream is = ConfigLoader.class.getClassLoader().getResourceAsStream(CONFIG_FILE)) {
                    if (is != null) {
                        props.load(is);
                    } else {
                        System.err.println("⚠️ 未找到 " + CONFIG_FILE + " 配置文件");
                    }
                }
            }
        } catch (IOException e) {
            System.err.println("加载配置文件失败: " + e.getMessage());
        }
    }

    /**
     * 获取配置值
     */
    public static String get(String key) {
        return props.getProperty(key);
    }

    /**
     * 获取配置值，带默认值
     */
    public static String get(String key, String defaultValue) {
        return props.getProperty(key, defaultValue);
    }
}