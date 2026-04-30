package com.news.model;

import java.util.List;

/**
 * 新闻接口响应结果包装类
 */
public class NewsResponse {
    private String reason;
    private int errorCode;
    private Result result;

    public String getReason() { return reason; }
    public void setReason(String reason) { this.reason = reason; }

    public int getErrorCode() { return errorCode; }
    public void setErrorCode(int errorCode) { this.errorCode = errorCode; }

    public Result getResult() { return result; }
    public void setResult(Result result) { this.result = result; }

    public static class Result {
        private String stat;
        private int page;
        private int pageSize;
        private List<News> data;

        public String getStat() { return stat; }
        public void setStat(String stat) { this.stat = stat; }

        public int getPage() { return page; }
        public void setPage(int page) { this.page = page; }

        public int getPageSize() { return pageSize; }
        public void setPageSize(int pageSize) { this.pageSize = pageSize; }

        public List<News> getData() { return data; }
        public void setData(List<News> data) { this.data = data; }
    }
}
