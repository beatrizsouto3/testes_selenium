package ufrn.br.miniaturas.DTO;

import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;
import lombok.Data;
import lombok.Getter;
import ufrn.br.miniaturas.domain.Tamanho;


public record MiniaturaForm(



        Long id,

        @NotBlank(message = "modelo é obrigatório")
        String modelo,

        @NotBlank(message = "fabricante é obrigatorio")
        String fabricante,

        @Positive(message = "é preciso ser um preco positivo")
        @NotNull
        Long preco,
        @Enumerated(EnumType.STRING)
        @NotNull
        Tamanho tamanho,
        String imgUrl

) {
}