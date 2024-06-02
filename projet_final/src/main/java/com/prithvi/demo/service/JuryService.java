package com.prithvi.demo.service;

import com.prithvi.demo.model.Course;
import com.prithvi.demo.model.Jury;
import com.prithvi.demo.repository.JuryRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class JuryService {

    @Autowired
    private JuryRepository juryRepository;

    public List<Jury> findByCours(Course cours) {
        return juryRepository.findByCours(cours);
    }

    public Optional<Jury> findJuryById(Long id) {
        return juryRepository.findById(id);
    }

    public void saveJury(Jury jury) {
        juryRepository.save(jury);
    }

    public void deleteJuryById(Long id) {
        juryRepository.deleteById(id);
    }
}
