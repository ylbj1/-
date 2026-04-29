package com.personnel.service;

import com.personnel.entity.Person;
import com.personnel.entity.Category;
import com.personnel.entity.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import java.util.List;
import java.util.Map;

public interface PersonService {
    List<Person> getAllPersons();
    Page<Person> getAllPersons(Pageable pageable);
    List<Person> getPersonsByCategory(Category category);
    List<Person> searchPersons(String keyword);
    Page<Person> searchPersons(String keyword, Pageable pageable);
    List<Person> filterPersons(Map<String, Object> filters);
    Page<Person> filterPersons(Map<String, Object> filters, Pageable pageable);
    List<Person> extractRandomPersons(Integer count);
    List<Person> extractFilteredRandomPersons(Map<String, Object> filters, Integer count);
    List<Person> extractSpecifiedPersons(List<Long> personIds);
    Person savePerson(Person person, User user);
    List<Person> batchSavePersons(List<Person> persons, User user);
    Person getPersonById(Long id);
    void deletePersonById(Long id);
}