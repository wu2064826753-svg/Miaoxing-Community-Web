package com.miaoxing.community.service;

import com.miaoxing.community.exception.ResourceNotFoundException;
import com.miaoxing.community.model.Breed;
import com.miaoxing.community.repository.BreedRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class BreedService {

    @Autowired
    private BreedRepository breedRepository;

    // 查询所有品种
    public List<Breed> getAllBreeds() {
        return breedRepository.findAll();
    }

    // 按ID查询品种详情
    public Breed getBreedById(Long id) {
        return breedRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("品种不存在: " + id));
    }

    // 按名称查询
    public Breed getBreedByName(String name) {
        return breedRepository.findByName(name)
                .orElseThrow(() -> new ResourceNotFoundException("品种不存在: " + name));
    }

    // 查询热门品种
    public List<Breed> getHotBreeds() {
        return breedRepository.findByIsHotTrue();
    }

    // 查询推荐品种
    public List<Breed> getRecommendedBreeds() {
        return breedRepository.findByIsRecommendedTrue();
    }

    // 新增品种
    public Breed createBreed(Breed breed) {
        if (breedRepository.existsByName(breed.getName())) {
            throw new RuntimeException("品种名称已存在: " + breed.getName());
        }
        return breedRepository.save(breed);
    }

    // 修改品种
    public Breed updateBreed(Long id, Breed updated) {
        Breed breed = getBreedById(id);

        if (updated.getName() != null) breed.setName(updated.getName());
        if (updated.getEnglishName() != null) breed.setEnglishName(updated.getEnglishName());
        if (updated.getOrigin() != null) breed.setOrigin(updated.getOrigin());
        if (updated.getHairType() != null) breed.setHairType(updated.getHairType());
        if (updated.getBodyType() != null) breed.setBodyType(updated.getBodyType());
        if (updated.getTemperament() != null) breed.setTemperament(updated.getTemperament());
        if (updated.getLifespan() != null) breed.setLifespan(updated.getLifespan());
        if (updated.getWeight() != null) breed.setWeight(updated.getWeight());
        if (updated.getDescription() != null) breed.setDescription(updated.getDescription());
        if (updated.getImageUrl() != null) breed.setImageUrl(updated.getImageUrl());
        if (updated.getTags() != null) breed.setTags(updated.getTags());
        if (updated.getIsHot() != null) breed.setIsHot(updated.getIsHot());
        if (updated.getIsRecommended() != null) breed.setIsRecommended(updated.getIsRecommended());

        return breedRepository.save(breed);
    }

    // 删除品种
    public void deleteBreed(Long id) {
        Breed breed = getBreedById(id);
        breedRepository.delete(breed);
    }
}
