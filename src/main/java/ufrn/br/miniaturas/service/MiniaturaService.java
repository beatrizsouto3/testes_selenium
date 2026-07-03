package ufrn.br.miniaturas.service;

import jakarta.validation.Valid;
import org.springframework.core.io.Resource;
import org.springframework.core.io.support.PathMatchingResourcePatternResolver;
import org.springframework.stereotype.Service;
import ufrn.br.miniaturas.DTO.MiniaturaForm;
import ufrn.br.miniaturas.exceptions.RecursoNaoEncontradoException;
import ufrn.br.miniaturas.domain.Miniatura;
import ufrn.br.miniaturas.repository.MiniaturaRepository;

import java.io.File;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Random;

@Service
public class MiniaturaService {

    MiniaturaRepository repository;

    public MiniaturaService (MiniaturaRepository repository){this.repository = repository;}

    public void deletar(Long id){ //não deleta de verdade, apenas salva o momento que foi tirado

        Miniatura miniaturas = repository.findById(id).orElseThrow(() -> new RecursoNaoEncontradoException("ID " + id + " num encontrado para deletar."));; //caso não achar, cai numa exceção
        miniaturas.setIsDelete(LocalDateTime.now());

        repository.save(miniaturas);
    }

    public void restaurar(Long id){

        Miniatura miniaturas = repository.findById(id).orElseThrow(() -> new RecursoNaoEncontradoException("ID " + id + " não encontrado para restaurar."));;
        miniaturas.setIsDelete(null);

        repository.save(miniaturas);
    }

    public List<Miniatura> listarMiniaturasAtivas (){

        return repository.findByIsDeleteIsNull();

    }

    public List<Miniatura> listarMiniaturasGerais (){

        return repository.findAll();
    }


    public void salvar (@Valid MiniaturaForm miniaturaForm){ //valid serve pra checa se as entradas estão certas

        Miniatura miniatura;

        if(miniaturaForm.id() != null){
            // se o no form tiver um id, ele procura pelo id no banco. Se não encontrar, aí cai na exceção
            miniatura = repository.findById(miniaturaForm.id()).orElseThrow( () -> new RecursoNaoEncontradoException("não encontramos a miniatura"));
        }else{
            miniatura = new Miniatura(); //caso não tenha id, instancia uma nova miniatura
        }

        miniatura.setFabricante(miniaturaForm.fabricante());
        miniatura.setModelo(miniaturaForm.modelo());
        miniatura.setPreco(miniaturaForm.preco());
        miniatura.setTamanho(miniaturaForm.tamanho());

        if( miniatura.getImgUrl() == null  || miniatura.getImgUrl().isBlank()){
            miniatura.setImgUrl(sortearImagem());
        }

        repository.save(miniatura);

    }

    public String sortearImagem(){

        try {
            // esse cara procura os path da aplicacaçao
            PathMatchingResourcePatternResolver radar = new PathMatchingResourcePatternResolver();

            // Pede ao radar para listar tudo o que está dentro da pasta img
            Resource[] imagens = radar.getResources("classpath:static/img/*"); //

            if (imagens != null && imagens.length > 0) {
                Random random = new Random();
                int i = random.nextInt(imagens.length);

                // Pega exatamente no nome do ficheiro sorteado
                String nomeDaImagem = imagens[i].getFilename();
                System.out.println("Imagem sorteada no servidor: " + nomeDaImagem);

                return nomeDaImagem;
            }

        } catch (Exception e) {
            System.out.println("Erro ao sortear imagem na Nuvem, chamando reforços: " + e.getMessage());
        }


        return "josenalde.png"; // se tudo der errado, volta com josenalde como default

    }


    public MiniaturaForm buscarId(@Valid Long id){

        Miniatura miniatura = repository.findById(id).orElseThrow(() -> new RecursoNaoEncontradoException("id: " + id + " não encontrado pae"));

        return new MiniaturaForm(
                miniatura.getId(),
                miniatura.getModelo(),
                miniatura.getFabricante(),
                miniatura.getPreco(),
                miniatura.getTamanho(),
                miniatura.getImgUrl()
        );

    }


    public Double calcularCarrinho (@Valid List <MiniaturaForm> carrinho){

        if (carrinho == null || carrinho.isEmpty()) {
            throw new RecursoNaoEncontradoException("Não existem itens no carrinho.");
        }

        //calcula preço total do carrinhp
        double total = 0.0;
        for (MiniaturaForm item : carrinho) {
            total += item.preco(); // lê o preço do form
        }

        return total;
    }








}
