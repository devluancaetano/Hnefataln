package org.example.model;

public final class SetupFactory {
    private SetupFactory(){}

    public static EstadoJogo novoHnefataflJogo() {
        Tabuleiro tabuleiro = new Tabuleiro();

        // Rei no trono
        tabuleiro.celula(5,5).setPeca(Peca.REI);

        // 12 defensores ao redor
        int[][] defensores = {
                {5,4},{5,6},{4,5},{6,5},
                {5,3},{5,7},{3,5},{7,5},
                {4,4},{4,6},{6,4},{6,6}
        };
        for (int[] d : defensores) tabuleiro.celula(d[0], d[1]).setPeca(Peca.DEFENSORES);

        // 24 atacantes nas bordas (linhas/colunas centrais)
        int[][] atacantes = {
                {3,0},{4,0},{5,0},{6,0},{7,0},{5,1},//1 esquadrao
                {3,10},{4,10},{5,10},{6,10},{7,10},{5,9},//2 esquadrao
                {0,3},{0,4},{0,5},{0,6},{0,7},{1,5},//3 esquadrao
                {10,3},{10,4},{10,5},{10,6},{10,7},{9,5} //4esquadrao
        };
        for (int[] a : atacantes) tabuleiro.celula(a[0], a[1]).setPeca(Peca.ATACANTES);

        return new EstadoJogo(tabuleiro);
    }
}
