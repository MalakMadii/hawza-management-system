package com.example.hawza.service;

import com.example.hawza.model.Student;
import com.example.hawza.model.Teacher;
import com.example.hawza.model.User;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.List;

@Service
public class ExcelExportService {

    public byte[] exportStudentsToExcel(List<Student> students) throws IOException {
        try (Workbook workbook = new XSSFWorkbook()) {
            Sheet sheet = workbook.createSheet("الطلاب");

            // Create header row
            Row headerRow = sheet.createRow(0);
            String[] headers = {
                    "ID", "الاسم", "اسم الأب","الشهرة","الوضع العائلي", "رقم الهاتف","اسم الأم",
                    "السنة الدراسية", "المرحلة الدراسية", "جديد أو قديم", "قادم من حوزة","معمّم", "مكان الإقامة"
                    ,"محل الولادة", "تاريخ الولادة", "الجنسية", "القضاء", "مكان السجل", "رقم السجل"
            };

            for (int i = 0; i < headers.length; i++) {
                headerRow.createCell(i).setCellValue(headers[i]);
            }

            // Fill data rows
            int rowNum = 1;
            for (Student student : students) {
                Row row = sheet.createRow(rowNum++);
                row.createCell(0).setCellValue(student.getId());
                row.createCell(1).setCellValue(student.getName());
                row.createCell(2).setCellValue(student.getFatherName());
                row.createCell(3).setCellValue(student.getNickname());
                row.createCell(4).setCellValue(student.getMaritalStatus());
                row.createCell(5).setCellValue(student.getPhoneNumber());
                row.createCell(6).setCellValue(student.getMotherName());
                row.createCell(7).setCellValue(student.getLevel().getYear());
                row.createCell(8).setCellValue(student.getLevel().getName());
                row.createCell(9).setCellValue(student.getNewOrOld());
                row.createCell(10).setCellValue(student.getComingFromHawza());
                row.createCell(11).setCellValue(student.getMoammam());
                row.createCell(12).setCellValue(student.getResidence());
                row.createCell(13).setCellValue(student.getBirthPlace());
                row.createCell(14).setCellValue(student.getBirthDate());
                row.createCell(15).setCellValue(student.getNationality());
                row.createCell(16).setCellValue(student.getDistrict());
                row.createCell(17).setCellValue(student.getRegistryPlace());
                row.createCell(18).setCellValue(student.getRegistryNumber());
            }

            // Auto-size columns
            for (int i = 0; i < headers.length; i++) {
                sheet.autoSizeColumn(i);
            }

            // Write workbook to a ByteArrayOutputStream
            ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
            workbook.write(outputStream);
            return outputStream.toByteArray();
        }
    }

    public byte[] exportTeachersToExcel(List<Teacher> teachers) throws IOException {
        try (Workbook workbook = new XSSFWorkbook()) {
            Sheet sheet = workbook.createSheet("المعلمين");

            // Create header row
            Row headerRow = sheet.createRow(0);
            String[] headers = {
                    "ID", "الاسم", "اسم الأب","الشهرة","الوضع العائلي", "رقم الهاتف","اسم الأم", "جديد أو قديم", "قادم من حوزة","معمّم", "مكان الإقامة"
                    ,"محل الولادة", "تاريخ الولادة", "الجنسية", "القضاء", "مكان السجل", "رقم السجل"
            };

            for (int i = 0; i < headers.length; i++) {
                headerRow.createCell(i).setCellValue(headers[i]);
            }

            // Fill data rows
            int rowNum = 1;
            for (Teacher teacher : teachers) {
                Row row = sheet.createRow(rowNum++);
                row.createCell(0).setCellValue(teacher.getId());
                row.createCell(1).setCellValue(teacher.getName());
                row.createCell(2).setCellValue(teacher.getFatherName());
                row.createCell(3).setCellValue(teacher.getNickname());
                row.createCell(4).setCellValue(teacher.getMaritalStatus());
                row.createCell(5).setCellValue(teacher.getPhoneNumber());
                row.createCell(6).setCellValue(teacher.getMotherName());
                row.createCell(7).setCellValue(teacher.getNewOrOld());
                row.createCell(8).setCellValue(teacher.getComingFromHawza());
                row.createCell(9).setCellValue(teacher.getMoammam());
                row.createCell(10).setCellValue(teacher.getResidence());
                row.createCell(11).setCellValue(teacher.getBirthPlace());
                row.createCell(12).setCellValue(teacher.getBirthDate().toString()); // Convert LocalDate to String
                row.createCell(13).setCellValue(teacher.getNationality());
                row.createCell(14).setCellValue(teacher.getDistrict());
                row.createCell(15).setCellValue(teacher.getRegistryPlace());
                row.createCell(16).setCellValue(teacher.getRegistryNumber());
            }

            // Auto-size columns
            for (int i = 0; i < headers.length; i++) {
                sheet.autoSizeColumn(i);
            }

            // Write workbook to a ByteArrayOutputStream
            ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
            workbook.write(outputStream);
            return outputStream.toByteArray();
        }
    }
    public byte[] exportClassStudentsToExcel(List<Student> students, String className) throws IOException {

        try (Workbook workbook = new XSSFWorkbook()) {
            Sheet sheet = workbook.createSheet("طلاب الشعبة " + className);

            // Header
            String[] headers = {
                    "ID", "الاسم", "اسم الأب","الشهرة","الوضع العائلي", "رقم الهاتف","اسم الأم",
                    "السنة الدراسية", "المرحلة الدراسية", "جديد أو قديم", "قادم من حوزة","معمّم", "مكان الإقامة"
                    ,"محل الولادة", "تاريخ الولادة", "الجنسية", "القضاء", "مكان السجل", "رقم السجل"
            };

            Row headerRow = sheet.createRow(0);
            for (int i = 0; i < headers.length; i++) {
                headerRow.createCell(i).setCellValue(headers[i]);
            }

            // Data
            int rowNum = 1;
            for (Student student : students) {
                Row row = sheet.createRow(rowNum++);
                row.createCell(0).setCellValue(student.getId());
                row.createCell(1).setCellValue(student.getName());
                row.createCell(2).setCellValue(student.getFatherName());
                row.createCell(3).setCellValue(student.getNickname());
                row.createCell(4).setCellValue(student.getMaritalStatus());
                row.createCell(5).setCellValue(student.getPhoneNumber());
                row.createCell(6).setCellValue(student.getMotherName());
                row.createCell(7).setCellValue(student.getLevel().getYear());
                row.createCell(8).setCellValue(student.getLevel().getName());
                row.createCell(9).setCellValue(student.getNewOrOld());
                row.createCell(10).setCellValue(student.getComingFromHawza());
                row.createCell(11).setCellValue(student.getMoammam());
                row.createCell(12).setCellValue(student.getResidence());
                row.createCell(13).setCellValue(student.getBirthPlace());
                row.createCell(14).setCellValue(student.getBirthDate() != null ? student.getBirthDate().toString() : "");
                row.createCell(15).setCellValue(student.getNationality());
                row.createCell(16).setCellValue(student.getDistrict());
                row.createCell(17).setCellValue(student.getRegistryPlace());
                row.createCell(18).setCellValue(student.getRegistryNumber());
            }

            // Auto size columns
            for (int i = 0; i < headers.length; i++) {
                sheet.autoSizeColumn(i);
            }

            // Write to byte array
            ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
            workbook.write(outputStream);
            return outputStream.toByteArray();
        }
    }

    public byte[] exportAdminsToExcel(List<User> admins) throws IOException {
        Workbook workbook = new XSSFWorkbook();
        Sheet sheet = workbook.createSheet("Admins");

        // Header row
        Row header = sheet.createRow(0);
        header.createCell(0).setCellValue("اسم المستخدم");
        header.createCell(1).setCellValue("البريد الالكتروني");
        header.createCell(2).setCellValue("مفعّل");

        // Data rows
        int rowCount = 1;
        for (User admin : admins) {
            Row row = sheet.createRow(rowCount++);
            row.createCell(0).setCellValue(admin.getUsername());
            row.createCell(1).setCellValue(admin.getEmail());
            // عرض حالة التفعيل بالعربية
            row.createCell(2).setCellValue(admin.isEnabled() ? "نعم" : "لا");
        }

        ByteArrayOutputStream out = new ByteArrayOutputStream();
        workbook.write(out);
        workbook.close();

        return out.toByteArray();
    }



}