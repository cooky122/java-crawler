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

public class ExportExcel {
    public void exportProfilesToExcel(List<ProfileInfo> profileInfos, String filePath, String keyword) throws IOException {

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

            if (filePath.isEmpty()) {
                filePath = "crawlingData";
            }
            try (FileOutputStream fileOut = new FileOutputStream(filePath)) {
                workbook.write(fileOut);
            }
        }
    }
}
