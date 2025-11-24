package crawler.model.service;

/**
 * 크롤링 진행상황 또는 에러 발생 시 호출되는 콜백 인터페이스 객체입니다.
 * <p>
 * 크롤러는 로직 수행 중 주요 이벤트가 발생할 때 이 인터페이스의 메소드를 호출해 로그를 외부로 전달합니다.
 */
public interface CrawlerCallback {

    /**
     * 로그 메시지가 발생했을 때 호출됩니다.
     *
     * @param message 발생한 로그 메시지 또는 에러 내용.
     */
    void onLog(String message);
}
