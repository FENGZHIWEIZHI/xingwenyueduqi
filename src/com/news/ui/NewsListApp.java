package com.news.ui;

import com.news.model.News;
import com.news.service.ConfigLoader;
import com.news.service.NewsApiService;

import java.util.List;
import java.util.Scanner;

public class NewsListApp {

    private static final String API_KEY = ConfigLoader.get("api.key", "");
    private static final NewsApiService newsService = new NewsApiService(API_KEY);

    private static final String[] TYPE_NAMES = {
            "推荐(top)", "国内(guonei)", "国际(guoji)", "娱乐(yule)",
            "体育(tiyu)", "军事(junshi)", "科技(keji)", "财经(caijing)",
            "游戏(youxi)", "汽车(qiche)", "健康(jiankang)"
    };
    private static final String[] TYPE_VALUES = {
            "top", "guonei", "guoji", "yule",
            "tiyu", "junshi", "keji", "caijing",
            "youxi", "qiche", "jiankang"
    };

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        System.out.println("========================================");
        System.out.println("           新闻头条列表");
        System.out.println("========================================");
        System.out.println();

        while (true) {
            System.out.println("请选择新闻分类：");
            for (int i = 0; i < TYPE_NAMES.length; i++) {
                System.out.printf("  %d. %s%n", i + 1, TYPE_NAMES[i]);
            }
            System.out.println("  0. 退出");
            System.out.print("请输入编号: ");

            int choice;
            try {
                choice = Integer.parseInt(scanner.nextLine().trim());
            } catch (NumberFormatException e) {
                System.out.println("输入无效，请输入数字编号！\n");
                continue;
            }

            if (choice == 0) {
                System.out.println("感谢使用，再见！");
                break;
            }

            if (choice < 1 || choice > TYPE_NAMES.length) {
                System.out.println("编号超出范围，请重新选择！\n");
                continue;
            }

            String type = TYPE_VALUES[choice - 1];
            String typeName = TYPE_NAMES[choice - 1];

            System.out.printf("\n正在获取【%s】新闻...\n", typeName);
            List<News> newsList = newsService.fetchNewsByType(type);

            if (newsList.isEmpty()) {
                System.out.println("暂未获取到新闻数据，请稍后重试！\n");
                continue;
            }

            displayNewsList(newsList, typeName);

            System.out.print("\n输入新闻编号查看详情(0返回主菜单): ");
            try {
                int detailChoice = Integer.parseInt(scanner.nextLine().trim());
                if (detailChoice > 0 && detailChoice <= newsList.size()) {
                    showNewsDetail(newsList.get(detailChoice - 1));
                }
            } catch (NumberFormatException e) {
                // 忽略非数字输入
            }

            System.out.println();
        }

        scanner.close();
    }

    private static void displayNewsList(List<News> newsList, String typeName) {
        System.out.printf("\n========== 【%s】新闻列表（共%d条）==========\n", typeName, newsList.size());
        System.out.println("--------------------------------------------------------------------");
        for (int i = 0; i < newsList.size(); i++) {
            News news = newsList.get(i);
            System.out.printf("  %2d. [%s] %s%n", i + 1,
                    news.getCategory() != null ? news.getCategory() : typeName,
                    news.getTitle());
            System.out.printf("      来源: %s | 时间: %s%n",
                    news.getAuthorName() != null ? news.getAuthorName() : "未知",
                    news.getDate() != null ? news.getDate() : "未知");
            System.out.println("--------------------------------------------------------------------");
        }
    }

    private static void showNewsDetail(News news) {
        System.out.println("\n========== 新闻详情 ==========");
        System.out.println("标题: " + news.getTitle());
        System.out.println("来源: " + (news.getAuthorName() != null ? news.getAuthorName() : "未知"));
        System.out.println("时间: " + (news.getDate() != null ? news.getDate() : "未知"));
        System.out.println("分类: " + (news.getCategory() != null ? news.getCategory() : "未知"));
        System.out.println("链接: " + news.getUrl());
        if (news.getThumbnailPicS() != null && !news.getThumbnailPicS().isEmpty()) {
            System.out.println("图片: " + news.getThumbnailPicS());
        }
        System.out.println("是否有内容: " + ("1".equals(news.getIsContent()) ? "是" : "否"));
        System.out.println("新闻ID: " + news.getUniquekey());
        System.out.println("================================");
    }
}