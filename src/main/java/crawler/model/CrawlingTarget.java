package crawler.model;

/**
 * 크롤링 데이터 종류를 정리한 Enum 객체입니다.
 * <p>
 * 이 Enum은 크롤러가 대상 프로필 페이지에서 구체적으로 어떤 정보(팔로워 수, 자기소개 등)를
 * 추출해야 하는지 식별하는 데 사용됩니다.
 */
public enum CrawlingTarget {
    /** 사용자의 팔로워 수. */
    FOLLOWER_NUM,

    /** 사용자 설명. */
    BIOGRAPHY;
}
