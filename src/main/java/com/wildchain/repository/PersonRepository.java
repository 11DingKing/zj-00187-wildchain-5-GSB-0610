package com.wildchain.repository;

import com.wildchain.entity.Person;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface PersonRepository extends JpaRepository<Person, Long> {

    List<Person> findByCaseInfoId(Long caseId);

    Optional<Person> findByIdNumber(String idNumber);

    List<Person> findByNameContaining(String name);

    boolean existsByIdNumber(String idNumber);
}
