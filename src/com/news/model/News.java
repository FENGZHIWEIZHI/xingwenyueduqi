package com.news.model;

/**
 * 新闻实体类 - 对应接口返回的新闻数据
 */
public class News {
    private String uniquekey;      // 新闻ID
    private String title;          // 新闻标题
    private String date;           // 新闻时间
    private String category;       // 新闻分类
    private String authorName;     // 新闻来源
    private String url;            // 新闻访问链接
    private String thumbnailPicS;  // 新闻图片链接
    private String isContent;      // 是否有新闻内容

    // 构造方法
    public News() {}

    public News(String uniquekey, String title, String date, String category,
                String authorName, String url, String thumbnailPicS, String isContent) {
        this.uniquekey = uniquekey;
        this.title = title;
        this.date = date;
        this.category = category;
        this.authorName = authorName;
        this.url = url;
        this.thumbnailPicS = thumbnailPicS;
        this.isContent = isContent;
    }

    // Getter 和 Setter
    public String getUniquekey() { return uniquekey; }
    public void setUniquekey(String uniquekey) { this.uniquekey = uniquekey; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getDate() { return date; }
    public void setDate(String date) { this.date = date; }

    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }

    public String getAuthorName() { return authorName; }
    public void setAuthorName(String authorName) { this.authorName = authorName; }

    public String getUrl() { return url; }
    public void setUrl(String url) { this.url = url; }

    public String getThumbnailPicS() { return thumbnailPicS; }
    public void setThumbnailPicS(String thumbnailPicS) { this.thumbnailPicS = thumbnailPicS; }

    public String getIsContent() { return isContent; }
    public void setIsContent(String isContent) { this.isContent = isContent; }

    @Override
    public String toString() {
        return "News{" +
                "title='" + title + '\'' +
                ", date='" + date + '\'' +
                ", category='" + category + '\'' +
                ", authorName='" + authorName + '\'' +
                '}';
    }
}
