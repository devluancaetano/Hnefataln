package org.example.controller;

import org.example.model.*;

import java.util.List;
import java.util.function.Consumer;

public final class ControladorJogo {
    private final Regras regras;
    private final EstadoJogo estado;
    private Consumer<EstadoJogo> emAtualizacao = s -> {};
    private Consumer<Regras.resultadoMovimento> noResultado = r -> {};

    public ControladorJogo(Regras regras, EstadoJogo estado) {
        this.regras = regras;
        this.estado = estado;
    }

    public EstadoJogo estado() {
        return this.estado;
    }
    public void setEmAtualizacao(Consumer<EstadoJogo> cb) { this.emAtualizacao = cb; }
    public void setNoResultado(Consumer<Regras.resultadoMovimento> cb) { this.noResultado = cb; }

    public List<Posicao> movimentosLegais(Posicao from) {
        var celula = estado().tabuleiro().celula(from);
        if (celula.eVazio()) return List.of();
        boolean e = estado.vezDefensores();
        if (celula.peca().eLadoDefensor() != estado.vezDefensores()) return List.of();
        return regras.movimentosLegais(estado().tabuleiro(), from);
    }

    public void play(Posicao from, Posicao to) {
        var res = regras.aplicarMovimento(estado, from, to);
        emAtualizacao.accept(estado);
        noResultado.accept(res);
    }
}
