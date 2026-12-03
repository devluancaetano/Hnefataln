package org.example.view;

import org.example.controller.ControladorJogo;

import org.example.model.*;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

public final class PainelTabuleiro extends JPanel {

    public static final int TILE = 56;
    private final ControladorJogo controlador;
    private Posicao selected;

    public PainelTabuleiro(ControladorJogo controlador) {
        this.controlador = controlador;
        setPreferredSize(new Dimension(Tabuleiro.TAMANHO * TILE, Tabuleiro.TAMANHO * TILE));
        setBackground(new Color(245, 235, 220)); // “bege madeira”

        addMouseListener(new MouseAdapter() {
            @Override public void mouseClicked(MouseEvent e) {
                int x = e.getX() / TILE;
                int y = e.getY() / TILE;
                Posicao click = new Posicao(x, y);

                if (selected == null) {
                    var celula = controlador.estado().tabuleiro().celula(click);
                    if (!celula.eVazio() && celula.peca().eLadoDefensor() == controlador.estado().vezDefensores()) {
                        selected = click;
                    }
                } else {
                    controlador.play(selected, click);
                    selected = null;
                }
                repaint();
            }
        });

        controlador.setEmAtualizacao(s -> repaint());
    }

    @Override
    protected void paintComponent(Graphics gRaw) {
        super.paintComponent(gRaw);
        Graphics2D g = (Graphics2D) gRaw;
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        // grid + especiais
        for (int y = 0; y < Tabuleiro.TAMANHO; y++) {
            for (int x = 0; x < Tabuleiro.TAMANHO; x++) {
                int cx = x * TILE, cy = y * TILE;
                var cell = controlador.estado().tabuleiro().celula(x,y);

                g.setColor(new Color(139, 69, 19)); // marrom (linhas)
                g.drawRect(cx, cy, TILE, TILE);

                if (cell.tipo() == TipoQuadrado.TRONO) {
                    g.setColor(new Color(210, 210, 210));
                    g.fillRect(cx+4, cy+4, TILE-8, TILE-8);
                } else if (cell.tipo() == TipoQuadrado.QUINAS) {
                    g.setColor(new Color(255, 245, 170));
                    g.fillOval(cx+10, cy+10, TILE-20, TILE-20);
                }
            }
        }

        // seleção + destinos
        if (selected != null) {
            g.setColor(new Color(0,120,0));
            g.setStroke(new BasicStroke(3));
            g.drawRect(selected.x()*TILE+2, selected.y()*TILE+2, TILE-4, TILE-4);

            g.setColor(new Color(0,120,0,80));
            for (var p : controlador.movimentosLegais(selected)) {
                g.fillRect(p.x()*TILE+6, p.y()*TILE+6, TILE-12, TILE-12);
            }
        }

        // peças
        for (int y = 0; y < Tabuleiro.TAMANHO; y++) {
            for (int x = 0; x < Tabuleiro.TAMANHO; x++) {
                var cell = controlador.estado().tabuleiro().celula(x,y);
                if (!cell.eVazio()) {
                    int cx = x*TILE + TILE/2;
                    int cy = y*TILE + TILE/2;

                    switch (cell.peca()) {
                        case REI -> drawPiece(g, cx, cy, new Color(212,175,55)); // dourado
                        case DEFENSORES -> drawPiece(g, cx, cy, new Color(245,245,245)); // claro
                        case ATACANTES -> drawPiece(g, cx, cy, new Color(64,64,64)); // escuro
                    }
                }
            }
        }
    }

    private void drawPiece(Graphics2D g, int cx, int cy, Color color) {
        g.setColor(color);
        g.fillOval(cx-18, cy-18, 36, 36);
        g.setColor(Color.BLACK);
        g.drawOval(cx-18, cy-18, 36, 36);
    }
}
