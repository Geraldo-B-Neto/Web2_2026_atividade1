package com.devWebResolv.mannagerSystem.model;

public enum StatusFatura {
    PENDENTE("Pendente"),
    PAGA("Paga"),
    VENCIDA("Vencida"),
    CANCELADA("Cancelada");

    private final String descricao;

    StatusFatura(String descricao) {
        this.descricao = descricao;
    }

    public String getDescricao() {
        return descricao;
    }
}
