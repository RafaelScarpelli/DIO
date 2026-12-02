// ALTERADA - Parte A: arquivo que já existia, alterado na Parte A (comentários Dx explicam cada correção)
package com.ifpr.backend.model;

import java.time.LocalDateTime;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Data;

@Entity
@Data
public class Entrega {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Informe a descrição da entrega")
    private String descricao;

    // D2 (item 2): validações que antes existiam só no frontend agora valem também na API.
    @NotBlank(message = "Informe o destino da entrega")
    private String destino;

    @NotNull(message = "Informe o peso")
    @Positive(message = "O peso precisa ser maior que zero")
    @DecimalMax(value = "30", message = "O peso máximo permitido é 30 kg")
    private Double peso;

    @NotNull(message = "Informe o valor do frete")
    @Positive(message = "O valor do frete precisa ser maior que zero")
    private Double valorFrete;

    @Enumerated(EnumType.STRING)
    private StatusEntrega status;

    private LocalDateTime dataCadastro;

    @ManyToOne
    @JoinColumn(name = "id_usuario")
    @JsonIgnoreProperties({ "usuarioPerfil" })
    private Usuario usuario;
}
