package com.prithvi.demo.service;

import com.prithvi.demo.model.Stage;
import com.prithvi.demo.repository.StageRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class StageService {

    @Autowired
    StageRepository stageRepository;
    public void soumettreStage(Stage stage) {
        stageRepository.save(stage);
    }

    public List<Stage> getStagesByCourseId(Long courseId) {
        // Utiliser le repository pour récupérer les stages liés au cours spécifié
        return stageRepository.findByCoursId(courseId);
    }


    public Optional<Stage> findStageById(Long id) {
        return stageRepository.findById(id);
    }

    public void deleteStage(Long id) {
        stageRepository.deleteById(id);
    }

    public void save(Stage stage) {
        stageRepository.save(stage);
    }

    public List<Stage> getPublierStagesByCourseId(Long courseId) {
        return stageRepository.findByCoursIdAndPublierTrue(courseId);
    }


}
