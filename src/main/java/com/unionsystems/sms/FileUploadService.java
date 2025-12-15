package com.unionsystems.sms;

import com.unionsystems.sms.student.StudentDto;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;

@Service
public class FileUploadService {

    public List<StudentDto> parseCSV(MultipartFile file) throws IOException {
        List<StudentDto> students = new ArrayList<>();

        try (BufferedReader reader = new BufferedReader(new InputStreamReader(file.getInputStream()))) {
            String line;
            boolean isFirstLine = true;

            while ((line = reader.readLine()) != null) {
                // Skip header row
                if (isFirstLine) {
                    isFirstLine = false;
                    continue;
                }

                String[] data = line.split(",");

                if (data.length >= 4) {
                    StudentDto student = new StudentDto(
                            data[0].trim(),  // firstName
                            data[1].trim(),  // lastName
                            data[2].trim(),  // email
                            data[3].trim(),  // matNumber
                            new HashSet<>()  // courseIds (empty for now)
                    );
                    students.add(student);
                }
            }
        }

        return students;
    }

    public List<StudentDto> parseExcel(MultipartFile file) throws IOException {
        List<StudentDto> students = new ArrayList<>();

        try (Workbook workbook = new XSSFWorkbook(file.getInputStream())) {
            Sheet sheet = workbook.getSheetAt(0);

            // Skip header row (row 0)
            for (int i = 1; i <= sheet.getLastRowNum(); i++) {
                Row row = sheet.getRow(i);

                if (row != null) {
                    String firstName = getCellValueAsString(row.getCell(0));
                    String lastName = getCellValueAsString(row.getCell(1));
                    String email = getCellValueAsString(row.getCell(2));
                    String matNumber = getCellValueAsString(row.getCell(3));

                    if (!firstName.isEmpty() && !lastName.isEmpty()) {
                        StudentDto student = new StudentDto(
                                firstName,
                                lastName,
                                email,
                                matNumber,
                                new HashSet<>()
                        );
                        students.add(student);
                    }
                }
            }
        }

        return students;
    }

    private String getCellValueAsString(Cell cell) {
        if (cell == null) {
            return "";
        }

        switch (cell.getCellType()) {
            case STRING:
                return cell.getStringCellValue().trim();
            case NUMERIC:
                return String.valueOf((int) cell.getNumericCellValue());
            case BOOLEAN:
                return String.valueOf(cell.getBooleanCellValue());
            default:
                return "";
        }
    }
}