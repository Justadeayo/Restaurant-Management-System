package com.groupfour.RMS.web;

import com.groupfour.RMS.dao.DiningTableDAO;
import com.groupfour.RMS.model.User;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

// Shows each dining table as free, occupied or waiting for payment (FR-58).
@Controller
public class TablesController {
    private final DiningTableDAO diningTableDAO = new DiningTableDAO();

    @GetMapping("/tables")
    String tables(HttpSession session, Model model) {
        User user = Sessions.signedIn(session);
        if (user == null || (user.getRole() != User.UserRole.MANAGER && user.getRole() != User.UserRole.CASHIER)) {
            return "redirect:/login";
        }
        model.addAttribute("tables", diningTableDAO.listTableStates());
        model.addAttribute("canAdd", user.getRole() == User.UserRole.MANAGER);
        return "tables";
    }

    @PostMapping("/tables")
    String addTable(@RequestParam(required = false) String tableNumber,
                    HttpSession session,
                    RedirectAttributes redirect) {
        if (Sessions.manager(session) == null) {
            return "redirect:/login";
        }
        String clean = tableNumber == null ? "" : tableNumber.trim();
        if (clean.isEmpty()) {
            redirect.addFlashAttribute("error", "Enter a table number");
        } else if (clean.length() > 20) {
            redirect.addFlashAttribute("error", "The table number must be 20 characters or fewer");
        } else if (diningTableDAO.addTable(clean)) {
            redirect.addFlashAttribute("message", "Table " + clean + " added.");
        } else {
            redirect.addFlashAttribute("error", "That table already exists, or it could not be saved.");
        }
        return "redirect:/tables";
    }
}
