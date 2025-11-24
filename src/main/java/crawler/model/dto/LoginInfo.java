package crawler.model.dto;

/**
 * 사용자 아이디와 비밀번호를 저장하는 record 객체입니다.
 * <p>
 * @param id 사용자 아이디 (빈 문자열일 수 없음).
 * @param password 사용자 비밀번호 (빈 문자열일 수 없음).
 */
public record LoginInfo(String id, String password) {

    /**
     * 입력된 아이디, 비밀번호의 유효성을 검증합니다.
     *
     * @throws IllegalArgumentException 아이디 또는 비밀번호 값이 비어있는 경우.
     */
    public LoginInfo {
        if(id.isEmpty() || password.isEmpty()) {
            throw new IllegalArgumentException("아이디 또는 비밀번호를 입력해주세요.");
        }
    }
}
