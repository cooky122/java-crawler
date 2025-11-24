package crawler.model.dto;

public record LoginInfo(String id, String password) {
    public LoginInfo {
        if(id.isEmpty() || password.isEmpty()) {
            throw new IllegalArgumentException("아이디 또는 비밀번호를 입력해주세요.");
        }
    }
}
