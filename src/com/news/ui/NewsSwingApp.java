package com.news.ui;

import com.news.model.News;
import com.news.service.ConfigLoader;
import com.news.service.NewsApiService;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.MatteBorder;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.io.IOException;
import java.util.List;

/**
 * 新闻头条列表 - Swing 桌面版
 */
public class NewsSwingApp {

    private static final String API_KEY = ConfigLoader.get("api.key", "");
    private static final NewsApiService newsService = new NewsApiService(API_KEY);

    private JFrame frame;
    private JPanel newsListPanel;
    private JLabel statusLabel;
    private JScrollPane scrollPane;
    private CategoryButton activeCategoryBtn;

    private static final String[] TYPE_NAMES = {
            "推荐", "国内", "国际", "娱乐", "体育",
            "军事", "科技", "财经", "游戏", "汽车", "健康"
    };
    private static final String[] TYPE_VALUES = {
            "top", "guonei", "guoji", "yule", "tiyu",
            "junshi", "keji", "caijing", "youxi", "qiche", "jiankang"
    };

    // ================= 颜色常量 =================

    private static final Color BG_COLOR = new Color(0xF5, 0xF5, 0xF5);
    private static final Color CARD_COLOR = Color.WHITE;
    private static final Color TITLE_COLOR = new Color(0x33, 0x33, 0x33);
    private static final Color SOURCE_COLOR = new Color(0x99, 0x99, 0x99);
    private static final Color TAG_COLOR = new Color(0xE8, 0xF5, 0xE9);
    private static final Color TAG_TEXT_COLOR = new Color(0x2E, 0x7D, 0x32);
    private static final Color ACCENT_COLOR = new Color(0x21, 0x96, 0xF3);
    private static final Color STATUS_BAR_COLOR = new Color(0x33, 0x33, 0x33);
    private static final Color BTN_NORMAL_BG = new Color(0xF0, 0xF0, 0xF0);
    private static final Color BTN_NORMAL_TEXT = new Color(0x66, 0x66, 0x66);
    private static final Color BTN_ACTIVE_BG = ACCENT_COLOR;
    private static final Color BTN_ACTIVE_TEXT = Color.WHITE;

    // ================= 启动入口 =================

    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {}
        SwingUtilities.invokeLater(() -> new NewsSwingApp().createAndShowGUI());
    }

    private void createAndShowGUI() {
        frame = new JFrame("新闻头条");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setSize(820, 720);
        frame.setMinimumSize(new Dimension(640, 500));
        frame.setLocationRelativeTo(null);

        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.setBackground(BG_COLOR);

        // 顶部
        mainPanel.add(createTopBar(), BorderLayout.NORTH);

        // 中间新闻列表
        newsListPanel = new JPanel();
        newsListPanel.setLayout(new BoxLayout(newsListPanel, BoxLayout.Y_AXIS));
        newsListPanel.setBackground(BG_COLOR);
        scrollPane = new JScrollPane(newsListPanel);
        scrollPane.setBorder(null);
        scrollPane.getVerticalScrollBar().setUnitIncrement(16);
        scrollPane.getViewport().setBackground(BG_COLOR);
        mainPanel.add(scrollPane, BorderLayout.CENTER);

        // 底部状态栏
        statusLabel = new JLabel("就绪");
        statusLabel.setOpaque(true);
        statusLabel.setBackground(STATUS_BAR_COLOR);
        statusLabel.setForeground(Color.WHITE);
        statusLabel.setFont(new Font("微软雅黑", Font.PLAIN, 12));
        statusLabel.setBorder(new EmptyBorder(6, 12, 6, 12));
        mainPanel.add(statusLabel, BorderLayout.SOUTH);

        frame.setContentPane(mainPanel);
        frame.setVisible(true);

        // 首次加载
        loadNews(TYPE_VALUES[0]);
    }

    // ====================== 顶部 ======================

    private JPanel createTopBar() {
        JPanel topBar = new JPanel(new BorderLayout());
        topBar.setBackground(Color.WHITE);

        // 第一行：标题+刷新
        JPanel titleRow = new JPanel(new BorderLayout());
        titleRow.setBackground(Color.WHITE);
        titleRow.setBorder(new EmptyBorder(14, 18, 6, 18));

        JLabel titleLabel = new JLabel("新闻头条");
        titleLabel.setFont(new Font("微软雅黑", Font.BOLD, 22));
        titleLabel.setForeground(ACCENT_COLOR);

        JButton refreshBtn = new JButton("刷新");
        refreshBtn.setFont(new Font("微软雅黑", Font.PLAIN, 13));
        refreshBtn.setBackground(ACCENT_COLOR);
        refreshBtn.setForeground(Color.WHITE);
        refreshBtn.setFocusPainted(false);
        refreshBtn.setBorderPainted(false);
        refreshBtn.setOpaque(true);
        refreshBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        refreshBtn.addActionListener(e -> {
            if (activeCategoryBtn != null) loadNews(activeCategoryBtn.typeValue);
        });

        titleRow.add(titleLabel, BorderLayout.WEST);
        titleRow.add(refreshBtn, BorderLayout.EAST);

        // 第二行：横排分类按钮
        JPanel categoryBtnPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        categoryBtnPanel.setBackground(Color.WHITE);
        categoryBtnPanel.setBorder(new EmptyBorder(0, 16, 12, 16));

        for (int i = 0; i < TYPE_NAMES.length; i++) {
            CategoryButton btn = new CategoryButton(TYPE_NAMES[i], TYPE_VALUES[i]);
            if (i == 0) { btn.setActive(true); activeCategoryBtn = btn; }
            categoryBtnPanel.add(btn);
        }

        topBar.add(titleRow, BorderLayout.NORTH);
        topBar.add(categoryBtnPanel, BorderLayout.SOUTH);
        topBar.setBorder(new MatteBorder(0, 0, 1, 0, new Color(0xE0, 0xE0, 0xE0)));
        return topBar;
    }

    // ====================== 分类按钮 ======================

    private class CategoryButton extends JLabel {
        final String typeValue;
        private boolean active;

        CategoryButton(String text, String typeValue) {
            super(text);
            this.typeValue = typeValue;
            setFont(new Font("微软雅黑", Font.PLAIN, 13));
            setOpaque(true);
            setHorizontalAlignment(SwingConstants.CENTER);
            setPreferredSize(new Dimension(64, 30));
            setCursor(new Cursor(Cursor.HAND_CURSOR));
            updateAppearance();

            addMouseListener(new MouseAdapter() {
                public void mouseClicked(MouseEvent e) {
                    if (!active) {
                        if (activeCategoryBtn != null) activeCategoryBtn.setActive(false);
                        setActive(true);
                        activeCategoryBtn = CategoryButton.this;
                        loadNews(typeValue);
                    }
                }
                public void mouseEntered(MouseEvent e) {
                    if (!active) setBackground(new Color(0xE3, 0xF2, 0xFD));
                }
                public void mouseExited(MouseEvent e) {
                    if (!active) setBackground(BTN_NORMAL_BG);
                }
            });
        }

        void setActive(boolean a) { this.active = a; updateAppearance(); }

        private void updateAppearance() {
            if (active) {
                setBackground(BTN_ACTIVE_BG);
                setForeground(BTN_ACTIVE_TEXT);
                setFont(getFont().deriveFont(Font.BOLD));
            } else {
                setBackground(BTN_NORMAL_BG);
                setForeground(BTN_NORMAL_TEXT);
                setFont(getFont().deriveFont(Font.PLAIN));
            }
        }
    }

    // ====================== 加载新闻 ======================

    private void loadNews(String type) {
        statusLabel.setText(" 正在加载新闻...");

        new SwingWorker<List<News>, Void>() {
            protected List<News> doInBackground() {
                return newsService.fetchNewsByType(type);
            }
            protected void done() {
                try {
                    List<News> list = get();
                    if (list == null || list.isEmpty()) {
                        statusLabel.setText(" 暂未获取到新闻数据");
                        showEmptyTip();
                    } else {
                        statusLabel.setText(" 共 " + list.size() + " 条新闻");
                        displayNewsCards(list);
                    }
                } catch (Exception e) {
                    statusLabel.setText(" 加载失败");
                    showEmptyTip();
                }
            }
        }.execute();
    }

    private void showEmptyTip() {
        newsListPanel.removeAll();
        JLabel tip = new JLabel("暂无新闻数据，请检查网络或稍后重试");
        tip.setFont(new Font("微软雅黑", Font.PLAIN, 16));
        tip.setForeground(new Color(0x99, 0x99, 0x99));
        tip.setHorizontalAlignment(SwingConstants.CENTER);
        tip.setBorder(new EmptyBorder(80, 0, 0, 0));
        newsListPanel.setLayout(new BorderLayout());
        newsListPanel.add(tip, BorderLayout.NORTH);
        newsListPanel.revalidate();
        newsListPanel.repaint();
    }

    private void displayNewsCards(List<News> newsList) {
        newsListPanel.removeAll();
        newsListPanel.setLayout(new BoxLayout(newsListPanel, BoxLayout.Y_AXIS));
        newsListPanel.add(Box.createVerticalStrut(8));
        for (int i = 0; i < newsList.size(); i++) {
            newsListPanel.add(createNewsCard(newsList.get(i), i + 1));
            newsListPanel.add(Box.createVerticalStrut(8));
        }
        newsListPanel.add(Box.createVerticalStrut(8));
        newsListPanel.revalidate();
        newsListPanel.repaint();
        SwingUtilities.invokeLater(() -> scrollPane.getVerticalScrollBar().setValue(0));
    }

    // ====================== 新闻卡片 ======================

    private JPanel createNewsCard(News news, int index) {
        JPanel card = new JPanel(new BorderLayout(0, 0));
        card.setBackground(CARD_COLOR);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(0xE8, 0xE8, 0xE8)),
                new EmptyBorder(14, 16, 14, 16)));
        card.setCursor(new Cursor(Cursor.HAND_CURSOR));
        card.setMaximumSize(new Dimension(Integer.MAX_VALUE, 110));

        // 左侧序号
        JPanel leftPanel = new JPanel(new BorderLayout());
        leftPanel.setBackground(CARD_COLOR);
        leftPanel.setPreferredSize(new Dimension(60, 70));
        JLabel indexLabel = new JLabel(String.valueOf(index), SwingConstants.CENTER);
        indexLabel.setFont(new Font("Arial", Font.BOLD, 26));
        indexLabel.setForeground(ACCENT_COLOR);
        leftPanel.add(indexLabel, BorderLayout.CENTER);
        card.add(leftPanel, BorderLayout.WEST);

        // 中间文字
        JPanel textPanel = new JPanel(new BorderLayout(0, 8));
        textPanel.setBackground(CARD_COLOR);
        JLabel titleLabel = new JLabel("<html><b>" + news.getTitle() + "</b></html>");
        titleLabel.setFont(new Font("微软雅黑", Font.PLAIN, 15));
        titleLabel.setForeground(TITLE_COLOR);

        JPanel infoPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        infoPanel.setBackground(CARD_COLOR);
        String cat = news.getCategory() != null && !news.getCategory().isEmpty() ? news.getCategory() : "综合";
        JLabel tagLabel = new JLabel(cat);
        tagLabel.setFont(new Font("微软雅黑", Font.PLAIN, 11));
        tagLabel.setForeground(TAG_TEXT_COLOR);
        tagLabel.setBackground(TAG_COLOR);
        tagLabel.setOpaque(true);
        tagLabel.setBorder(BorderFactory.createEmptyBorder(2, 8, 2, 8));
        JLabel srcLabel = new JLabel(news.getAuthorName() != null ? news.getAuthorName() : "未知来源");
        srcLabel.setFont(new Font("微软雅黑", Font.PLAIN, 12));
        srcLabel.setForeground(SOURCE_COLOR);
        JLabel dateLabel = new JLabel(news.getDate() != null ? news.getDate() : "");
        dateLabel.setFont(new Font("微软雅黑", Font.PLAIN, 12));
        dateLabel.setForeground(SOURCE_COLOR);
        infoPanel.add(tagLabel); infoPanel.add(srcLabel); infoPanel.add(dateLabel);

        textPanel.add(titleLabel, BorderLayout.CENTER);
        textPanel.add(infoPanel, BorderLayout.SOUTH);
        card.add(textPanel, BorderLayout.CENTER);

        // 右侧箭头
        JPanel rightPanel = new JPanel(new BorderLayout());
        rightPanel.setBackground(CARD_COLOR);
        rightPanel.setPreferredSize(new Dimension(30, 50));
        JLabel arrowLabel = new JLabel("›", SwingConstants.CENTER);
        arrowLabel.setFont(new Font("Arial", Font.PLAIN, 22));
        arrowLabel.setForeground(new Color(0xCC, 0xCC, 0xCC));
        rightPanel.add(arrowLabel, BorderLayout.CENTER);
        card.add(rightPanel, BorderLayout.EAST);

        // 点击 → 打开 Swing 内置浏览器窗口加载网页
        card.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent e) { openNewsBrowser(news); }
            public void mouseEntered(MouseEvent e) {
                Color hover = new Color(0xFA, 0xFA, 0xFA);
                card.setBackground(hover); leftPanel.setBackground(hover);
                textPanel.setBackground(hover); infoPanel.setBackground(hover);
                rightPanel.setBackground(hover);
            }
            public void mouseExited(MouseEvent e) {
                card.setBackground(CARD_COLOR); leftPanel.setBackground(CARD_COLOR);
                textPanel.setBackground(CARD_COLOR); infoPanel.setBackground(CARD_COLOR);
                rightPanel.setBackground(CARD_COLOR);
            }
        });
        return card;
    }

    // ====================== Swing 内置浏览器窗口 ======================

    private void openNewsBrowser(News news) {
        String url = news.getUrl();
        if (url == null || url.isEmpty()) {
            JOptionPane.showMessageDialog(frame, "该新闻没有链接地址", "提示", JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        JFrame browserFrame = new JFrame(truncate(news.getTitle(), 30));
        browserFrame.setSize(1000, 700);
        browserFrame.setLocationRelativeTo(frame);
        browserFrame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        // 顶部信息栏
        JPanel infoBar = new JPanel(new BorderLayout());
        infoBar.setBackground(Color.WHITE);
        infoBar.setBorder(BorderFactory.createCompoundBorder(
                new MatteBorder(0, 0, 1, 0, new Color(0xE0, 0xE0, 0xE0)),
                new EmptyBorder(12, 16, 12, 16)));

        JLabel browserTitle = new JLabel(news.getTitle());
        browserTitle.setFont(new Font("微软雅黑", Font.BOLD, 16));
        browserTitle.setForeground(TITLE_COLOR);

        JPanel metaPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 4));
        metaPanel.setBackground(Color.WHITE);
        JLabel srcLbl = new JLabel("来源: " + (news.getAuthorName() != null ? news.getAuthorName() : "未知"));
        srcLbl.setFont(new Font("微软雅黑", Font.PLAIN, 12));
        srcLbl.setForeground(SOURCE_COLOR);
        JLabel dateLbl = new JLabel("时间: " + (news.getDate() != null ? news.getDate() : "未知"));
        dateLbl.setFont(new Font("微软雅黑", Font.PLAIN, 12));
        dateLbl.setForeground(SOURCE_COLOR);
        JLabel urlLbl = new JLabel("链接: " + url);
        urlLbl.setFont(new Font("微软雅黑", Font.PLAIN, 11));
        urlLbl.setForeground(new Color(0xAA, 0xAA, 0xAA));
        metaPanel.add(srcLbl); metaPanel.add(dateLbl); metaPanel.add(urlLbl);

        infoBar.add(browserTitle, BorderLayout.NORTH);
        infoBar.add(metaPanel, BorderLayout.SOUTH);

        // 网页内容区域
        JEditorPane editorPane = new JEditorPane();
        editorPane.setEditable(false);
        editorPane.setContentType("text/html");
        JScrollPane contentScroll = new JScrollPane(editorPane);
        contentScroll.getVerticalScrollBar().setUnitIncrement(16);

        // 加载提示
        JLabel loadingLabel = new JLabel("正在加载页面，请稍候...");
        loadingLabel.setFont(new Font("微软雅黑", Font.PLAIN, 16));
        loadingLabel.setForeground(new Color(0x99, 0x99, 0x99));
        loadingLabel.setHorizontalAlignment(SwingConstants.CENTER);

        JPanel centerWrapper = new JPanel(new BorderLayout());
        centerWrapper.setBackground(Color.WHITE);
        centerWrapper.add(loadingLabel, BorderLayout.CENTER);

        // 底部栏
        JPanel bottomBar = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 8));
        bottomBar.setBackground(new Color(0xF5, 0xF5, 0xF5));
        bottomBar.setBorder(new MatteBorder(1, 0, 0, 0, new Color(0xE0, 0xE0, 0xE0)));
        JButton closeBtn = new JButton("关闭");
        closeBtn.setFont(new Font("微软雅黑", Font.PLAIN, 13));
        closeBtn.addActionListener(e -> browserFrame.dispose());
        bottomBar.add(closeBtn);

        JPanel mainView = new JPanel(new BorderLayout());
        mainView.setBackground(Color.WHITE);
        mainView.add(infoBar, BorderLayout.NORTH);
        mainView.add(centerWrapper, BorderLayout.CENTER);
        mainView.add(bottomBar, BorderLayout.SOUTH);

        browserFrame.setContentPane(mainView);
        browserFrame.setVisible(true);

        // 后台加载网页
        new SwingWorker<Void, Void>() {
            protected Void doInBackground() {
                try {
                    editorPane.setPage(url);
                } catch (IOException e) {
                    String fallback = "<html><body style='padding:40px;font-family:微软雅黑,sans-serif;'>"
                            + "<h2 style='color:#666;'>此页面无法在应用内渲染</h2>"
                            + "<p style='color:#999;'>原因：" + e.getMessage() + "</p>"
                            + "<p style='color:#999;'>JEditorPane 仅支持简单 HTML，现代复杂网页需要完整浏览器引擎。</p>"
                            + "<hr>"
                            + "<p><b>新闻链接：</b><br>"
                            + "<a href='" + url + "' style='color:#2196F3;'>" + url + "</a></p>"
                            + "</body></html>";
                    editorPane.setText(fallback);
                }
                return null;
            }
            protected void done() {
                centerWrapper.removeAll();
                centerWrapper.add(contentScroll, BorderLayout.CENTER);
                centerWrapper.revalidate();
                centerWrapper.repaint();
            }
        }.execute();
    }

    private String truncate(String s, int max) {
        if (s == null) return "无标题";
        return s.length() <= max ? s : s.substring(0, max) + "...";
    }
}