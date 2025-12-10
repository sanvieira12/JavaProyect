package ort.da.peajes.peajes.controladores;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.servlet.view.RedirectView;

@Controller
public class MenuPrincipalController {

    @GetMapping({"/", "/peajes"})
    public RedirectView menuPrincipal() {
        return new RedirectView("/peajes/index.html");
    }
}
