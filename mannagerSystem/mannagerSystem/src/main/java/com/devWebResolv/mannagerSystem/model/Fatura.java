package com.devWebResolv.mannagerSystem.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import org.springframework.format.annotation.DateTimeFormat;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Objects;

@Entity
@Table(name = "faturas")
public class Fatura implements Serializable {

    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "O número da fatura é obrigatório.")
    @Size(min = 3, max = 50, message = "O número da fatura deve ter entre 3 e 50 caracteres.")
    @Column(nullable = false, unique = true, length = 50)
    private String numero;

    @NotNull(message = "O valor da fatura é obrigatório.")
    @DecimalMin(value = "0.01", message = "O valor da fatura deve ser maior que zero.")
    @Digits(integer = 10, fraction = 2, message = "O valor deve ter no máximo 10 dígitos inteiros e 2 casas decimais.")
    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal valor;

    @NotNull(message = "A data de emissão é obrigatória.")
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    @Column(name = "data_emissao", nullable = false)
    private LocalDate dataEmissao;

    @NotNull(message = "A data de vencimento é obrigatória.")
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    @Column(name = "data_vencimento", nullable = false)
    private LocalDate dataVencimento;

    @NotNull(message = "O status da fatura é obrigatório.")
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private StatusFatura status = StatusFatura.PENDENTE;

    @Size(max = 1000, message = "As observações devem ter no máximo 1000 caracteres.")
    @Column(columnDefinition = "TEXT")
    private String observacoes;

    @NotNull(message = "É obrigatório vincular a fatura a um projeto.")
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "projeto_id", nullable = false)
    @JsonIgnore
    private Projeto projeto;

    public Fatura() {
    }

    public Fatura(Long id, String numero, BigDecimal valor, LocalDate dataEmissao, LocalDate dataVencimento,
                  StatusFatura status, String observacoes, Projeto projeto) {
        this.id = id;
        this.numero = numero;
        this.valor = valor;
        this.dataEmissao = dataEmissao;
        this.dataVencimento = dataVencimento;
        this.status = status != null ? status : StatusFatura.PENDENTE;
        this.observacoes = observacoes;
        this.projeto = projeto;
    }

    public Fatura(String numero, BigDecimal valor, LocalDate dataEmissao, LocalDate dataVencimento,
                  StatusFatura status, String observacoes, Projeto projeto) {
        this.numero = numero;
        this.valor = valor;
        this.dataEmissao = dataEmissao;
        this.dataVencimento = dataVencimento;
        this.status = status != null ? status : StatusFatura.PENDENTE;
        this.observacoes = observacoes;
        this.projeto = projeto;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getNumero() {
        return numero;
    }

    public void setNumero(String numero) {
        this.numero = numero;
    }

    public BigDecimal getValor() {
        return valor;
    }

    public void setValor(BigDecimal valor) {
        this.valor = valor;
    }

    public LocalDate getDataEmissao() {
        return dataEmissao;
    }

    public void setDataEmissao(LocalDate dataEmissao) {
        this.dataEmissao = dataEmissao;
    }

    public LocalDate getDataVencimento() {
        return dataVencimento;
    }

    public void setDataVencimento(LocalDate dataVencimento) {
        this.dataVencimento = dataVencimento;
    }

    public StatusFatura getStatus() {
        return status;
    }

    public void setStatus(StatusFatura status) {
        this.status = status;
    }

    public String getObservacoes() {
        return observacoes;
    }

    public void setObservacoes(String observacoes) {
        this.observacoes = observacoes;
    }

    public Projeto getProjeto() {
        return projeto;
    }

    public void setProjeto(Projeto projeto) {
        this.projeto = projeto;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Fatura fatura = (Fatura) o;
        return Objects.equals(id, fatura.id);
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(id);
    }

    @Override
    public String toString() {
        return "Fatura{" +
                "id=" + id +
                ", numero='" + numero + '\'' +
                ", valor=" + valor +
                ", dataEmissao=" + dataEmissao +
                ", dataVencimento=" + dataVencimento +
                ", status=" + status +
                '}';
    }
}
