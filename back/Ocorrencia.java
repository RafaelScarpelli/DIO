// NOVA - Parte B: arquivo criado na Parte B (ocorrências)
package com.ifpr.backend.model;

import java.time.LocalDateTime;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Entity
@Data
public class Ocorrencia {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotNull(message = "Informe o tipo da ocorrência")
    @Enumerated(EnumType.STRING)
    private TipoOcorrencia tipo;

    @NotBlank(message = "Informe a descrição da ocorrência")
    @Size(min = 5, max = 255, message = "A descrição deve ter entre 5 e 255 caracteres")
    private String descricao;

    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    private LocalDateTime dataHora;

    @ManyToOne
    @JoinColumn(name = "id_entrega")
    @JsonIgnore
    private Entrega entrega;

    @ManyToOne
    @JoinColumn(name = "id_usuario")
    @JsonIgnoreProperties({ "usuarioPerfil" })
    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    private Usuario usuario;
}
