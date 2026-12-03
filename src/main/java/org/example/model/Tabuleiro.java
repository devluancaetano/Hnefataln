package org.example.model;

public final class Tabuleiro {
    public static final int TAMANHO = 11;
    private final Celula[][] grade = new Celula[TAMANHO][TAMANHO];

    public Tabuleiro() {
        for (int y = 0; y < TAMANHO; y++) {
            for (int x = 0; x < TAMANHO; x++) {
                TipoQuadrado tipo =
                        (x == 5 && y == 5) ? TipoQuadrado.TRONO :
                                ((x == 0 && y == 0) || (x == 0 && y == TAMANHO - 1) ||
                                        (x == TAMANHO - 1 && y == 0) || (x == TAMANHO - 1 && y == TAMANHO - 1))
                                        ? TipoQuadrado.QUINAS : TipoQuadrado.NORMAL;
                grade[y][x] = new Celula(new Posicao(x, y), tipo);
            }
        }
    }

    public Celula celula(int x, int y) { return grade[y][x]; }
    public Celula celula(Posicao p)   { return grade[p.y()][p.x()]; }
}
