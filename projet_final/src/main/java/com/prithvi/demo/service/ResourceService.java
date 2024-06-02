package com.prithvi.demo.service;

import com.prithvi.demo.model.Resource;
import com.prithvi.demo.repository.ResourceRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
public class ResourceService {

    @Autowired
    private ResourceRepository resourceRepository;

    @Transactional
    public Resource saveResource(Resource resource) {
        return resourceRepository.save(resource);
    }

    public List<Resource> findAllResources() {
        return resourceRepository.findAll();
    }

    public Optional<Resource> findResourceById(Long id) {
        return resourceRepository.findById(id);
    }

    public void deleteResource(Long id) {
        resourceRepository.deleteById(id);
    }
}
