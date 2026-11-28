package surveys.web;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class PageController {
    @GetMapping({"/", "/new", "/survey/{id}", "/results/{id}"})
    public String index() {
        return "index";
    }
}
