package com.personnel.controller;

import com.personnel.entity.User;
import com.personnel.repository.CategoryRepository;
import com.personnel.repository.ExtractionRecordRepository;
import com.personnel.repository.PersonRepository;
import com.personnel.repository.UserRepository;
import com.personnel.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ResponseBody;

import java.util.HashMap;
import java.util.Map;

@Controller
public class DashboardController {

    @Autowired
    private UserService userService;
    
    @Autowired
    private PersonRepository personRepository;
    
    @Autowired
    private UserRepository userRepository;
    
    @Autowired
    private ExtractionRecordRepository extractionRecordRepository;
    
    @Autowired
    private CategoryRepository categoryRepository;

    @GetMapping("/dashboard")
    public String dashboard(Model model) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String username = auth.getName();
        User user = userService.getUserByUsername(username);
        
        model.addAttribute("user", user);
        
        if (user.getRole().equals("ADMIN")) {
            model.addAttribute("totalPersons", personRepository.countByIsActiveTrue());
            model.addAttribute("activeUsers", userRepository.countByEnabledTrue());
            model.addAttribute("extractionRecords", extractionRecordRepository.count());
            model.addAttribute("activeCategories", categoryRepository.countByIsActiveTrue());
            return "admin/dashboard";
        } else {
            model.addAttribute("myMonthEntries", personRepository.countCurrentMonthByCreator(user.getId()));
            model.addAttribute("myTotalEntries", personRepository.countByCreateByIdAndIsActiveTrue(user.getId()));
            return "inputter/dashboard";
        }
    }
    
    @GetMapping("/dashboard/api/stats")
    @ResponseBody
    public Map<String, Long> getDashboardStats() {
        Map<String, Long> stats = new HashMap<>();
        stats.put("totalPersons", personRepository.countByIsActiveTrue());
        stats.put("activeUsers", userRepository.countByEnabledTrue());
        stats.put("extractionRecords", extractionRecordRepository.count());
        stats.put("activeCategories", categoryRepository.countByIsActiveTrue());
        return stats;
    }

    @GetMapping("/")
    public String index() {
        return "redirect:/login";
    }
}