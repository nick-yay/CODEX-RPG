package br.com.codexrpg;

public final class Main {
    private Main() {
    }

    public static void main(String[] args) {
        if (args.length > 0 && "--terminal".equalsIgnoreCase(args[0])) {
            Jogo.getInstancia().iniciar();
            return;
        }
        InterfaceGrafica.iniciar();
    }
}
