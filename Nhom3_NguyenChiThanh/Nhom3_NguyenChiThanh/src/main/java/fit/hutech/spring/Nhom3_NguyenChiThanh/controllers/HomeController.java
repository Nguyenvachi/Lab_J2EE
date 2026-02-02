package fit.hutech.spring.Nhom3_NguyenChiThanh.controllers;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class HomeController {

    @GetMapping("/")
    public String home() {
        return "redirect:/books";
    }

    @GetMapping("/403")
    public String accessDenied() {
        return "403";
    }
}
