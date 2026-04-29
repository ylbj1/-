package com.personnel.controller;

import com.personnel.entity.Person;
import com.personnel.entity.User;
import com.personnel.entity.Category;
import com.personnel.repository.CategoryRepository;
import com.personnel.service.PersonService;
import com.personnel.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.http.*;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.*;

import java.io.ByteArrayOutputStream;
import java.net.URLEncoder;
import java.text.SimpleDateFormat;
import java.util.Arrays;
import java.util.Date;
import java.util.stream.Collectors;

import java.util.List;
import java.util.Map;

@Controller
@RequestMapping("/person")
public class PersonController {

    @Autowired
    private PersonService personService;

    @Autowired
    private UserService userService;

    @Autowired
    private CategoryRepository categoryRepository;

    @GetMapping("/list")
    @PreAuthorize("hasRole('ADMIN')")
    public String listPersons(Model model, @RequestParam(required = false) String keyword, 
                             @PageableDefault(size = 10) Pageable pageable) {
        Page<Person> personsPage;
        if (keyword != null && !keyword.isEmpty()) {
            personsPage = personService.searchPersons(keyword, pageable);
        } else {
            personsPage = personService.getAllPersons(pageable);
        }
        model.addAttribute("personsPage", personsPage);
        model.addAttribute("persons", personsPage.getContent());
        model.addAttribute("keyword", keyword);
        return "admin/person/list";
    }

    @GetMapping("/add")
    @PreAuthorize("hasAnyRole('ADMIN', 'INPUTTER')")
    public String addPersonForm(Model model) {
        model.addAttribute("person", new Person());
        List<Category> categories = categoryRepository.findByIsActiveTrueOrderBySortAsc();
        model.addAttribute("categories", categories);
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        boolean isAdmin = auth.getAuthorities().stream().anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));
        model.addAttribute("isAdmin", isAdmin);
        return "admin/person/add";
    }

    @PostMapping("/save")
    @PreAuthorize("hasAnyRole('ADMIN', 'INPUTTER')")
    public String savePerson(@ModelAttribute Person person) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String username = auth.getName();
        User user = userService.getUserByUsername(username);
        
        // 标准化专业类目，避免绑定到未持久化的临时Category导致保存失败
        if (person.getCategory() != null) {
            Long categoryId = person.getCategory().getId();
            if (categoryId == null) {
                person.setCategory(null);
            } else {
                Category category = categoryRepository.findById(categoryId).orElse(null);
                person.setCategory(category);
            }
        }
        
        try {
            personService.savePerson(person, user);
            if (auth.getAuthorities().stream().anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"))) {
                return "redirect:/person/list";
            } else {
                // 录入员保存成功后不跳转到列表页，而是返回添加页继续添加
                return "redirect:/person/add?success=true";
            }
        } catch (Exception e) {
            System.err.println("保存人员失败：" + e.getMessage());
            e.printStackTrace();
            if (auth.getAuthorities().stream().anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"))) {
                return "redirect:/person/list?error=true";
            } else {
                return "redirect:/person/add?error=true";
            }
        }
    }

    @GetMapping("/edit/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public String editPersonForm(@PathVariable Long id, Model model) {
        Person person = personService.getPersonById(id);
        model.addAttribute("person", person);
        List<Category> categories = categoryRepository.findByIsActiveTrueOrderBySortAsc();
        model.addAttribute("categories", categories);
        return "admin/person/edit";
    }

    @GetMapping("/delete/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public String deletePerson(@PathVariable Long id) {
        personService.deletePersonById(id);
        return "redirect:/person/list";
    }

    @PostMapping("/batch-delete")
    @PreAuthorize("hasRole('ADMIN')")
    public String batchDeletePersons(@RequestParam List<Long> ids) {
        ids.forEach(personService::deletePersonById);
        return "redirect:/person/list";
    }

    @PostMapping("/import")
    @PreAuthorize("hasRole('ADMIN')")
    public String importPersons(@RequestParam("file") MultipartFile file) {
        // TODO: 实现Excel导入功能
        return "redirect:/person/list";
    }

    @GetMapping("/export")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<byte[]> exportPersons(@RequestParam(required = false) String ids) throws Exception {
        // 创建Excel工作簿
        XSSFWorkbook workbook = new XSSFWorkbook();
        XSSFSheet sheet = workbook.createSheet("人员信息");
        
        // 创建表头行
        XSSFRow headerRow = sheet.createRow(0);
        String[] headers = {"ID", "姓名", "性别", "年龄", "职称", "职位", "部门", "专业", "学历", "学位", "联系电话", "邮箱", "地址", "身份证号", "状态"};
        for (int i = 0; i < headers.length; i++) {
            XSSFCell cell = headerRow.createCell(i);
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
        
        // 获取人员数据
        List<Person> persons;
        if (ids != null && !ids.isEmpty()) {
            // 如果有提供ID参数，只导出选中的人员
            List<Long> personIds = Arrays.stream(ids.split(",")).map(Long::parseLong).collect(Collectors.toList());
            persons = personService.extractSpecifiedPersons(personIds);
        } else {
            // 否则导出所有人员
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
        String fileName = "人员信息_" + new SimpleDateFormat("yyyyMMdd_HHmmss").format(new Date()) + ".xlsx";
        httpHeaders.setContentDispositionFormData("attachment", URLEncoder.encode(fileName, "UTF-8"));
        
        // 返回响应
        return new ResponseEntity<>(outputStream.toByteArray(), httpHeaders, HttpStatus.OK);
    }

    @PostMapping("/filter")
    @PreAuthorize("hasRole('ADMIN')")
    public String filterPersons(@RequestParam Map<String, Object> filters, Model model,
                               @PageableDefault(size = 10) Pageable pageable) {
        Page<Person> personsPage = personService.filterPersons(filters, pageable);
        model.addAttribute("personsPage", personsPage);
        model.addAttribute("persons", personsPage.getContent());
        return "admin/person/list";
    }
}
