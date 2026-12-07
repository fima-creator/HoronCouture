package ml.horoncouture.controller;

import ml.horoncouture.service.IntrouvableException;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.servlet.ModelAndView;

/**
 * Affiche une page claire (au lieu d'une erreur 500)
 * quand une fiche, un client ou une commande n'existe pas.
 */
@ControllerAdvice
public class GestionErreurs {

    @ExceptionHandler(IntrouvableException.class)
    public ModelAndView introuvable(IntrouvableException exception) {

        ModelAndView page = new ModelAndView("error");
        page.setStatus(HttpStatus.NOT_FOUND);
        page.addObject("status", 404);
        page.addObject("error", "Introuvable");
        page.addObject("message", exception.getMessage());

        return page;
    }
}
