package ufrn.br.miniaturas.domain;


import jakarta.persistence.*;
import lombok.Data;



import java.time.LocalDateTime;

@Entity
@Data
public class Miniatura {

    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private Long id;
    private LocalDateTime isDelete; //Date está bem esquisito de se usar
    private String imgUrl;
    private Long preco;
    @Enumerated(EnumType.STRING)
    private Tamanho tamanho;
    private String modelo;
    private String fabricante;

}
