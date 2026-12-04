# CODEX-RPG

RPG de fantasia para terminal, escrito em Java. O projeto começa com a estrutura Maven, seleção das cinco classes e controlador `Jogo` implementado como Singleton.

## Requisitos

- Java 21 ou superior
- Maven 3.9 ou superior

## Executar

```bash
mvn package
java -jar target/codex-rpg-0.1.0-SNAPSHOT.jar
```

## Classes iniciais

| Classe | Vida | Dano | Habilidade temática |
|---|---:|---:|---|
| Mago | 70 | 12 | Bola de Fogo |
| Arqueiro | 90 | 15 | Tiro Preciso |
| Guerreiro | 130 | 14 | Postura Defensiva |
| Monge | 105 | 12 | Meditação |
| Ladino | 85 | 16 | Ataque Furtivo |

## Próximos passos

- Implementar combates por turnos e habilidades especiais.
- Montar uma masmorra curta com encontros e chefe.
- Adicionar testes unitários para as regras de combate.
