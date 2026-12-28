package com.miaoxing.community.controller;

import com.miaoxing.community.model.Breed;
import com.miaoxing.community.service.BreedService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/breeds")
@CrossOrigin(origins = "*", maxAge = 3600)
public class BreedController {

    @Autowired
    private BreedService breedService;

    // 查询所有品种
    @GetMapping
    public ResponseEntity<List<Breed>> getAllBreeds() {
        return ResponseEntity.ok(breedService.getAllBreeds());
    }

    // 查询品种详情
    @GetMapping("/{id}")
    public ResponseEntity<Breed> getBreedById(@PathVariable Long id) {
        return ResponseEntity.ok(breedService.getBreedById(id));
    }

    // 按名称查询
    @GetMapping("/name/{name}")
    public ResponseEntity<Breed> getBreedByName(@PathVariable String name) {
        return ResponseEntity.ok(breedService.getBreedByName(name));
    }

    // 热门品种
    @GetMapping("/hot")
    public ResponseEntity<List<Breed>> getHotBreeds() {
        return ResponseEntity.ok(breedService.getHotBreeds());
    }

    // 推荐品种
    @GetMapping("/recommended")
    public ResponseEntity<List<Breed>> getRecommendedBreeds() {
        return ResponseEntity.ok(breedService.getRecommendedBreeds());
    }

    // 新增品种
    @PostMapping
    public ResponseEntity<?> createBreed(@RequestBody Breed breed) {
        Breed created = breedService.createBreed(breed);
        Map<String, Object> response = new HashMap<>();
        response.put("breed", created);
        response.put("message", "品种添加成功");
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    // 修改品种
    @PutMapping("/{id}")
    public ResponseEntity<?> updateBreed(@PathVariable Long id, @RequestBody Breed breed) {
        Breed updated = breedService.updateBreed(id, breed);
        Map<String, Object> response = new HashMap<>();
        response.put("breed", updated);
        response.put("message", "品种修改成功");
        return ResponseEntity.ok(response);
    }

    // 删除品种
    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteBreed(@PathVariable Long id) {
        breedService.deleteBreed(id);
        Map<String, Object> response = new HashMap<>();
        response.put("message", "品种删除成功");
        return ResponseEntity.ok(response);
    }
}
