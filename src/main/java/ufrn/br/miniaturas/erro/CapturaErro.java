package ufrn.br.miniaturas.erro;

import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import ufrn.br.miniaturas.exceptions.RecursoNaoEncontradoException;

@ControllerAdvice
public class CapturaErro {

    @ExceptionHandler(RecursoNaoEncontradoException.class)
    public String TratarRecursoNaoEncontrado(RecursoNaoEncontradoException e, Model model){

        model.addAttribute("mensagemDeErro", e.getMessage());

        return "erro";
    }
}
