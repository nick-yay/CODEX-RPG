package br.com.codexrpg;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JCheckBox;
import javax.swing.JLabel;
import javax.swing.JMenuItem;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPopupMenu;
import javax.swing.JScrollPane;
import javax.swing.JSlider;
import javax.swing.JTextArea;
import javax.swing.SwingUtilities;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Container;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridLayout;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

public final class InterfaceGrafica {
    private static final Path ARQUIVO_PARTIDA = Path.of("saves", "partida.txt");
    private static final Color FUNDO = new Color(12, 18, 17);
    private static final Color PAINEL = new Color(20, 30, 27);
    private static final Color VERDE = new Color(153, 231, 174);
    private static final Color AMBAR = new Color(236, 190, 112);
    private static final Font FONTE = new Font(Font.MONOSPACED, Font.PLAIN, 14);

    private final JFrame janela = new JFrame("CODEX RPG");
    private final JPanel conteudo = new JPanel(new BorderLayout(16, 16));
    private final JPanel barraTopo = new JPanel(new BorderLayout());
    private final JTextArea arte = new JTextArea();
    private final JTextArea registro = new JTextArea();
    private final JLabel cabecalho = new JLabel("CODEX RPG  /  HORROR CÓSMICO");
    private final JLabel salaLabel = new JLabel("Escolha uma aventura");
    private final JButton menu = new JButton("☰ MENU");
    private final JButton avancar = new JButton("Avançar ›");
    private final JButton atacar = new JButton("Atacar");
    private final JButton habilidade = new JButton("Habilidade");
    private final JButton pocao = new JButton("Usar poção");
    private final JButton skill = new JButton("Skill");
    private final JButton salvar = new JButton("Salvar e sair");

    private Partida partida;
    private Inimigo inimigo;
    private int tamanhoFonte = 14;
    private boolean altoContraste;

    private InterfaceGrafica() {
        configurarJanela();
        mostrarInicio();
    }

    public static void iniciar() {
        SwingUtilities.invokeLater(() -> new InterfaceGrafica().janela.setVisible(true));
    }

    private void configurarJanela() {
        janela.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        janela.setMinimumSize(new Dimension(900, 620));
        janela.setSize(1080, 720);
        janela.setLocationRelativeTo(null);
        conteudo.setBackground(FUNDO);
        conteudo.setBorder(BorderFactory.createEmptyBorder(20, 24, 20, 24));
        janela.setContentPane(conteudo);
        avancar.addActionListener(evento -> avancarSala());
        atacar.addActionListener(evento -> turno("ataque"));
        habilidade.addActionListener(evento -> turno("habilidade"));
        pocao.addActionListener(evento -> turno("pocao"));
        skill.addActionListener(evento -> turno("skill"));
        salvar.addActionListener(evento -> salvarPartida());
        cabecalho.setForeground(VERDE);
        cabecalho.setFont(new Font(Font.MONOSPACED, Font.BOLD, 18));
        barraTopo.setOpaque(false);
        barraTopo.add(cabecalho, BorderLayout.CENTER);
        menu.setFont(FONTE);
        menu.addActionListener(evento -> abrirMenu());
        menu.setEnabled(false);
        barraTopo.add(menu, BorderLayout.EAST);
        conteudo.add(barraTopo, BorderLayout.NORTH);
    }

    private void mostrarInicio() {
        limparConteudo();
        menu.setEnabled(false);
        JPanel inicio = new JPanel(new BorderLayout(16, 16));
        inicio.setOpaque(false);
        JTextArea titulo = areaTexto();
        titulo.setForeground(VERDE);
        titulo.setFont(new Font(Font.MONOSPACED, Font.BOLD, 19));
        titulo.setText("""
                +----------------------------------+
                |          CODEX RPG              |
                |      HORROR COSMICO             |
                +----------------------------------+

                    /--/           .-.
                   /  /     [*]   (o.o)
                  /---/    / | |    |=|
                    ||    /  /    __|__

                [ UMA AVENTURA EM ASCII ]
                """);
        titulo.setBorder(BorderFactory.createEmptyBorder(35, 20, 35, 20));
        inicio.add(titulo, BorderLayout.CENTER);

        JPanel botoes = new JPanel(new GridLayout(3, 1, 0, 10));
        botoes.setOpaque(false);
        JButton nova = botao("Iniciar nova aventura");
        JButton carregar = botao("Carregar partida");
        JButton sair = botao("Sair");
        nova.addActionListener(evento -> mostrarCriacao());
        carregar.addActionListener(evento -> carregarPartida());
        sair.addActionListener(evento -> janela.dispose());
        botoes.add(nova);
        botoes.add(carregar);
        botoes.add(sair);
        inicio.add(botoes, BorderLayout.SOUTH);
        conteudo.add(inicio, BorderLayout.CENTER);
        conteudo.revalidate();
        conteudo.repaint();
    }

    private void mostrarCriacao() {
        limparConteudo();
        menu.setEnabled(false);
        JPanel painel = new JPanel(new BorderLayout(12, 12));
        painel.setOpaque(false);
        JLabel titulo = rotulo("Escolha sua classe para iniciar a jornada");
        painel.add(titulo, BorderLayout.NORTH);

        JComboBox<Classe> classes = new JComboBox<>(Classe.values());
        classes.setFont(FONTE);
        classes.setBackground(PAINEL);
        classes.setForeground(VERDE);
        JTextArea descricao = areaTexto();
        Runnable atualizarDescricao = () -> {
            Classe classe = (Classe) classes.getSelectedItem();
            if (classe != null) {
                descricao.setText(arteDaClasse(classe) + "\n"
                        + classe.getNome() + "\nVida " + classe.getVidaMaxima()
                        + "   Dano " + classe.getDano() + "\nHabilidade: " + classe.getHabilidade());
            }
        };
        classes.addActionListener(evento -> atualizarDescricao.run());
        atualizarDescricao.run();

        JPanel centro = new JPanel(new BorderLayout(10, 10));
        centro.setOpaque(false);
        centro.add(classes, BorderLayout.NORTH);
        centro.add(new JScrollPane(descricao), BorderLayout.CENTER);
        painel.add(centro, BorderLayout.CENTER);

        JPanel acoes = new JPanel(new GridLayout(1, 2, 10, 0));
        acoes.setOpaque(false);
        JButton comecar = botao("Entrar na masmorra");
        JButton voltar = botao("Voltar");
        comecar.addActionListener(evento -> {
            Classe escolhida = (Classe) classes.getSelectedItem();
            String nome = JOptionPane.showInputDialog(janela, "Nome do personagem", "Aventureiro");
            if (nome == null) return;
            if (nome.isBlank()) nome = "Aventureiro";
            partida = new Partida(new Personagem(nome.trim(), escolhida));
            registro.setText("");
            menu.setEnabled(true);
            abrirSala();
        });
        voltar.addActionListener(evento -> mostrarInicio());
        acoes.add(comecar);
        acoes.add(voltar);
        painel.add(acoes, BorderLayout.SOUTH);
        conteudo.add(painel, BorderLayout.CENTER);
        conteudo.revalidate();
        conteudo.repaint();
    }

    private void abrirSala() {
        limparConteudo();
        construirTelaJogo();
        Sala sala = partida.getSala();
        inimigo = null;
        if (sala.temInimigo() && !partida.isSalaConcluida()) {
            inimigo = Inimigo.daSala(sala);
            escrever("\n" + inimigo.getNome() + " aparece. Vida " + inimigo.getVida() + ".\n");
            partida.getPersonagem().prepararCombate();
        } else if (!sala.temInimigo() && !partida.isSalaConcluida()) {
            eventoDescanso(sala);
        } else if (sala == Sala.BOSS && partida.isSalaConcluida()) {
            escrever("A criatura caiu. A região está livre.\n");
            encerrarAventura(true);
        }
        atualizarTela();
    }

    private void construirTelaJogo() {
        JPanel principal = new JPanel(new BorderLayout(16, 16));
        principal.setOpaque(false);
        JPanel lateral = new JPanel(new BorderLayout(8, 8));
        lateral.setOpaque(false);
        arte.setForeground(AMBAR);
        arte.setBackground(PAINEL);
        arte.setFont(fonteAtual());
        arte.setEditable(false);
        arte.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
        lateral.setPreferredSize(new Dimension(380, 520));
        JScrollPane arteComRolagem = new JScrollPane(arte);
        arteComRolagem.setBorder(BorderFactory.createLineBorder(new Color(64, 107, 81)));
        lateral.add(arteComRolagem, BorderLayout.CENTER);
        principal.add(lateral, BorderLayout.WEST);

        JPanel centro = new JPanel(new BorderLayout(10, 10));
        centro.setOpaque(false);
        salaLabel.setForeground(VERDE);
        salaLabel.setFont(new Font(Font.MONOSPACED, Font.BOLD, tamanhoFonte + 2));
        centro.add(salaLabel, BorderLayout.NORTH);
        registro.setForeground(VERDE);
        registro.setBackground(PAINEL);
        registro.setFont(fonteAtual());
        registro.setEditable(false);
        registro.setLineWrap(true);
        registro.setWrapStyleWord(true);
        registro.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
        centro.add(new JScrollPane(registro), BorderLayout.CENTER);

        JPanel acoes = new JPanel(new GridLayout(2, 4, 8, 8));
        acoes.setOpaque(false);
        JButton inventario = botao("Inventário");
        JButton arvore = botao("Árvore de skills");
        JButton equipamento = botao("Equipar item");
        salvar.setFont(FONTE);
        salvar.setForeground(VERDE);
        salvar.setBackground(PAINEL);
        inventario.addActionListener(evento -> mostrarInventario());
        equipamento.addActionListener(evento -> equiparItem());
        arvore.addActionListener(evento -> mostrarArvoreSkills());
        acoes.add(atacar);
        acoes.add(habilidade);
        acoes.add(pocao);
        acoes.add(skill);
        acoes.add(inventario);
        acoes.add(arvore);
        acoes.add(equipamento);
        acoes.add(avancar);
        centro.add(acoes, BorderLayout.SOUTH);
        principal.add(centro, BorderLayout.CENTER);
        principal.add(salvar, BorderLayout.SOUTH);
        conteudo.add(principal, BorderLayout.CENTER);
    }

    private void turno(String acao) {
        if (inimigo == null || !inimigo.estaVivo()) return;
        Personagem jogador = partida.getPersonagem();
        boolean concluiuTurno = true;
        switch (acao) {
            case "ataque" -> {
                int dano = jogador.atacar();
                inimigo.receberDano(dano);
                escrever("Você ataca e causa " + dano + " de dano.\n");
            }
            case "habilidade" -> concluiuTurno = usarHabilidade(jogador);
            case "skill" -> concluiuTurno = usarSkill(jogador);
            case "pocao" -> {
                concluiuTurno = jogador.usarPocao();
                if (concluiuTurno) escrever("A poção recupera até 35 pontos de vida.\n");
                else escrever("Não há poção disponível ou sua vida já está cheia.\n");
            }
            default -> concluiuTurno = false;
        }
        if (concluiuTurno && inimigo.estaVivo()) {
            turnoInimigo();
        }
        if (!jogador.estaVivo()) {
            escrever("Você caiu na masmorra. A aventura terminou.\n");
            encerrarAventura(false);
        } else if (!inimigo.estaVivo()) {
            vencerCombate();
        }
        atualizarTela();
    }

    private boolean usarHabilidade(Personagem jogador) {
        if (jogador.getClasse() == Classe.MONGE && jogador.getVida() == jogador.getVidaMaxima()) {
            escrever("Sua vida já está cheia. Meditação não é necessária agora.\n");
            return false;
        }
        if (!jogador.usarRecurso()) {
            escrever("Recurso insuficiente para " + jogador.getClasse().getHabilidade() + ".\n");
            return false;
        }
        switch (jogador.getClasse()) {
            case MAGO, ARQUEIRO -> {
                int dano = jogador.getClasse().getDanoHabilidade();
                inimigo.receberDano(dano);
                escrever(jogador.getClasse().getHabilidade() + " causa " + dano + " de dano.\n");
            }
            case GUERREIRO -> {
                jogador.ativarDefesa();
                escrever("Postura Defensiva reduz o próximo golpe recebido.\n");
            }
            case MONGE -> escrever("Meditação recupera " + jogador.curar(30) + " pontos de vida.\n");
            case LADINO -> {
                int dano = jogador.getClasse().getDanoHabilidade() + jogador.getDanoAtaque() / 2;
                inimigo.receberDano(dano);
                escrever("Ataque Furtivo causa " + dano + " de dano.\n");
            }
        }
        return true;
    }

    private void vencerCombate() {
        Personagem jogador = partida.getPersonagem();
        jogador.receberExperiencia(inimigo.getExperiencia());
        jogador.adicionarOuro(inimigo.getOuro());
        jogador.adicionarPontosSkill(inimigo.getPontosSkill());
        escrever("Vitória! +" + inimigo.getExperiencia() + " XP, +" + inimigo.getOuro()
                + " ouro, +" + inimigo.getPontosSkill() + " pontos de skill.\n");
        if (inimigo.getItem() != null) {
            jogador.adicionarItem(inimigo.getItem());
            escrever("Encontrado: " + inimigo.getItem().getNome() + ".\n");
        }
        partida.concluirSala();
        inimigo = null;
        if (partida.getSalaAtual() == Sala.BOSS.ordinal()) {
            encerrarAventura(true);
        }
    }

    private void eventoDescanso(Sala sala) {
        Personagem jogador = partida.getPersonagem();
        jogador.descansar();
        if (sala == Sala.ABRIGO) jogador.adicionarItem(Item.POCAO);
        partida.concluirSala();
        String relato = switch (sala) {
            case PORTAO -> "A maré recua. Você se prepara para seguir o sinal.";
            case ABRIGO -> "O abrigo do faroleiro ainda guarda suprimentos.";
            case FAROL -> "A chama reacendida afasta a névoa por alguns instantes.";
            default -> "O local está quieto o bastante para recuperar forças.";
        };
        escrever(relato + " Vida e foco recuperados.\n");
        if (sala == Sala.ABRIGO) escrever("Uma poção de cura estava escondida no abrigo.\n");
    }

    private void avancarSala() {
        if (!partida.isSalaConcluida()) return;
        if (partida.getSala() == Sala.BOSS) {
            encerrarAventura(true);
            return;
        }
        List<Sala> destinos = partida.getProximasSalas();
        if (destinos.isEmpty()) return;
        Sala destino = destinos.getFirst();
        if (destinos.size() > 1) {
            destino = (Sala) JOptionPane.showInputDialog(janela, "Escolha a rota", "Mapa",
                    JOptionPane.PLAIN_MESSAGE, null, destinos.toArray(), destinos.getFirst());
        }
        if (destino == null || !partida.avancar(destino)) return;
        abrirSala();
    }

    private void atualizarTela() {
        if (partida == null) return;
        Personagem jogador = partida.getPersonagem();
        Sala sala = partida.getSala();
        salaLabel.setText(sala.getNome() + "  /  " + sala.getDescricao());
        arte.setText(arteSala(partida) + "\n"
                + jogador.getNome() + "  Nv." + jogador.getNivel() + "\n"
                + "VIDA  " + barra(jogador.getVida(), jogador.getVidaMaxima()) + " "
                + jogador.getVida() + "/" + jogador.getVidaMaxima() + "\n"
                + "FOCO  " + barra(jogador.getRecurso(), jogador.getRecursoMaximo()) + " "
                + jogador.getRecurso() + "/" + jogador.getRecursoMaximo() + "\n"
                + "XP " + jogador.getExperiencia() + "   OURO " + jogador.getOuro()
                + "\nPONTOS DE SKILL " + jogador.getPontosSkill()
                + (jogador.getTurnosBonusDano() > 0 ? "\nFORÇA +" + jogador.getBonusDanoTemporario()
                + " / " + jogador.getTurnosBonusDano() + " turnos" : "")
                + (jogador.getTurnosBonusDefesa() > 0 ? "\nGUARDA +" + jogador.getBonusDefesaTemporario()
                + " / " + jogador.getTurnosBonusDefesa() + " turnos" : ""));
        boolean emCombate = inimigo != null && inimigo.estaVivo();
        salvar.setEnabled(!emCombate);
        atacar.setEnabled(emCombate);
        habilidade.setEnabled(emCombate);
        pocao.setEnabled(emCombate);
        skill.setEnabled(emCombate && !jogador.getSkillsDesbloqueadas().isEmpty());
        avancar.setEnabled(partida.isSalaConcluida() && sala != Sala.BOSS);
        menu.setEnabled(true);
    }

    private void mostrarInventario() {
        Personagem jogador = partida.getPersonagem();
        StringBuilder texto = new StringBuilder("Ouro: ").append(jogador.getOuro()).append("\n");
        texto.append("Arma: ").append(jogador.getArmaEquipada() == null ? "nenhuma" : jogador.getArmaEquipada().getNome()).append('\n');
        texto.append("Armadura: ").append(jogador.getArmaduraEquipada() == null ? "nenhuma" : jogador.getArmaduraEquipada().getNome()).append("\n\n");
        for (Item item : jogador.getInventario()) {
            texto.append("• ").append(item.getNome()).append(" — ").append(item.getDescricao()).append('\n');
        }
        if (jogador.getInventario().isEmpty()) texto.append("Inventário vazio.");
        Object[] opcoes = {"Usar consumível", "Equipar equipamento", "Fechar"};
        int escolha = JOptionPane.showOptionDialog(janela, texto.toString(), "Inventário",
                JOptionPane.DEFAULT_OPTION, JOptionPane.INFORMATION_MESSAGE, null, opcoes, opcoes[0]);
        if (escolha == 0) usarConsumivelGUI();
        if (escolha == 1) equiparItem();
    }

    private void abrirMenu() {
        JPopupMenu opcoes = new JPopupMenu();
        JMenuItem mapa = new JMenuItem("Mapa e missões");
        JMenuItem inventario = new JMenuItem("Inventário");
        JMenuItem habilidades = new JMenuItem("Habilidades");
        JMenuItem configuracoes = new JMenuItem("Configurações");
        mapa.addActionListener(evento -> mostrarMapa());
        inventario.addActionListener(evento -> mostrarInventario());
        habilidades.addActionListener(evento -> mostrarArvoreSkills());
        configuracoes.addActionListener(evento -> mostrarConfiguracoes());
        opcoes.add(mapa);
        opcoes.add(inventario);
        opcoes.add(habilidades);
        opcoes.addSeparator();
        opcoes.add(configuracoes);
        opcoes.show(menu, 0, menu.getHeight());
    }

    private void mostrarMapa() {
        StringBuilder texto = new StringBuilder("MAPA DE MISSÕES\n\n")
                .append(Sala.mapaAscii(partida.getCaminho())).append("\n\n");
        for (Sala sala : partida.getCaminho()) {
            texto.append("[x] ").append(sala.getNome()).append(" — ").append(sala.getDescricao()).append('\n');
        }
        texto.append("\nLocal atual: ").append(partida.getSala().getNome());
        texto.append("\n\nPróximas rotas\n");
        for (Sala destino : partida.getProximasSalas()) {
            texto.append("[ ] ").append(destino.getNome()).append(" — ").append(destino.getDescricao()).append('\n');
        }
        JOptionPane.showMessageDialog(janela, new JScrollPane(areaComTexto(texto.toString())),
                "Mapa e missões", JOptionPane.INFORMATION_MESSAGE);
        if (!partida.isSalaConcluida() || partida.getProximasSalas().isEmpty()) return;
        List<Sala> destinos = partida.getProximasSalas();
        Sala destino = destinos.getFirst();
        if (destinos.size() > 1) {
            destino = (Sala) JOptionPane.showInputDialog(janela, "Escolha um destino", "Seguir rota",
                    JOptionPane.PLAIN_MESSAGE, null, destinos.toArray(), destinos.getFirst());
        } else {
            int seguir = JOptionPane.showConfirmDialog(janela, "Seguir para " + destino.getNome() + "?",
                    "Mapa", JOptionPane.YES_NO_OPTION);
            if (seguir != JOptionPane.YES_OPTION) return;
        }
        if (destino != null && partida.avancar(destino)) abrirSala();
    }

    private void mostrarConfiguracoes() {
        JPanel painel = new JPanel(new BorderLayout(8, 8));
        JSlider tamanho = new JSlider(12, 22, tamanhoFonte);
        tamanho.setMajorTickSpacing(2);
        tamanho.setPaintTicks(true);
        tamanho.setPaintLabels(true);
        JCheckBox contraste = new JCheckBox("Alto contraste", altoContraste);
        contraste.setOpaque(false);
        painel.add(new JLabel("Tamanho da fonte"), BorderLayout.NORTH);
        painel.add(tamanho, BorderLayout.CENTER);
        painel.add(contraste, BorderLayout.SOUTH);
        int resultado = JOptionPane.showConfirmDialog(janela, painel, "Configurações da interface",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (resultado == JOptionPane.OK_OPTION) {
            tamanhoFonte = tamanho.getValue();
            altoContraste = contraste.isSelected();
            aplicarConfiguracoes();
        }
    }

    private void aplicarConfiguracoes() {
        Font fonte = fonteAtual();
        arte.setFont(fonte);
        registro.setFont(fonte);
        salaLabel.setFont(new Font(Font.MONOSPACED, Font.BOLD, tamanhoFonte + 2));
        cabecalho.setFont(new Font(Font.MONOSPACED, Font.BOLD, tamanhoFonte + 4));
        menu.setFont(fonte);
        Color texto = altoContraste ? Color.WHITE : VERDE;
        Color fundo = altoContraste ? Color.BLACK : PAINEL;
        aplicarTema(conteudo, fonte, texto, fundo);
        arte.setForeground(altoContraste ? Color.YELLOW : AMBAR);
        salaLabel.setFont(new Font(Font.MONOSPACED, Font.BOLD, tamanhoFonte + 2));
        cabecalho.setFont(new Font(Font.MONOSPACED, Font.BOLD, tamanhoFonte + 4));
        conteudo.setBackground(altoContraste ? Color.BLACK : FUNDO);
        janela.repaint();
    }

    private void aplicarTema(Container container, Font fonte, Color texto, Color fundo) {
        for (Component componente : container.getComponents()) {
            if (componente instanceof JButton botao) {
                botao.setFont(fonte);
                botao.setForeground(texto);
                botao.setBackground(fundo);
            } else if (componente instanceof JTextArea area) {
                area.setFont(fonte);
                area.setForeground(texto);
                area.setBackground(fundo);
            } else if (componente instanceof JLabel label) {
                label.setFont(fonte);
                label.setForeground(texto);
            }
            if (componente instanceof Container filho) aplicarTema(filho, fonte, texto, fundo);
        }
    }

    private void usarConsumivelGUI() {
        List<Item> itens = partida.getPersonagem().getConsumiveis();
        if (itens.isEmpty()) {
            escrever("Você não carrega consumíveis.\n");
            return;
        }
        Item item = (Item) JOptionPane.showInputDialog(janela, "Escolha um consumível", "Usar item",
                JOptionPane.PLAIN_MESSAGE, null, itens.toArray(), itens.get(0));
        if (item == null) return;
        if (!partida.getPersonagem().usarConsumivel(item)) {
            escrever("Este consumível não pode ser usado agora.\n");
            return;
        }
        escrever("Usado: " + item.getNome() + ". " + item.getDescricao() + "\n");
        if (inimigo != null && inimigo.estaVivo()) {
            turnoInimigo();
            if (!partida.getPersonagem().estaVivo()) encerrarAventura(false);
        }
        atualizarTela();
    }

    private void turnoInimigo() {
        if (inimigo == null || !inimigo.estaVivo()) return;
        Personagem jogador = partida.getPersonagem();
        int dano = jogador.defender(inimigo.getDano());
        jogador.receberDano(dano);
        escrever(inimigo.getNome() + " ataca e causa " + dano + " de dano.\n");
    }

    private void mostrarArvoreSkills() {
        Personagem jogador = partida.getPersonagem();
        List<SkillTree.Skill> skills = SkillTree.para(jogador.getClasse());
        StringBuilder texto = new StringBuilder("Pontos disponíveis: ").append(jogador.getPontosSkill()).append("\n\n");
        for (SkillTree.Skill skill : skills) {
            String estado = jogador.temSkill(skill.id()) ? "[OK]" : "[ ]";
            texto.append(estado).append(" Nv.").append(skill.nivelMinimo()).append(" ")
                    .append(skill.ramo()).append(" / ").append(skill.nome()).append(" — ")
                    .append(skill.descricao()).append('\n');
        }
        JOptionPane.showMessageDialog(janela, new JScrollPane(areaComTexto(texto.toString())),
                "Árvore de skills: " + jogador.getClasse().getNome(), JOptionPane.INFORMATION_MESSAGE);
        SkillTree.Skill[] desbloqueaveis = skills.stream().filter(skill -> !jogador.temSkill(skill.id()))
                .toArray(SkillTree.Skill[]::new);
        if (desbloqueaveis.length == 0 || jogador.getPontosSkill() == 0) return;
        SkillTree.Skill escolhida = (SkillTree.Skill) JOptionPane.showInputDialog(janela,
                "Escolha uma skill para tentar desbloquear", "Desbloquear skill",
                JOptionPane.PLAIN_MESSAGE, null, desbloqueaveis, desbloqueaveis[0]);
        if (escolhida == null) return;
        if (jogador.desbloquearSkill(escolhida)) {
            escrever("Skill desbloqueada: " + escolhida.nome() + ".\n");
        } else {
            JOptionPane.showMessageDialog(janela,
                    "Requer nível " + escolhida.nivelMinimo() + ", a skill anterior do ramo e um ponto disponível.",
                    "Pré-requisito pendente", JOptionPane.INFORMATION_MESSAGE);
        }
        atualizarTela();
    }

    private JTextArea areaComTexto(String texto) {
        JTextArea area = areaTexto();
        area.setText(texto);
        return area;
    }

    private boolean usarSkill(Personagem jogador) {
        List<SkillTree.Skill> desbloqueadas = SkillTree.para(jogador.getClasse()).stream()
                .filter(skill -> jogador.temSkill(skill.id())).toList();
        if (desbloqueadas.isEmpty()) {
            escrever("Desbloqueie skills na árvore para usá-las.\n");
            return false;
        }
        SkillTree.Skill escolhida = (SkillTree.Skill) JOptionPane.showInputDialog(janela,
                "Escolha uma skill", "Usar skill", JOptionPane.PLAIN_MESSAGE,
                null, desbloqueadas.toArray(), desbloqueadas.get(0));
        if (escolhida == null) return false;
        int resultado = jogador.ativarSkill(escolhida);
        if (resultado < 0) {
            escrever("Foco insuficiente para " + escolhida.nome() + ".\n");
            return false;
        }
        switch (escolhida.efeito()) {
            case DANO -> {
                inimigo.receberDano(resultado);
                escrever(escolhida.nome() + " causa " + resultado + " de dano.\n");
            }
            case DEFESA -> escrever(escolhida.nome() + " reduz o próximo golpe em " + resultado + ".\n");
            case FOCO -> escrever(escolhida.nome() + " recupera " + resultado + " de foco.\n");
            case CURA -> escrever(escolhida.nome() + " recupera " + resultado + " de vida.\n");
        }
        return true;
    }

    private void equiparItem() {
        List<Item> equipamentos = partida.getPersonagem().getEquipaveis();
        if (equipamentos.isEmpty()) {
            escrever("Você não tem equipamentos para usar.\n");
            return;
        }
        Item escolhido = (Item) JOptionPane.showInputDialog(janela, "Escolha o equipamento", "Equipar",
                JOptionPane.PLAIN_MESSAGE, null, equipamentos.toArray(), equipamentos.getFirst());
        if (escolhido != null && partida.getPersonagem().equipar(escolhido)) {
            escrever("Equipado: " + escolhido.getNome() + ".\n");
            atualizarTela();
        }
    }

    private void salvarPartida() {
        try {
            Files.createDirectories(ARQUIVO_PARTIDA.getParent());
            partida.salvar(ARQUIVO_PARTIDA);
            mostrarInicio();
        } catch (IOException erro) {
            JOptionPane.showMessageDialog(janela, "Não foi possível salvar: " + erro.getMessage(),
                    "Erro ao salvar", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void carregarPartida() {
        try {
            partida = Partida.carregar(ARQUIVO_PARTIDA);
            menu.setEnabled(true);
            abrirSala();
        } catch (IOException | IllegalArgumentException erro) {
            JOptionPane.showMessageDialog(janela, "Não foi possível carregar: " + erro.getMessage(),
                    "Sem partida disponível", JOptionPane.INFORMATION_MESSAGE);
        }
    }

    private void encerrarAventura(boolean venceu) {
        try {
            Files.deleteIfExists(ARQUIVO_PARTIDA);
        } catch (IOException ignored) {
            // O resultado da campanha continua válido mesmo se a limpeza falhar.
        }
        if (venceu) escrever("\nA masmorra foi vencida. A região está livre!\n");
        atacar.setEnabled(false);
        habilidade.setEnabled(false);
        pocao.setEnabled(false);
        skill.setEnabled(false);
        avancar.setEnabled(false);
        menu.setEnabled(false);
        JButton voltar = botao("Voltar ao início");
        voltar.addActionListener(evento -> mostrarInicio());
        JPanel rodape = new JPanel(new BorderLayout());
        rodape.setOpaque(false);
        rodape.add(voltar, BorderLayout.EAST);
        conteudo.add(rodape, BorderLayout.SOUTH);
        conteudo.revalidate();
    }

    private String arteSala(Partida partida) {
        Sala sala = partida.getSala();
        String asciiInimigo = inimigo == null ? "" : "\n\n" + inimigo.getArte();
        return sala.getArte() + asciiInimigo + "\n\nMAPA\n" + Sala.mapaAscii(partida.getCaminho()) + "\n\nROTA\n"
                + partida.getCaminho().stream().map(Sala::getNome).collect(java.util.stream.Collectors.joining(" > "))
                + "\n\nSAÍDAS\n" + sala.getProximas().stream().map(Sala::getNome)
                .collect(java.util.stream.Collectors.joining(" / "));
    }

    private String barra(int valor, int maximo) {
        int preenchido = maximo == 0 ? 0 : valor * 10 / maximo;
        return "[" + "#".repeat(preenchido) + ".".repeat(10 - preenchido) + "]";
    }

    private String arteDaClasse(Classe classe) {
        return switch (classe) {
            case MAGO -> """
                    |\\
                   ( *)
                    /|\\
                     |
                    """;
            case ARQUEIRO -> """
                    o
                   /|==>
                   / \\
                    """;
            case GUERREIRO -> """
                   [ o ]
                    /|\\
                   _/ \\_
                    """;
            case MONGE -> """
                    _O_
                   / | \\
                     / \\
                    """;
            case LADINO -> """
                    .-.
                   (o o)
                    |=|
                   /   \\
                    """;
        };
    }

    private void escrever(String texto) {
        registro.append(texto);
        registro.setCaretPosition(registro.getDocument().getLength());
    }

    private void limparConteudo() {
        conteudo.removeAll();
        conteudo.add(barraTopo, BorderLayout.NORTH);
        conteudo.setBackground(FUNDO);
    }

    private JTextArea areaTexto() {
        JTextArea area = new JTextArea();
        area.setEditable(false);
        area.setLineWrap(false);
        area.setFont(fonteAtual());
        area.setForeground(altoContraste ? Color.WHITE : VERDE);
        area.setBackground(altoContraste ? Color.BLACK : PAINEL);
        area.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
        return area;
    }

    private JLabel rotulo(String texto) {
        JLabel rotulo = new JLabel(texto);
        rotulo.setForeground(VERDE);
        rotulo.setFont(fonteAtual());
        return rotulo;
    }

    private JButton botao(String texto) {
        JButton botao = new JButton(texto);
        botao.setFont(fonteAtual());
        botao.setForeground(altoContraste ? Color.WHITE : VERDE);
        botao.setBackground(altoContraste ? Color.BLACK : PAINEL);
        botao.setFocusPainted(false);
        botao.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(64, 107, 81)),
                BorderFactory.createEmptyBorder(9, 12, 9, 12)));
        return botao;
    }

    private Font fonteAtual() { return new Font(Font.MONOSPACED, Font.PLAIN, tamanhoFonte); }
}
