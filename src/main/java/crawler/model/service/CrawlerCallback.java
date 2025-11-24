package crawler.model.service;

public interface CrawlerCallback {
    void onLog(String message);
    void onProgress(int progress);
}
