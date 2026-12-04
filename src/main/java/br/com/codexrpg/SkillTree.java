package br.com.codexrpg;

import java.util.ArrayList;
import java.util.List;

public final class SkillTree {
    public enum Efeito { DANO, DEFESA, FOCO, CURA }

    public record Skill(String id, String nome, String ramo, String descricao,
                        int nivelMinimo, String prerequisito, int custo, int poder, Efeito efeito) {
        @Override
        public String toString() {
            return nome + " — " + ramo + " (nível " + nivelMinimo + ")";
        }
    }

    private static final String[][] NOMES = {
            {"Faísca errante", "Fagulha dupla", "Selo de cinzas", "Cometa rubro", "Coração de brasa",
             "Véu de névoa", "Passo espectral", "Prisma errante", "Círculo de refração", "Manto prismático",
             "Leitura de runas", "Pulso arcano", "Fonte interior", "Condutor de éter", "Reservatório vivo",
             "Marca do vazio", "Lança celeste", "Chuva estelar", "Eclipse crescente", "Coroa da aurora"},
            {"Flecha inquieta", "Mira paciente", "Ponta serrilhada", "Chuva oblíqua", "Olho do falcão",
             "Passo entre folhas", "Disparo de cobertura", "Rastro falso", "Rede de corda", "Trilha silenciosa",
             "Pulso firme", "Aljava leve", "Tiro de retorno", "Flecha sinalizadora", "Mira distante",
             "Marca de caça", "Duas penas", "Rajada ascendente", "Última abertura", "Tempestade de penas"},
            {"Golpe de guarda", "Base inabalável", "Avanço de ombro", "Corte de resposta", "Voto de ferro",
             "Braço protegido", "Parede de aço", "Passo do sentinela", "Desafio aberto", "Bastião ambulante",
             "Fôlego de campanha", "Punho pesado", "Quebra-escudo", "Ímpeto de batalha", "Pulso de guerra",
             "Ruptura", "Lâmina veterana", "Contra-ataque", "Última muralha", "Estandarte invicto"},
            {"Palma tranquila", "Respiração funda", "Passo circular", "Punho de maré", "Serenidade firme",
             "Mãos restauradoras", "Pele desperta", "Salto do grou", "Ritmo constante", "Véu interior",
             "Foco sem ruído", "Toque preciso", "Onda de retorno", "Medida perfeita", "Centro imóvel",
             "Caminho aberto", "Punho do trovão", "Dança ascendente", "Equilíbrio total", "Forma iluminada"},
            {"Corte velado", "Mão ligeira", "Veneno de seiva", "Finta curta", "Sombra certeira",
             "Passo sem som", "Bolso oculto", "Saída lateral", "Laço de fio", "Manto de penumbra",
             "Cálculo rápido", "Golpe oportuno", "Pó cegante", "Rota de fuga", "Instinto de risco",
             "Marca da presa", "Lâmina reversa", "Dança de aço", "Segundo disfarce", "Risco calculado"}
    };

    private static final String[][] RAMOS = {
            {"Piromancia", "Dobra", "Condução", "Vazio"},
            {"Precisão", "Mobilidade", "Sobrevivência", "Caçada"},
            {"Ofensiva", "Defesa", "Disciplina", "Veterania"},
            {"Combate", "Sustentação", "Foco", "Harmonia"},
            {"Lâminas", "Subterfúgio", "Preparação", "Execução"}
    };

    private static final Efeito[][] EFEITOS = {
            {Efeito.DANO, Efeito.DEFESA, Efeito.FOCO, Efeito.CURA, Efeito.DANO},
            {Efeito.DANO, Efeito.DEFESA, Efeito.DANO, Efeito.FOCO, Efeito.DANO},
            {Efeito.DANO, Efeito.DEFESA, Efeito.DEFESA, Efeito.CURA, Efeito.DANO},
            {Efeito.DANO, Efeito.CURA, Efeito.DEFESA, Efeito.FOCO, Efeito.CURA},
            {Efeito.DANO, Efeito.FOCO, Efeito.DEFESA, Efeito.DANO, Efeito.DANO}
    };

    private SkillTree() {
    }

    public static List<Skill> para(Classe classe) {
        int classeIndice = classe.ordinal();
        List<Skill> skills = new ArrayList<>(20);
        for (int indice = 0; indice < 20; indice++) {
            int ramoIndice = indice / 5;
            int posto = indice % 5;
            String id = classe.name() + "_" + indice;
            String prerequisito = posto == 0 ? "" : classe.name() + "_" + (indice - 1);
            Efeito efeito = EFEITOS[classeIndice][posto];
            int nivelMinimo = 1 + posto;
            int poder = (efeito == Efeito.DANO ? 14 : 12) + posto * 4;
            int custo = efeito == Efeito.FOCO ? 0 : 6 + posto * 2;
            String descricao = descricao(efeito, poder, custo);
            skills.add(new Skill(id, NOMES[classeIndice][indice], RAMOS[classeIndice][ramoIndice],
                    descricao, nivelMinimo, prerequisito, custo, poder, efeito));
        }
        return List.copyOf(skills);
    }

    public static Skill encontrar(Classe classe, String id) {
        return para(classe).stream().filter(skill -> skill.id().equals(id)).findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Skill não pertence a esta classe."));
    }

    private static String descricao(Efeito efeito, int poder, int custo) {
        return switch (efeito) {
            case DANO -> "Ação ofensiva: causa dano adicional de " + poder + " (custa " + custo + " foco).";
            case DEFESA -> "Prepara uma guarda que reduz o próximo golpe em " + poder + " (custa " + custo + " foco).";
            case FOCO -> "Recupera " + poder + " pontos de foco. Não consome foco.";
            case CURA -> "Recupera até " + poder + " pontos de vida (custa " + custo + " foco).";
        };
    }
}
