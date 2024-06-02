package com.prithvi.demo.service;

import com.prithvi.demo.model.Course;
import com.prithvi.demo.model.Moniteur;
import com.prithvi.demo.repository.MoniteurRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class MoniteurService {

    @Autowired
    private MoniteurRepository moniteurRepository;

    public List<Moniteur> findByCours(Course cours) {
        return moniteurRepository.findByCours(cours);
    }

    public Optional<Moniteur> findMoniteurById(Long id) {
        return moniteurRepository.findById(id);
    }

    public void saveMoniteur(Moniteur moniteur) {
        moniteurRepository.save(moniteur);
    }

    public void deleteMoniteurById(Long id) {
        moniteurRepository.deleteById(id);
    }
}