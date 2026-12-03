package org.example.view;

import org.example.controller.ControladorJogo;
import org.example.model.*;

import javax.swing.*;
import java.awt.*;
import java.awt.event.KeyEvent;

public final class HnefataflApp {

    private JFrame frame;
    private JLabel turnLabel;
    private PainelTabuleiro painelTabuleiro;
    private ControladorJogo controlador;
    private Regras regras = new HnefataflRegras();

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new HnefataflApp().start());
    }

    /*ciclo de vida*/

    private void start() {
        frame = new JFrame("Hnefatafl (11x11)");
        frame.setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
        frame.setJMenuBar(buildMenuBar());

        // cria primeiro jogo
        novoJogo();

        frame.pack();
        frame.setLocationRelativeTo(null);
        frame.setVisible(true);
    }

    private void novoJogo() {
        EstadoJogo estado = SetupFactory.novoHnefataflJogo();
        controlador = new ControladorJogo(regras, estado);

        // painel do tabuleiro
        painelTabuleiro = new PainelTabuleiro(controlador);

        // handler de resultado → popup + reiniciar
        controlador.setNoResultado(res -> {
            if (res.resultado() == Regras.Resultado.EM_ANDAMENTO) return;
            String msg = switch (res.resultado()) {
                case DEFENSOR_GANHA -> "Vitória da DEFESA! O rei escapou.";
                case ATACANTE_GANHA -> "Vitória do ATAQUE! O rei foi capturado.";
                default -> "";
            };
            int opt = JOptionPane.showOptionDialog(
                    frame, msg + "\nDeseja iniciar um novo jogo?",
                    "Fim de jogo",
                    JOptionPane.YES_NO_OPTION,
                    JOptionPane.INFORMATION_MESSAGE,
                    null, new Object[]{"Novo jogo", "Fechar"}, "Novo jogo"
            );
            if (opt == JOptionPane.YES_OPTION) {
                novoJogo();
            } else {
                frame.setTitle("Hnefatafl — " + (res.resultado() == Regras.Resultado.DEFENSOR_GANHA ? "Defesa venceu" : "Ataque venceu"));
            }
        });

        // conteúdo da janela (HUD + board)
        frame.setContentPane(buildContent(controlador, painelTabuleiro));
        frame.revalidate();
        frame.repaint();
    }

    /*UI*/

    private JMenuBar buildMenuBar() {
        var mb = new JMenuBar();

        var jogo = new JMenu("Jogo");
        jogo.setMnemonic(KeyEvent.VK_J);

        var novo = new JMenuItem("Novo jogo");
        novo.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_N, Toolkit.getDefaultToolkit().getMenuShortcutKeyMaskEx()));
        novo.addActionListener(e -> novoJogo());

        var sair = new JMenuItem("Sair");
        sair.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_Q, Toolkit.getDefaultToolkit().getMenuShortcutKeyMaskEx()));
        sair.addActionListener(e -> frame.dispose());

        jogo.add(novo);
        jogo.addSeparator();
        jogo.add(sair);

        var ajuda = new JMenu("Ajuda");
        var regras = new JMenuItem("Regras (Hnefatafl)");
        regras.addActionListener(e -> JOptionPane.showMessageDialog(frame,
                """
                Hnefatafl — 11×11
                • Rei vence se alcancar um dos 4 cantos.
                • Ataque vence cercando o rei por 4 lados (trono/canto/borda contam).
                • Pecas movem ortogonalmente, sem saltar.
                • Só o rei pode parar no trono e nos cantos (outros podem passar pelo trono).
                """,
                "Regras basicas", JOptionPane.INFORMATION_MESSAGE));
        ajuda.add(regras);

        mb.add(jogo);
        mb.add(ajuda);
        return mb;
    }

    private JPanel buildContent(ControladorJogo controlador, PainelTabuleiro tabuleiro) {
        // barra de status ( tipo vez do jogador)
        turnLabel = new JLabel();
        turnLabel.setBorder(BorderFactory.createEmptyBorder(6, 10, 6, 10));
        turnLabel.setFont(turnLabel.getFont().deriveFont(Font.BOLD));

        // atualiza rótulo periodicamente
        var timer = new Timer(150, e -> {
            String vez = controlador.estado().vezDefensores() ? "DEFESA (rei + defensores)" : "ATAQUE";
            turnLabel.setText("Vez: " + vez);
        });
        timer.start();

        var top = new JPanel(new BorderLayout());
        top.add(turnLabel, BorderLayout.WEST);

        var content = new JPanel(new BorderLayout());
        content.add(top, BorderLayout.NORTH);
        content.add(tabuleiro, BorderLayout.CENTER);
        return content;
    }
}
