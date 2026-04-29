package com.personnel.controller;

import com.personnel.entity.Person;
import com.personnel.entity.User;
import com.personnel.service.PersonService;
import com.personnel.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Controller
@RequestMapping("/extraction")
public class ExtractionController {

    @Autowired
    private PersonService personService;

    @Autowired
    private UserService userService;

    @GetMapping("/index")
    public String extractionIndex(Model model) {
        return "admin/extraction/index";
    }

    @GetMapping("/api/persons")
    @ResponseBody
    public ResponseEntity<List<Map<String, Object>>> getAllPersons() {
        List<Person> persons = personService.getAllPersons();
        return ResponseEntity.ok(toSimplePersonList(persons));
    }

    @GetMapping("/api/person-names")
    @ResponseBody
    public ResponseEntity<List<String>> getAllPersonNames() {
        List<Person> persons = personService.getAllPersons();
        List<String> names = persons.stream().map(Person::getName).toList();
        return ResponseEntity.ok(names);
    }

    @PostMapping("/random")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> extractRandomPersons(@RequestParam Integer count) {
        List<Person> extractedPersons = personService.extractRandomPersons(count);
        Map<String, Object> result = new HashMap<>();
        result.put("extractedPersons", toSimplePersonList(extractedPersons));
        result.put("extractionType", "纯随机抽取");
        return ResponseEntity.ok(result);
    }

    @PostMapping("/filtered-random")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> extractFilteredRandomPersons(@RequestParam Map<String, String> allParams) {
        // 从所有参数中提取count
        Integer count = Integer.parseInt(allParams.get("count"));
        
        // 构建筛选条件Map，排除count参数
        Map<String, Object> filters = new HashMap<>();
        for (Map.Entry<String, String> entry : allParams.entrySet()) {
            if (!entry.getKey().equals("count") && entry.getValue() != null && !entry.getValue().isEmpty()) {
                filters.put(entry.getKey(), entry.getValue());
            }
        }
        
        List<Person> extractedPersons = personService.extractFilteredRandomPersons(filters, count);
        Map<String, Object> result = new HashMap<>();
        result.put("extractedPersons", toSimplePersonList(extractedPersons));
        result.put("extractionType", "筛选后随机抽取");
        return ResponseEntity.ok(result);
    }

    @PostMapping("/specified")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> extractSpecifiedPersons(@RequestParam List<Long> personIds, 
                                                                      @RequestParam(required = false) Boolean useSelectedCount) {
        List<Person> extractedPersons = personService.extractSpecifiedPersons(personIds);
        Map<String, Object> result = new HashMap<>();
        result.put("extractedPersons", toSimplePersonList(extractedPersons));
        result.put("extractionType", "指定人员抽取");
        return ResponseEntity.ok(result);
    }
    
    private List<Map<String, Object>> toSimplePersonList(List<Person> persons) {
        return persons.stream().map(person -> {
            Map<String, Object> item = new HashMap<>();
            item.put("id", person.getId());
            item.put("name", person.getName());
            item.put("gender", person.getGender());
            item.put("age", person.getAge());
            item.put("title", person.getTitle());
            item.put("specialty", person.getSpecialty());
            item.put("department", person.getDepartment());
            item.put("status", person.getStatus());
            return item;
        }).collect(Collectors.toList());
    }
}
