package org.example.model;

import java.util.List;

public interface Regras {
    enum Resultado { EM_ANDAMENTO, ATACANTE_GANHA, DEFENSOR_GANHA }

    List<Posicao> movimentosLegais(Tabuleiro tabuleiro, Posicao from);
    resultadoMovimento aplicarMovimento(EstadoJogo estado, Posicao from, Posicao to);

    record resultadoMovimento(Resultado resultado) {}
}
