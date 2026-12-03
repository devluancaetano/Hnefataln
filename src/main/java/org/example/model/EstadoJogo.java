package org.example.model;

public final class EstadoJogo {
    private final Tabuleiro tabuleiro;
    private boolean vezDefensores = true; // defesa começa

    public EstadoJogo(Tabuleiro tabuleiro) {
        this.tabuleiro = tabuleiro;
    }

    public Tabuleiro tabuleiro() { return tabuleiro; }
    public boolean vezDefensores() { return vezDefensores; }
    public void alternar() { vezDefensores = !vezDefensores; }
}
