package br.com.codexrpg;

import java.util.Scanner;

public final class Jogo {
    private static final Jogo INSTANCIA = new Jogo();
    private final Scanner entrada = new Scanner(System.in);

    private Jogo() {
    }

    public static Jogo getInstancia() {
        return INSTANCIA;
    }

    public void iniciar() {
        System.out.println("==============================");
        System.out.println("       CODEX RPG - ALPHA      ");
        System.out.println("==============================");
        System.out.println("       /\\                 ");
        System.out.println("      /  \\    [*]          ");
        System.out.println("     /____\\  /|\\          ");
        System.out.println("       ||     / \\          ");

        boolean executando = true;
        while (executando) {
            System.out.println("\n1. Nova aventura\n2. Sair");
            String opcao = lerOpcao();
            if ("1".equals(opcao)) {
                iniciarAventura();
            } else if ("2".equals(opcao)) {
                executando = false;
            } else {
                System.out.println("Escolha 1 ou 2.");
            }
        }
        System.out.println("Até a próxima aventura!");
    }

    private void iniciarAventura() {
        Classe[] classes = Classe.values();
        System.out.println("\nEscolha sua classe:");
        for (int i = 0; i < classes.length; i++) {
            Classe classe = classes[i];
            System.out.printf("%d. %s | Vida %d | Dano %d | %s%n",
                    i + 1, classe.getNome(), classe.getVidaMaxima(), classe.getDano(), classe.getHabilidade());
        }
        int escolha = lerNumero(1, classes.length);
        Personagem jogador = new Personagem(classes[escolha - 1]);
        System.out.printf("\n%s entra na masmorra com %d de vida.%n",
                jogador.getClasse().getNome(), jogador.getVida());
        System.out.println("A primeira aventura e os combates serão implementados na próxima etapa.");
    }

    private String lerOpcao() {
        if (!entrada.hasNextLine()) {
            return "2";
        }
        return entrada.nextLine().trim();
    }

    private int lerNumero(int minimo, int maximo) {
        while (true) {
            String valor = lerOpcao();
            try {
                int numero = Integer.parseInt(valor);
                if (numero >= minimo && numero <= maximo) {
                    return numero;
                }
            } catch (NumberFormatException ignored) {
                // Mostra a mesma orientação para valores fora do menu.
            }
            System.out.printf("Digite um número entre %d e %d.%n", minimo, maximo);
        }
    }
}
