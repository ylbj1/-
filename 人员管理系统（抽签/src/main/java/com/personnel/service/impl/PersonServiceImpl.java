package com.personnel.service.impl;

import com.personnel.entity.Person;
import com.personnel.entity.Category;
import com.personnel.entity.User;
import com.personnel.repository.PersonRepository;
import com.personnel.service.PersonService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import jakarta.persistence.criteria.Predicate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;

@Service
public class PersonServiceImpl implements PersonService {

    @Autowired
    private PersonRepository personRepository;

    @Override
    public List<Person> getAllPersons() {
        Specification<Person> spec = (root, query, criteriaBuilder) -> {
            return criteriaBuilder.equal(root.get("isActive"), true);
        };
        return personRepository.findAll(spec);
    }

    @Override
    public Page<Person> getAllPersons(Pageable pageable) {
        Specification<Person> spec = (root, query, criteriaBuilder) -> {
            return criteriaBuilder.equal(root.get("isActive"), true);
        };
        return personRepository.findAll(spec, pageable);
    }

    @Override
    public List<Person> getPersonsByCategory(Category category) {
        return personRepository.findByCategoryAndIsActiveTrue(category);
    }

    @Override
    public List<Person> searchPersons(String keyword) {
        Map<String, Object> filters = new HashMap<>();
        filters.put("keyword", keyword);
        return filterPersons(filters);
    }

    @Override
    public Page<Person> searchPersons(String keyword, Pageable pageable) {
        Map<String, Object> filters = new HashMap<>();
        filters.put("keyword", keyword);
        return filterPersons(filters, pageable);
    }

    @Override
    public List<Person> filterPersons(Map<String, Object> filters) {
        Specification<Person> spec = buildFilterSpecification(filters);
        return personRepository.findAll(spec);
    }

    @Override
    public Page<Person> filterPersons(Map<String, Object> filters, Pageable pageable) {
        Specification<Person> spec = buildFilterSpecification(filters);
        return personRepository.findAll(spec, pageable);
    }

    private Specification<Person> buildFilterSpecification(Map<String, Object> filters) {
        return (root, query, criteriaBuilder) -> {
            List<Predicate> predicates = new ArrayList<>();
            predicates.add(criteriaBuilder.equal(root.get("isActive"), true));

            if (filters.containsKey("name") || filters.containsKey("keyword")) {
                String keyword = (String) filters.getOrDefault("keyword", filters.get("name"));
                if (keyword != null && !keyword.isEmpty()) {
                    predicates.add(criteriaBuilder.or(
                        criteriaBuilder.like(root.get("name"), "%" + keyword + "%"),
                        criteriaBuilder.like(root.get("phone"), "%" + keyword + "%"),
                        criteriaBuilder.like(root.get("email"), "%" + keyword + "%"),
                        criteriaBuilder.like(root.get("department"), "%" + keyword + "%"),
                        criteriaBuilder.like(root.get("title"), "%" + keyword + "%"),
                        criteriaBuilder.like(root.get("specialty"), "%" + keyword + "%")
                    ));
                }
            }

            if (filters.containsKey("gender")) {
                String gender = (String) filters.get("gender");
                if (gender != null && !gender.isEmpty()) {
                    predicates.add(criteriaBuilder.equal(root.get("gender"), gender));
                }
            }

            if (filters.containsKey("ageMin")) {
                Integer ageMin = (Integer) filters.get("ageMin");
                if (ageMin != null) {
                    predicates.add(criteriaBuilder.greaterThanOrEqualTo(root.get("age"), ageMin));
                }
            }

            if (filters.containsKey("ageMax")) {
                Integer ageMax = (Integer) filters.get("ageMax");
                if (ageMax != null) {
                    predicates.add(criteriaBuilder.lessThanOrEqualTo(root.get("age"), ageMax));
                }
            }

            if (filters.containsKey("title")) {
                String title = (String) filters.get("title");
                if (title != null && !title.isEmpty()) {
                    predicates.add(criteriaBuilder.equal(root.get("title"), title));
                }
            }

            if (filters.containsKey("status")) {
                String status = (String) filters.get("status");
                if (status != null && !status.isEmpty()) {
                    predicates.add(criteriaBuilder.equal(root.get("status"), status));
                }
            }

            if (filters.containsKey("department")) {
                String department = (String) filters.get("department");
                if (department != null && !department.isEmpty()) {
                    predicates.add(criteriaBuilder.equal(root.get("department"), department));
                }
            }

            if (filters.containsKey("category")) {
                Object categoryObj = filters.get("category");
                Long categoryId = null;
                if (categoryObj instanceof Long) {
                    categoryId = (Long) categoryObj;
                } else if (categoryObj instanceof String) {
                    try {
                        categoryId = Long.parseLong((String) categoryObj);
                    } catch (NumberFormatException e) {
                        // 忽略无效的category值
                    }
                }
                if (categoryId != null) {
                    predicates.add(criteriaBuilder.equal(root.get("category").get("id"), categoryId));
                }
            }

            if (filters.containsKey("specialty")) {
                String specialty = (String) filters.get("specialty");
                if (specialty != null && !specialty.isEmpty()) {
                    predicates.add(criteriaBuilder.equal(root.get("specialty"), specialty));
                }
            }

            return criteriaBuilder.and(predicates.toArray(new Predicate[0]));
        };
    }

    @Override
    public List<Person> extractRandomPersons(Integer count) {
        return personRepository.findRandomPersons(count);
    }

    @Override
    public List<Person> extractFilteredRandomPersons(Map<String, Object> filters, Integer count) {
        List<Person> filteredPersons = filterPersons(filters);
        if (filteredPersons.size() <= count) {
            return filteredPersons;
        }

        List<Person> randomPersons = new ArrayList<>();
        Random random = new Random();
        List<Integer> selectedIndices = new ArrayList<>();

        while (randomPersons.size() < count) {
            int index = random.nextInt(filteredPersons.size());
            if (!selectedIndices.contains(index)) {
                selectedIndices.add(index);
                randomPersons.add(filteredPersons.get(index));
            }
        }

        return randomPersons;
    }

    @Override
    public List<Person> extractSpecifiedPersons(List<Long> personIds) {
        return personRepository.findAllById(personIds);
    }

    @Override
    @Transactional
    public Person savePerson(Person person, User user) {
        person.setCreateBy(user);
        return personRepository.save(person);
    }

    @Override
    @Transactional
    public List<Person> batchSavePersons(List<Person> persons, User user) {
        persons.forEach(person -> person.setCreateBy(user));
        return personRepository.saveAll(persons);
    }

    @Override
    public Person getPersonById(Long id) {
        return personRepository.findById(id).orElse(null);
    }

    @Override
    @Transactional
    public void deletePersonById(Long id) {
        Person person = getPersonById(id);
        if (person != null) {
            person.setIsActive(false);
            personRepository.save(person);
        }
    }
}