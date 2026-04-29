package com.personnel.controller;

import com.personnel.entity.Person;
import com.personnel.repository.PersonRepository;
import com.personnel.service.PersonService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFCellStyle;
import org.apache.poi.xssf.usermodel.XSSFFont;
import org.apache.poi.xssf.usermodel.XSSFRow;
import org.apache.poi.xssf.usermodel.XSSFSheet;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.io.ByteArrayOutputStream;
import java.net.URLEncoder;
import java.text.SimpleDateFormat;
import java.util.Arrays;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Controller
@RequestMapping("/filter")
public class FilterController {

    @Autowired
    private PersonService personService;
    
    @Autowired
    private PersonRepository personRepository;

    @GetMapping("/index")
    @PreAuthorize("hasRole('ADMIN')")
    public String filterIndex(Model model, 
                             @RequestParam(value = "keyword", required = false) String keyword,
                             @RequestParam(value = "gender", required = false) String gender,
                             @RequestParam(value = "ageMin", required = false) Integer ageMin,
                             @RequestParam(value = "ageMax", required = false) Integer ageMax,
                             @RequestParam(value = "status", required = false) String status,
                             @RequestParam(value = "department", required = false) String department,
                             @RequestParam(value = "title", required = false) String title,
                             @RequestParam(value = "specialty", required = false) String specialty,
                             @RequestParam(value = "page", defaultValue = "0") int page) {
        Page<Person> personsPage;
        Map<String, Object> filters = new HashMap<>();
        PageRequest pageRequest = PageRequest.of(page, 50, Sort.by(Sort.Direction.ASC, "id"));
        
        // 添加所有筛选条件到map
        if (keyword != null && !keyword.isEmpty()) {
            filters.put("keyword", keyword);
        }
        if (gender != null && !gender.isEmpty()) {
            filters.put("gender", gender);
        }
        if (ageMin != null) {
            filters.put("ageMin", ageMin);
        }
        if (ageMax != null) {
            filters.put("ageMax", ageMax);
        }
        if (status != null && !status.isEmpty()) {
            filters.put("status", status);
        }
        if (department != null && !department.isEmpty()) {
            filters.put("department", department);
        }
        if (title != null && !title.isEmpty()) {
            filters.put("title", title);
        }
        if (specialty != null && !specialty.isEmpty()) {
            filters.put("specialty", specialty);
        }
        
        // 根据筛选条件获取人员列表
        if (!filters.isEmpty()) {
            // 如果有任何筛选条件（包括搜索关键词），使用筛选方法
            personsPage = personService.filterPersons(filters, pageRequest);
        } else {
            // 如果没有任何筛选条件，获取所有人员
            personsPage = personService.getAllPersons(pageRequest);
        }
        
        // 添加到模型中
        model.addAttribute("personsPage", personsPage);
        model.addAttribute("persons", personsPage.getContent());
        model.addAttribute("keyword", keyword);
        model.addAttribute("gender", gender);
        model.addAttribute("ageMin", ageMin);
        model.addAttribute("ageMax", ageMax);
        model.addAttribute("status", status);
        model.addAttribute("department", department);
        model.addAttribute("title", title);
        model.addAttribute("specialty", specialty);
        model.addAttribute("currentPage", page);
        model.addAttribute("departmentOptions", personRepository.findDistinctDepartments());
        model.addAttribute("titleOptions", personRepository.findDistinctTitles());
        model.addAttribute("specialtyOptions", personRepository.findDistinctSpecialties());
        
        return "admin/filter/index";
    }

    @GetMapping("/export")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<byte[]> exportFilteredPersons(
            @RequestParam(value = "keyword", required = false) String keyword,
            @RequestParam(value = "gender", required = false) String gender,
            @RequestParam(value = "ageMin", required = false) Integer ageMin,
            @RequestParam(value = "ageMax", required = false) Integer ageMax,
            @RequestParam(value = "status", required = false) String status,
            @RequestParam(value = "department", required = false) String department,
            @RequestParam(value = "title", required = false) String title,
            @RequestParam(value = "specialty", required = false) String specialty) throws Exception {
        // 创建Excel工作簿
        XSSFWorkbook workbook = new XSSFWorkbook();
        XSSFSheet sheet = workbook.createSheet("筛选人员信息");
        
        // 创建表头行
        XSSFRow headerRow = sheet.createRow(0);
        String[] headers = {"ID", "姓名", "性别", "年龄", "职称", "职位", "部门", "专业", "学历", "学位", "联系电话", "邮箱", "地址", "身份证号", "状态"};
        for (int i = 0; i < headers.length; i++) {
            Cell cell = headerRow.createCell(i);
            cell.setCellValue(headers[i]);
            // 设置表头样式
            XSSFCellStyle headerStyle = workbook.createCellStyle();
            XSSFFont font = workbook.createFont();
            font.setBold(true);
            headerStyle.setFont(font);
            headerStyle.setFillForegroundColor(IndexedColors.LIGHT_BLUE.getIndex());
            headerStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);
            cell.setCellStyle(headerStyle);
        }
        
        // 获取筛选后的人员数据
        List<Person> persons;
        Map<String, Object> filters = new HashMap<>();
        
        // 添加所有筛选条件到map
        if (keyword != null && !keyword.isEmpty()) {
            filters.put("keyword", keyword);
        }
        if (gender != null && !gender.isEmpty()) {
            filters.put("gender", gender);
        }
        if (ageMin != null) {
            filters.put("ageMin", ageMin);
        }
        if (ageMax != null) {
            filters.put("ageMax", ageMax);
        }
        if (status != null && !status.isEmpty()) {
            filters.put("status", status);
        }
        if (department != null && !department.isEmpty()) {
            filters.put("department", department);
        }
        if (title != null && !title.isEmpty()) {
            filters.put("title", title);
        }
        if (specialty != null && !specialty.isEmpty()) {
            filters.put("specialty", specialty);
        }
        
        // 根据筛选条件获取人员列表
        if (!filters.isEmpty()) {
            persons = personService.filterPersons(filters);
        } else {
            persons = personService.getAllPersons();
        }
        
        // 填充数据行
        for (int i = 0; i < persons.size(); i++) {
            XSSFRow dataRow = sheet.createRow(i + 1);
            Person person = persons.get(i);
            
            dataRow.createCell(0).setCellValue(person.getId());
            dataRow.createCell(1).setCellValue(person.getName());
            dataRow.createCell(2).setCellValue(person.getGender());
            if (person.getAge() != null) {
                dataRow.createCell(3).setCellValue(person.getAge());
            }
            dataRow.createCell(4).setCellValue(person.getTitle());
            dataRow.createCell(5).setCellValue(person.getPosition());
            dataRow.createCell(6).setCellValue(person.getDepartment());
            dataRow.createCell(7).setCellValue(person.getSpecialty());
            dataRow.createCell(8).setCellValue(person.getEducation());
            dataRow.createCell(9).setCellValue(person.getDegree());
            dataRow.createCell(10).setCellValue(person.getPhone());
            dataRow.createCell(11).setCellValue(person.getEmail());
            dataRow.createCell(12).setCellValue(person.getAddress());
            dataRow.createCell(13).setCellValue(person.getIdCard());
            dataRow.createCell(14).setCellValue(person.getStatus());
        }
        
        // 自动调整列宽
        for (int i = 0; i < headers.length; i++) {
            sheet.autoSizeColumn(i);
        }
        
        // 将工作簿写入字节数组
        ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
        workbook.write(outputStream);
        workbook.close();
        
        // 设置响应头
        HttpHeaders httpHeaders = new HttpHeaders();
        httpHeaders.setContentType(MediaType.APPLICATION_OCTET_STREAM);
        String fileName = "筛选人员信息_" + new SimpleDateFormat("yyyyMMdd_HHmmss").format(new Date()) + ".xlsx";
        httpHeaders.setContentDispositionFormData("attachment", URLEncoder.encode(fileName, "UTF-8"));
        
        // 返回响应
        return ResponseEntity.ok()
                .headers(httpHeaders)
                .contentType(MediaType.APPLICATION_OCTET_STREAM)
                .body(outputStream.toByteArray());
    }
    
    @GetMapping("/export-selected")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<byte[]> exportSelectedPersons(@RequestParam String ids) throws Exception {
        // 创建Excel工作簿
        XSSFWorkbook workbook = new XSSFWorkbook();
        XSSFSheet sheet = workbook.createSheet("勾选人员信息");
        
        // 创建表头行
        XSSFRow headerRow = sheet.createRow(0);
        String[] headers = {"ID", "姓名", "性别", "年龄", "职称", "职位", "部门", "专业", "学历", "学位", "联系电话", "邮箱", "地址", "身份证号", "状态"};
        for (int i = 0; i < headers.length; i++) {
            Cell cell = headerRow.createCell(i);
            cell.setCellValue(headers[i]);
            // 设置表头样式
            XSSFCellStyle headerStyle = workbook.createCellStyle();
            XSSFFont font = workbook.createFont();
            font.setBold(true);
            headerStyle.setFont(font);
            headerStyle.setFillForegroundColor(IndexedColors.LIGHT_BLUE.getIndex());
            headerStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);
            cell.setCellStyle(headerStyle);
        }
        
        // 获取勾选的人员数据
        List<Long> personIds = Arrays.stream(ids.split(",")).map(Long::parseLong).collect(Collectors.toList());
        List<Person> persons = personService.extractSpecifiedPersons(personIds);
        
        // 填充数据行
        for (int i = 0; i < persons.size(); i++) {
            XSSFRow dataRow = sheet.createRow(i + 1);
            Person person = persons.get(i);
            
            dataRow.createCell(0).setCellValue(person.getId());
            dataRow.createCell(1).setCellValue(person.getName());
            dataRow.createCell(2).setCellValue(person.getGender());
            if (person.getAge() != null) {
                dataRow.createCell(3).setCellValue(person.getAge());
            }
            dataRow.createCell(4).setCellValue(person.getTitle());
            dataRow.createCell(5).setCellValue(person.getPosition());
            dataRow.createCell(6).setCellValue(person.getDepartment());
            dataRow.createCell(7).setCellValue(person.getSpecialty());
            dataRow.createCell(8).setCellValue(person.getEducation());
            dataRow.createCell(9).setCellValue(person.getDegree());
            dataRow.createCell(10).setCellValue(person.getPhone());
            dataRow.createCell(11).setCellValue(person.getEmail());
            dataRow.createCell(12).setCellValue(person.getAddress());
            dataRow.createCell(13).setCellValue(person.getIdCard());
            dataRow.createCell(14).setCellValue(person.getStatus());
        }
        
        // 自动调整列宽
        for (int i = 0; i < headers.length; i++) {
            sheet.autoSizeColumn(i);
        }
        
        // 将工作簿写入字节数组
        ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
        workbook.write(outputStream);
        workbook.close();
        
        // 设置响应头
        HttpHeaders httpHeaders = new HttpHeaders();
        httpHeaders.setContentType(MediaType.APPLICATION_OCTET_STREAM);
        String fileName = "勾选人员信息_" + new SimpleDateFormat("yyyyMMdd_HHmmss").format(new Date()) + ".xlsx";
        httpHeaders.setContentDispositionFormData("attachment", URLEncoder.encode(fileName, "UTF-8"));
        
        // 返回响应
        return ResponseEntity.ok()
                .headers(httpHeaders)
                .contentType(MediaType.APPLICATION_OCTET_STREAM)
                .body(outputStream.toByteArray());
    }
    
    @GetMapping("/extract")
    @PreAuthorize("hasRole('ADMIN')")
    public String extractPersons(Model model,
                                 @RequestParam(value = "count", required = true) Integer count,
                                 @RequestParam(value = "keyword", required = false) String keyword,
                                 @RequestParam(value = "gender", required = false) String gender,
                                 @RequestParam(value = "ageMin", required = false) Integer ageMin,
                                 @RequestParam(value = "ageMax", required = false) Integer ageMax,
                                 @RequestParam(value = "status", required = false) String status,
                                 @RequestParam(value = "department", required = false) String department,
                                 @RequestParam(value = "title", required = false) String title,
                                 @RequestParam(value = "specialty", required = false) String specialty) {
        // 构建筛选条件
        Map<String, Object> filters = new HashMap<>();
        if (keyword != null && !keyword.isEmpty()) {
            filters.put("keyword", keyword);
        }
        if (gender != null && !gender.isEmpty()) {
            filters.put("gender", gender);
        }
        if (ageMin != null) {
            filters.put("ageMin", ageMin);
        }
        if (ageMax != null) {
            filters.put("ageMax", ageMax);
        }
        if (status != null && !status.isEmpty()) {
            filters.put("status", status);
        }
        if (department != null && !department.isEmpty()) {
            filters.put("department", department);
        }
        if (title != null && !title.isEmpty()) {
            filters.put("title", title);
        }
        if (specialty != null && !specialty.isEmpty()) {
            filters.put("specialty", specialty);
        }
        
        // 根据筛选条件抽取人员
        List<Person> extractedPersons = personService.extractFilteredRandomPersons(filters, count);
        
        // 添加到模型中
        model.addAttribute("extractedPersons", extractedPersons);
        model.addAttribute("count", count);
        model.addAttribute("keyword", keyword);
        model.addAttribute("gender", gender);
        model.addAttribute("ageMin", ageMin);
        model.addAttribute("ageMax", ageMax);
        model.addAttribute("status", status);
        model.addAttribute("department", department);
        model.addAttribute("title", title);
        model.addAttribute("specialty", specialty);
        
        return "admin/filter/extract-result";
    }
}