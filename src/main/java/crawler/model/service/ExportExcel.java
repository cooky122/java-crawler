package crawler.model.service;

import java.io.FileOutputStream;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import crawler.model.dto.ProfileInfo;
import java.io.IOException;
import java.util.List;

/**
 * 크롤링한 프로필 데이터를 엑셀 파일로 내보내는 기능을 담당하는 클래스입니다.
 * <p>
 * Apache POI 라이브러리를 사용하여 데이터를 Sheet와 Row로 구성하고,
 * 이를 파일 시스템에 저장합니다.
 */
public class ExportExcel {

    /**
     * 수집된 프로필 정보 목록을 엑셀 파일로 변환하여 저장합니다.
     * <p>
     * 워크북 내에 "CrawlingData_[키워드]" 형식의 시트를 생성하고,
     * 헤더(아이디, 팔로워 수, 설명)와 각 프로필 데이터를 순차적으로 기록합니다.
     * 모든 데이터 기록 후에는 열 너비를 내용에 맞게 자동 조정합니다.
     *
     * @param profileInfos 엑셀로 저장할 {@link ProfileInfo} 객체 리스트.
     * @param keyword 크롤링에 사용된 검색 키워드 (시트 이름 생성에 사용됨).
     * @throws IOException 파일 생성 또는 데이터 쓰기 작업 중 입출력 오류가 발생할 경우.
     */
    public void exportProfilesToExcel(List<ProfileInfo> profileInfos, String keyword) throws IOException {

        try (Workbook workbook = new XSSFWorkbook()) {
            Sheet sheet = workbook.createSheet("CrawlingData_" + keyword);

            Row headerRow = sheet.createRow(0);
            String[] headers = {"아이디", "팔로워 수", "설명"};

            for (int i = 0; i < headers.length; i++) {
                Cell cell = headerRow.createCell(i);
                cell.setCellValue(headers[i]);
            }

            int rowNum = 1;
            for (ProfileInfo profile : profileInfos) {
                Row row = sheet.createRow(rowNum++);

                row.createCell(0).setCellValue(profile.username());
                row.createCell(1).setCellValue(profile.followers());
                row.createCell(2).setCellValue(profile.biography());
            }

            for (int i = 0; i < headers.length; i++) {
                sheet.autoSizeColumn(i);
            }

            try (FileOutputStream fileOut = new FileOutputStream("crawlingData")) {
                workbook.write(fileOut);
            }
        }
    }
}
