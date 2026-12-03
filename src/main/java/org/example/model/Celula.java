package org.example.model;

public final class Celula {
    private final Posicao pos;
    private final TipoQuadrado tipo;
    private Peca peca; // null = vazio

    public Celula(Posicao pos, TipoQuadrado tipo) {
        this.pos = pos;
        this.tipo = tipo;
    }

    public Posicao pos() { return pos; }
    public TipoQuadrado tipo() { return tipo; }
    public Peca peca() { return peca; }
    public void setPeca(Peca p) { this.peca = p; }
    public boolean eVazio() { return peca == null; }
}
