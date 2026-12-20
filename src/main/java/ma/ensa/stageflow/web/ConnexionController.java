package ma.ensa.stageflow.web;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.ResponseStatus;

@Controller
public class ConnexionController {

    @GetMapping("/connexion")
    public String connexion() {
        return "connexion";
    }

    @GetMapping("/acces-refuse")
    @ResponseStatus(HttpStatus.FORBIDDEN)
    public String accesRefuse() {
        return "acces-refuse";
    }

    // Un POST refusé est renvoyé vers cette page en restant un POST
    @PostMapping("/acces-refuse")
    @ResponseStatus(HttpStatus.FORBIDDEN)
    public String accesRefuseApresEnvoi() {
        return accesRefuse();
    }
}
