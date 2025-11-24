package crawler.model.dto;

import crawler.model.CrawlingTarget;
import java.util.Set;

/**
 * 크롤링 옵션을 저장하는 record 객체입니다.
 * <p>
 * 검색 키워드, 수집 데이터 갯수, 크롤링 대상을 포함합니다.
 * @param keyword 검색 키워드 (빈 문자열일 수 없음).
 * @param dataCount 수집할 데이터 개수 (1 이상이어야 함).
 * @param targets 크롤링을 수행할 대상 목록 ({@link Set}으로 중복 방지).
 */
public record CrawlingOption(
    String keyword,
    int dataCount,
    Set<CrawlingTarget> targets
) {
    /**
     * 입력된 값의 유효성을 검증합니다.
     *
     * @throws IllegalArgumentException 키워드가 비어 있거나, 데이터 개수가 0 이하인 경우.
     */
    public CrawlingOption {
        if (keyword.isEmpty()) {
            throw new IllegalArgumentException("키워드를 입력해주세요.");
        }
        if (dataCount <= 0) {
            throw new IllegalArgumentException("데이터 갯수는 1개 이상이어야 합니다.");
        }
    }
}
