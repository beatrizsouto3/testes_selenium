package ufrn.br.miniaturas.controller;


import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import ufrn.br.miniaturas.DTO.MiniaturaForm;
import ufrn.br.miniaturas.exceptions.RecursoNaoEncontradoException;
import ufrn.br.miniaturas.domain.Miniatura;
import ufrn.br.miniaturas.service.MiniaturaService;

import java.util.ArrayList;
import java.util.List;

@Controller
@RequestMapping("/")
public class MiniaturaController {

    MiniaturaService service;

    public MiniaturaController(MiniaturaService service){ this.service = service;}

    @GetMapping
    public String mostrarMiniaturas(Model model, HttpSession session){ //
        //oporra, usei a entidade aqui (dps eu tiro)
        List<Miniatura> miniaturasDisponiveis = service.listarMiniaturasAtivas(); //pegar as miniaturas disponiveis (aplicando o soft delete)

        List<MiniaturaForm> carrinho = (List<MiniaturaForm>) session.getAttribute("carrinho"); //ver quantidade no carrinho

        //lembrar de colocar isso dentro do service
        int qtdCarrinho;
        if(carrinho != null){
            qtdCarrinho = carrinho.size();
        }else{
            qtdCarrinho = 0;
        }

        model.addAttribute("miniaturasDisponiveis", miniaturasDisponiveis);
        model.addAttribute("quantidadeCarrinho", qtdCarrinho);

        return "index";

    }

    @GetMapping("/admin")
    public String listarAbsoluto(Model model){

        List<Miniatura> todasMiniaturas = service.listarMiniaturasGerais();

        model.addAttribute("todasMiniaturas", todasMiniaturas);

        return  "admin";
    }

    @GetMapping("/cadastro") //colocar dois mapping pro mesmo lugar é muito esquisito, mas foi a unica forma que deu que certo pq num tava indo a interface
    public String exibirTelaCadastro(Model model) {
        model.addAttribute("miniatura", new MiniaturaForm(null, null, null, null, null, null));
      return "cadastro";
    }

    //@PostMapping("/cadastro")
    //public String cadastrar(@ModelAttribute("miniatura")  @Valid MiniaturaForm miniaturaForm, BindingResult result){

      //  if(result.hasErrors()){
        //    return "cadastro";
        //}
        //return "redirect:/admin";

    //}

    @PostMapping("/salvar")
    public String Salvar (@ModelAttribute("miniatura") @Valid MiniaturaForm miniaturaForm, BindingResult result, RedirectAttributes redirectAttributes){

        if(result.hasErrors()){
            return "cadastro";
        }

        service.salvar(miniaturaForm);

        redirectAttributes.addFlashAttribute("mensagemDeSucesso", "Feito com Sucesso");

        return "redirect:/admin";

    }

    @GetMapping("/editar/{id}")
    public String mostrarTelaEditar(@PathVariable("id") Long id, Model model ){

        MiniaturaForm miniaturaForm = service.buscarId(id);

        //aqui é adicionado dentro do modelo do html usado pra cadastrar os itens do id selecionado
        model.addAttribute("miniatura", miniaturaForm);

        return "cadastro";

    }
    //eu queria entender como funciona o ModelView, eu sinto que to perdendo algo kaakak
    @GetMapping("/detalhe/{id}")
    public String mostrarDetalhes (@PathVariable("id") Long id, Model model){

        MiniaturaForm miniaturaForm = service.buscarId(id);

        model.addAttribute("miniatura", miniaturaForm);

        return "detalhe";
    }

    @GetMapping("/apagar/{id}")
    public String apagarMiniatura (@PathVariable("id") Long id, RedirectAttributes redirectAttributes){

        service.deletar(id);

        redirectAttributes.addFlashAttribute("mensagemDeSucesso", "Deu bom meu véi");

        return "redirect:/";

    }

    @GetMapping("/restaurar/{id}")
    public String restaurarMiniatura (@PathVariable ("id") Long id, RedirectAttributes redirectAttributes){

        service.restaurar(id);

        redirectAttributes.addFlashAttribute("mensagemDeSucesso", "Deu bom meu rei");

        return "redirect:/";

    }


    @GetMapping("/adicionarCarrinho/{id}")
    public String adicionarAoCarrinho(@PathVariable("id") Long id, HttpSession session) {

        MiniaturaForm miniaturaEscolhida = service.buscarId(id);

        List<MiniaturaForm> carrinho = (List<MiniaturaForm>) session.getAttribute("carrinho"); //pega o carrinho add antes

       //acho que n preciso fazer um service pra essa validação de 3 linhas
        if (carrinho == null) {
            carrinho = new ArrayList<>();
        }
        carrinho.add(miniaturaEscolhida);

        session.setAttribute("carrinho", carrinho);


        return "redirect:/";
    }

    @GetMapping("/verCarrinho")
    public String verCarrinho(HttpSession session, Model model, RedirectAttributes redirectAttributes){

        List<MiniaturaForm> carrinho = (List<MiniaturaForm>) session.getAttribute("carrinho"); //pegar o carrinho add antes
        try {
            Double totalCarrinho = service.calcularCarrinho(carrinho);

            model.addAttribute("carrinho", carrinho);
            model.addAttribute("totalCarrinho", totalCarrinho);

            return "carrinho";

        }catch(RecursoNaoEncontradoException e){

            redirectAttributes.addFlashAttribute("mensagemDeSucesso", e.getMessage());
            return "redirect:/";

        }


    }

    //pelo o que eu entendi é isso (não tenho certeza se entendi)
    @GetMapping("/finalizarCompra")
    public String finalizarCompra(HttpSession session, RedirectAttributes redirectAttributes){


        //session.invalidate(); //tava dando problemas no login

        session.removeAttribute("carrinho"); //apaga o carrinho e resolve a parada

        //basicamente estamos fingindo que foi comprado

        redirectAttributes.addFlashAttribute("mensagemDeSucesso","compra efetuada com sucesso pae" );

        return "redirect:/";

    }


}
