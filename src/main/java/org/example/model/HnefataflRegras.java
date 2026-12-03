package org.example.model;

import java.util.ArrayList;
import java.util.List;

public final class HnefataflRegras implements Regras {

    @Override
    public List<Posicao> movimentosLegais(Tabuleiro b, Posicao from) {
        Celula src = b.celula(from);
        if (src.eVazio()) return List.of();
        Peca peca = src.peca();

        List<Posicao> out = new ArrayList<>();

        var naoPodePararAqui = (java.util.function.Predicate<Celula>) celula -> {
            if (!celula.eVazio()) return false;
            if (peca == Peca.REI) return true;
            return celula.tipo() == TipoQuadrado.NORMAL; // peças comuns não param em trono/canto
        };

        //pela regras que o professor passou, as peças podem passar pela casa do rei, só não podem parar ali

        // esquerda
        for (int x = from.x() - 1; x >= 0; x--) {
            Celula c = b.celula(x, from.y());
            if (!c.eVazio()) break;
            if (naoPodePararAqui.test(c)) out.add(new Posicao(x, from.y()));
            //else break;
        }
        // direita
        for (int x = from.x() + 1; x < Tabuleiro.TAMANHO; x++) {
            Celula c = b.celula(x, from.y());
            if (!c.eVazio()) break;
            if (naoPodePararAqui.test(c)) out.add(new Posicao(x, from.y()));
            //else break;
        }
        // cima
        for (int y = from.y() - 1; y >= 0; y--) {
            Celula c = b.celula(from.x(), y);
            if (!c.eVazio()) break;
            if (naoPodePararAqui.test(c)) out.add(new Posicao(from.x(), y));
            //else break;
        }
        // baixo
        for (int y = from.y() + 1; y < Tabuleiro.TAMANHO; y++) {
            Celula c = b.celula(from.x(), y);
            if (!c.eVazio()) break;
            if (naoPodePararAqui.test(c)) out.add(new Posicao(from.x(), y));
            //else break;
        }
        return out;
    }

    @Override
    public resultadoMovimento aplicarMovimento(EstadoJogo estado, Posicao from, Posicao to) {
        Tabuleiro b = estado.tabuleiro();
        Celula src = b.celula(from);
        Celula dst = b.celula(to);
        Peca movendo = src.peca();

        boolean legal = movimentosLegais(b, from).stream().anyMatch(p -> p.equals(to));
        if (!legal) return new resultadoMovimento(Resultado.EM_ANDAMENTO);

        dst.setPeca(movendo);
        src.setPeca(null);

        if (movendo == Peca.REI && dst.tipo() == TipoQuadrado.QUINAS)
            return new resultadoMovimento(Resultado.DEFENSOR_GANHA);

        capturarAoRedor(b, to, movendo);

        if (eReiCapturado(b))
            return new resultadoMovimento(Resultado.ATACANTE_GANHA);

        estado.alternar();;
        return new resultadoMovimento(Resultado.EM_ANDAMENTO);
    }

    private void capturarAoRedor(Tabuleiro b, Posicao pivot, Peca mover) {
        int[][] DIRS = {{1,0},{-1,0},{0,1},{0,-1}};
        for (int[] d : DIRS) {
            Posicao adj = new Posicao(pivot.x()+d[0], pivot.y()+d[1]);
            Posicao nxt = new Posicao(pivot.x()+2*d[0], pivot.y()+2*d[1]);

            if (!adj.noTabuleiro()) continue;
            Celula cadj = b.celula(adj);
            if (cadj.eVazio()) continue;

            Peca target = cadj.peca();
            if (target == Peca.REI) continue; // rei tratado por regra própria

            boolean eInimigo = (mover.eLadoDefensor() != target.eLadoDefensor());
            if (!eInimigo) continue;

            boolean capturado = false;
            if (nxt.noTabuleiro()) {
                Celula cnxt = b.celula(nxt);
                if (!cnxt.eVazio() && cnxt.peca().eLadoDefensor() == mover.eLadoDefensor()) {
                    capturado = true;
                } else if (cnxt.tipo() == TipoQuadrado.QUINAS || cnxt.tipo() == TipoQuadrado.QUINAS) {
                    capturado = true;
                }
            }else {
                capturado = true;
            }
            if (capturado) cadj.setPeca(null);
        }
    }

    private boolean eReiCapturado(Tabuleiro b) {
        Posicao posicaoRei = null;
        for (int y = 0; y < Tabuleiro.TAMANHO; y++) {
            for (int x = 0; x < Tabuleiro.TAMANHO; x++) {
                Celula c = b.celula(x,y);
                if (!c.eVazio() && c.peca() == Peca.REI) {
                    posicaoRei = new Posicao(x,y); break;
                }
            }
            if (posicaoRei != null) break;
        }
        if (posicaoRei == null) return false;

        int[][] DIRS = {{1,0},{-1,0},{0,1},{0,-1}};
        int bloqueado = 0;
        for (int[] d : DIRS) {
            Posicao adj = new Posicao(posicaoRei.x()+d[0], posicaoRei.y()+d[1]);
            if (!adj.noTabuleiro()) { bloqueado++; continue; }
            Celula c = b.celula(adj);
            if (!c.eVazio()) {
                Peca p = c.peca();
                if (p != Peca.REI && !p.eLadoDefensor()) {
                    bloqueado++;
                }
                else if (c.tipo() == TipoQuadrado.TRONO || c.tipo() == TipoQuadrado.QUINAS) bloqueado++;
            }
        }
        return bloqueado >= 4;
    }
}
