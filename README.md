# 新闻头条

基于 Java Swing 的桌面新闻阅读器，调用聚合数据头条新闻 API，支持按分类浏览。

## 功能

- 按分类浏览：推荐、国内、国际、娱乐、体育、军事、科技、财经、游戏、汽车、健康
- 卡片式列表，点击进入详情页查看原文
- SwingWorker 异步加载，主线程不阻塞

## 运行

依赖 JDK 8+ 和聚合数据 API Key。

### 1. 获取 API Key

- 注册 [聚合数据](https://www.juhe.cn/) 账号
- 申请 [头条新闻 API](https://www.juhe.cn/docs/api/id/235) 权限
- 复制 `config.example.properties` 为 `config.properties`，填入你的 Key：

```properties
api.key=YOUR_API_KEY_HERE
```

### 2. 编译与启动

```bash
# 编译
javac -cp lib/gson-2.10.1.jar -encoding UTF-8 -d out src/com/news/model/*.java src/com/news/service/*.java src/com/news/ui/*.java

# 运行（Linux / macOS）
java -cp out:lib/gson-2.10.1.jar com.news.ui.NewsSwingApp

# 运行（Windows）
java -cp out;lib/gson-2.10.1.jar com.news.ui.NewsSwingApp
```

IntelliJ IDEA 用户直接打开项目，将 `lib/gson-2.10.1.jar` 添加为依赖，运行 `NewsSwingApp.main()` 即可。

## 项目结构

```
src/com/news/
├── model/
│   ├── News.java              # 新闻实体
│   └── NewsResponse.java      # API 响应
├── service/
│   ├── NewsApiService.java    # 请求封装
│   └── ConfigLoader.java      # 配置读取
└── ui/
    ├── NewsSwingApp.java      # 主界面
    └── NewsListApp.java       # 备用入口
```

## 技术栈

Java 8+ / Swing / Gson / HttpURLConnection

## 许可

MIT
