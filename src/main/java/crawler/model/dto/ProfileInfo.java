package crawler.model.dto;

/**
 * 크롤링한 프로필 정보를 저장하는 record 객체입니다.
 * <p>
 * @param username 사용자 아이디.
 * @param followers 팔로워 수.
 * @param biography 사용자 설명.
 */
public record ProfileInfo(
        String username,
        String followers,
        String biography
){}