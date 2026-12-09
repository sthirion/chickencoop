package com.thirion.chickencoop.service;

import com.thirion.chickencoop.entity.Breed;
import com.thirion.chickencoop.repository.BreedRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class BreedService {

    @Autowired
    private BreedRepository breedRepository;

    public List<Breed> getAllBreeds() {
        return breedRepository.findAll();
    }

    public Breed getBreedById(Long id) {
        return breedRepository.findById(id).orElse(null);
    }

    public Breed getBreedByName(String name) {
        return breedRepository.findByName(name).orElse(null);
    }

    public Breed createBreed(Breed breed) {
        return breedRepository.save(breed);
    }

    public void deleteBreed(Long id) {
        breedRepository.deleteById(id);
    }
}
