package crawler.model.dto;

import crawler.model.CrawlingTarget;
import java.util.Set;

public record CrawlingOption(
    String keyword,
    int targetCount,
    Set<CrawlingTarget> targets
) {
    public CrawlingOption {
        if (keyword.isEmpty()) {
            throw new IllegalArgumentException("키워드를 입력해주세요.");
        }
        if (targetCount <= 0) {
            throw new IllegalArgumentException("데이터 갯수는 1개 이상이어야 합니다.");
        }
    }
}
