package fit.hutech.spring.Nhom3_NguyenChiThanh.controllers;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;

import fit.hutech.spring.Nhom3_NguyenChiThanh.entities.User;
import fit.hutech.spring.Nhom3_NguyenChiThanh.services.UserService;
import jakarta.validation.Valid;

@Controller
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping("/login")
    public String login() {
        return "user/login";
    }

    @GetMapping("/register")
    public String register(Model model) {
        model.addAttribute("user", new User());
        return "user/register";
    }

    @PostMapping("/register")
    public String registerUser(@Valid @ModelAttribute("user") User user, BindingResult bindingResult) {
        if (userService.existsByUsername(user.getUsername())) {
            bindingResult.rejectValue("username", "duplicate", "Tên đăng nhập đã tồn tại");
        }
        if (userService.existsByEmail(user.getEmail())) {
            bindingResult.rejectValue("email", "duplicate", "Email đã tồn tại");
        }
        if (userService.existsByPhone(user.getPhone())) {
            bindingResult.rejectValue("phone", "duplicate", "Số điện thoại đã tồn tại");
        }

        if (bindingResult.hasErrors()) {
            return "user/register";
        }

        userService.save(user);
        userService.setDefaultRole(user.getUsername());
        return "redirect:/login";
    }
}
