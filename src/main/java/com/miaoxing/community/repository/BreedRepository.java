package com.miaoxing.community.repository;

import com.miaoxing.community.model.Breed;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface BreedRepository extends JpaRepository<Breed, Long> {

    Optional<Breed> findByName(String name);

    List<Breed> findByIsHotTrue();

    List<Breed> findByIsRecommendedTrue();

    boolean existsByName(String name);
}
