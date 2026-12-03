package org.example.model;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class HnefataflRegrasTest {

    private final Regras regras = new HnefataflRegras();

    /** Empty 11x11 board, defenders to move. */
    private static EstadoJogo vazio() {
        return new EstadoJogo(new Tabuleiro());
    }

    private static void coloca(EstadoJogo e, int x, int y, Peca p) {
        e.tabuleiro().celula(x, y).setPeca(p);
    }

    private static int conta(Tabuleiro t, Peca p) {
        int n = 0;
        for (int y = 0; y < Tabuleiro.TAMANHO; y++)
            for (int x = 0; x < Tabuleiro.TAMANHO; x++)
                if (t.celula(x, y).peca() == p) n++;
        return n;
    }

    @Test
    void setupInicialTemReiDozeDefensoresEVinteQuatroAtacantes() {
        EstadoJogo e = SetupFactory.novoHnefataflJogo();
        assertEquals(Peca.REI, e.tabuleiro().celula(5, 5).peca());
        assertEquals(1, conta(e.tabuleiro(), Peca.REI));
        assertEquals(12, conta(e.tabuleiro(), Peca.DEFENSORES));
        assertEquals(24, conta(e.tabuleiro(), Peca.ATACANTES));
        assertTrue(e.vezDefensores(), "the defense moves first");
    }

    @Test
    void pecaMoveEmLinhaRetaAteEncontrarObstaculo() {
        EstadoJogo e = vazio();
        coloca(e, 2, 2, Peca.DEFENSORES);
        coloca(e, 2, 5, Peca.ATACANTES);

        List<Posicao> movimentos = regras.movimentosLegais(e.tabuleiro(), new Posicao(2, 2));

        assertTrue(movimentos.contains(new Posicao(2, 4)));
        assertFalse(movimentos.contains(new Posicao(2, 5)), "cannot land on an occupied square");
        assertFalse(movimentos.contains(new Posicao(2, 6)), "cannot jump over pieces");
        assertFalse(movimentos.contains(new Posicao(3, 3)), "no diagonal moves");
    }

    @Test
    void pecaComumNaoParaNoTronoNemNasQuinas() {
        EstadoJogo e = vazio();
        coloca(e, 5, 2, Peca.ATACANTES);
        coloca(e, 0, 3, Peca.ATACANTES);

        assertFalse(regras.movimentosLegais(e.tabuleiro(), new Posicao(5, 2)).contains(new Posicao(5, 5)));
        assertFalse(regras.movimentosLegais(e.tabuleiro(), new Posicao(0, 3)).contains(new Posicao(0, 0)));
    }

    @Test
    void reiQueChegaNaQuinaDaVitoriaADefesa() {
        EstadoJogo e = vazio();
        coloca(e, 0, 4, Peca.REI);

        var resultado = regras.aplicarMovimento(e, new Posicao(0, 4), new Posicao(0, 0));

        assertEquals(Regras.Resultado.DEFENSOR_GANHA, resultado.resultado());
    }

    @Test
    void pecaCercadaEntreDoisInimigosECapturada() {
        EstadoJogo e = vazio();
        coloca(e, 4, 3, Peca.ATACANTES);
        coloca(e, 5, 3, Peca.DEFENSORES);
        coloca(e, 6, 1, Peca.ATACANTES);
        e.alternar(); // attackers to move

        regras.aplicarMovimento(e, new Posicao(6, 1), new Posicao(6, 3));

        assertTrue(e.tabuleiro().celula(5, 3).eVazio());
        assertTrue(e.vezDefensores(), "turn passes to the defense");
    }

    @Test
    void movimentoIlegalNaoAlteraOTabuleiroNemAVez() {
        EstadoJogo e = vazio();
        coloca(e, 2, 2, Peca.DEFENSORES);

        regras.aplicarMovimento(e, new Posicao(2, 2), new Posicao(3, 3));

        assertEquals(Peca.DEFENSORES, e.tabuleiro().celula(2, 2).peca());
        assertTrue(e.vezDefensores());
    }

    @Test
    void reiCercadoPorQuatroAtacantesDaVitoriaAoAtaque() {
        EstadoJogo e = vazio();
        coloca(e, 3, 3, Peca.REI);
        coloca(e, 2, 3, Peca.ATACANTES);
        coloca(e, 4, 3, Peca.ATACANTES);
        coloca(e, 3, 2, Peca.ATACANTES);
        coloca(e, 3, 6, Peca.ATACANTES);
        e.alternar();

        var resultado = regras.aplicarMovimento(e, new Posicao(3, 6), new Posicao(3, 4));

        assertEquals(Regras.Resultado.ATACANTE_GANHA, resultado.resultado());
    }
}
