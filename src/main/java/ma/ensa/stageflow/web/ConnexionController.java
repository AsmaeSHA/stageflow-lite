package ma.ensa.stageflow.web;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;

@Controller
public class ConnexionController {

    @GetMapping("/connexion")
    public String connexion() {
        return "connexion";
    }

    // Toutes les méthodes HTTP : un POST refusé est renvoyé ici en restant un POST
    @RequestMapping("/acces-refuse")
    @ResponseStatus(HttpStatus.FORBIDDEN)
    public String accesRefuse() {
        return "acces-refuse";
    }
}
