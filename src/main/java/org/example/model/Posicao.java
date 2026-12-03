package org.example.model;

public record Posicao(int x, int y) {
    public boolean noTabuleiro() {
        return x >= 0 && x < Tabuleiro.TAMANHO && y >= 0 && y < Tabuleiro.TAMANHO;
    }
}

