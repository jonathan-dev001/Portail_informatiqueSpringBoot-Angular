package com.prithvi.demo.service;

import com.prithvi.demo.model.Administrator;
import com.prithvi.demo.repository.AdministratorRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.authority.AuthorityUtils;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Service
public class AdministratorService {

    @Autowired
    private AdministratorRepository administratorRepository;

    @Transactional
    public Administrator saveAdministrator(Administrator administrator) {
        return administratorRepository.save(administrator);
    }

    public Optional<Administrator> findAdministratorById(Long id) {
        return administratorRepository.findById(id);
    }

    public void deleteAdministrator(Long id) {
        administratorRepository.deleteById(id);
    }

    public Iterable<Administrator> findAllAdministrators() {
        return administratorRepository.findAll();
    }

    public Administrator findByUsername(String username) {
        return administratorRepository.findByUsername(username);
    }

    public boolean existsByUsername(String username) {
        return administratorRepository.existsByUsernameAndActive(username, true);
    }

    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        Administrator administrator = administratorRepository.findByUsername(username);
        if (administrator == null) {
            throw new UsernameNotFoundException("User not found: " + username);
        }
        return new User(administrator.getUsername(), administrator.getPassword(), true, true, true, true,
                AuthorityUtils.createAuthorityList("ROLE_ADMIN"));
    }
}
