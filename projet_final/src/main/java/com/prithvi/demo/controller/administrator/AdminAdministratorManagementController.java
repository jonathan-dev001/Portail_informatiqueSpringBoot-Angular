package com.prithvi.demo.controller.administrator;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.ModelAndView;

@Controller
@RequestMapping("/admin")
public class AdminAdministratorManagementController {

    @Autowired
    private AdministratorService administratorService;

    @GetMapping("/administrators")
    public ModelAndView manageAdministrators() {
        Iterable<Administrator> admins = administratorService.findAllAdministrators();
        return new ModelAndView("administrator/administrators", "admins", admins);
    }

    @GetMapping("/deleteAdministrator/{id}")
    public String deleteAdministrator(@PathVariable Long id) {
        if (id != 1) {  // Prevent deletion of the super admin
            administratorService.deleteAdministrator(id);
        }
        return "redirect:/admin/administrators";
    }
}
