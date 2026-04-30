package com.news.service;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import com.news.model.News;
import com.news.model.NewsResponse;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.Collections;
import java.util.List;

/**
 * 新闻API服务 - 调用聚合数据头条接口获取新闻列表
 */
public class NewsApiService {

    // API地址
    private static final String API_URL = "https://v.juhe.cn/toutiao/index";
    // API Key
    private final String apiKey;

    public NewsApiService(String apiKey) {
        this.apiKey = apiKey;
    }

    /**
     * 获取新闻列表
     *
     * @param type     新闻类型 (top/guonei/guoji/yule/tiyu/junshi/keji/caijing/youxi/qiche/jiankang)
     * @param page     当前页数 (1-50)
     * @param pageSize 每页条数 (最大30)
     * @return 新闻列表
     */
    public List<News> fetchNews(String type, int page, int pageSize) {
        try {
            // 构建请求URL
            StringBuilder urlBuilder = new StringBuilder(API_URL);
            urlBuilder.append("?key=").append(apiKey);
            urlBuilder.append("&page=").append(page);
            urlBuilder.append("&page_size=").append(pageSize);

            if (type != null && !type.isEmpty()) {
                urlBuilder.append("&type=").append(URLEncoder.encode(type, StandardCharsets.UTF_8.name()));
            }

            URL url = new URL(urlBuilder.toString());
            HttpURLConnection connection = (HttpURLConnection) url.openConnection();
            connection.setRequestMethod("GET");
            connection.setConnectTimeout(10000);
            connection.setReadTimeout(10000);
            connection.setRequestProperty("Accept", "application/json");

            int responseCode = connection.getResponseCode();
            if (responseCode != 200) {
                System.err.println("请求失败，响应码: " + responseCode);
                return Collections.emptyList();
            }

            // 读取响应
            BufferedReader reader = new BufferedReader(
                    new InputStreamReader(connection.getInputStream(), StandardCharsets.UTF_8));
            StringBuilder response = new StringBuilder();
            String line;
            while ((line = reader.readLine()) != null) {
                response.append(line);
            }
            reader.close();
            connection.disconnect();

            // 解析JSON
            Gson gson = new Gson();
            NewsResponse newsResponse = gson.fromJson(response.toString(), NewsResponse.class);

            if (newsResponse.getErrorCode() != 0) {
                System.err.println("API返回错误: " + newsResponse.getReason());
                return Collections.emptyList();
            }

            NewsResponse.Result result = newsResponse.getResult();
            if (result == null || result.getData() == null) {
                return Collections.emptyList();
            }

            return result.getData();

        } catch (Exception e) {
            System.err.println("获取新闻失败: " + e.getMessage());
            e.printStackTrace();
            return Collections.emptyList();
        }
    }

    /**
     * 获取新闻列表（使用默认参数）
     */
    public List<News> fetchNews() {
        return fetchNews("top", 1, 30);
    }

    /**
     * 获取指定类型的新闻（默认第1页，30条）
     */
    public List<News> fetchNewsByType(String type) {
        return fetchNews(type, 1, 30);
    }
}
