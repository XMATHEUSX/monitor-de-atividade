# Monitor de Atividade

Projeto 2 de Tópicos Avançados em Programação para Dispositivos Móveis (UTFPR, PM46S).
App Android que mede o nível de atividade física durante o dia do desafio.

## O que o app faz

| Requisito do enunciado | Onde está |
| --- | --- |
| Acesso só por login com rede social | Login com Google (Firebase Authentication e Credential Manager) |
| Iniciar o monitoramento, lendo sensores | Tela de monitoramento, com o acelerômetro; a medição continua com a tela apagada |
| Enviar a um servidor remoto, com nome e data/hora | Cloud Firestore, coleção `RegistroAtividade` |
| Listagem do nível de atividade das pessoas (ranking) | Tela de ranking |
| Criar grupos para classificação | Tela de grupos e filtro do ranking por grupo |

## Divisão em três partes

Cada parte tem os seus arquivos. O único arquivo compartilhado é o
`AtividadeRepository.kt`: a parte 2 escreve a função de gravar e a parte 3, a de listar.

| Parte | Quem | Issues | Arquivos (em `app/src/main/java/com/example/monitordeatividade/`) |
| --- | --- | --- | --- |
| 1. Acesso, base e grupos | dev 1 | #6 a #9 | `data/AuthRepository.kt`, `data/GrupoRepository.kt`, `ui/TelaComLoginActivity.kt`, `ui/login/`, `ui/main/`, `ui/grupos/` |
| 2. Monitoramento | dev 2 | #10 a #13 | `sensor/`, `ui/monitoramento/`, `gravarRegistro` em `data/AtividadeRepository.kt` |
| 3. Ranking | dev 3 | #14 a #17 | `ui/ranking/`, `listarTotais` em `data/AtividadeRepository.kt` |

Feito em conjunto (Dia 0): a configuração do Gradle, o `AndroidManifest.xml`,
`data/model/` e `data/FirestoreSchema.kt`.

O histórico do Git segue a mesma divisão: um commit para cada parte.

## Como o código está organizado

- `ui/<tela>/`: uma Activity e um ViewModel por tela. A Activity mostra os dados e
  repassa os cliques; o ViewModel guarda o estado, que assim sobrevive à rotação.
- `data/`: os repositórios, únicos lugares que falam com o Firebase, e
  `FirestoreSchema.kt`, com os nomes de coleções e campos.
- `data/model/`: `Usuario`, `Grupo`, `RegistroAtividade` e `TotalAtividade`.
- `sensor/`: a leitura do acelerômetro, o cálculo do nível e o `MonitoramentoService`,
  que faz a medição em segundo plano.

## Como o nível de movimento é calculado

Parado, o acelerômetro mede só a gravidade (9,81 m/s²), dividida entre os eixos conforme
a posição do aparelho. O movimento de cada leitura é o quanto a intensidade total se
afasta desse valor:

```
movimento = | raiz(x² + y² + z²) - 9,81 |
```

O nível é a média do movimento das leituras de um intervalo de 1 minuto. Ao fim de
cada intervalo, e ao parar, o app envia um registro com o nível, a duração em segundos,
o nome do usuário e a data/hora.

Cada registro vale pontos no ranking:

```
pontos = nível médio × minutos medidos
```

Assim contam tanto a intensidade quanto o tempo: 5 minutos de caminhada valem mais que
5 segundos sacudindo o celular. Junto com o registro, o app soma os pontos no total da
pessoa (coleção `TotalAtividade`), e o ranking lê só esses totais.

Faixas mostradas na tela: Parado (menos de 0,3), Leve (até 1,5), Moderado (até 4,0) e
Intenso (acima disso).

### Monitoramento com a tela apagada

A medição roda num serviço em primeiro plano (`sensor/MonitoramentoService.kt`), não na
tela. Uma Activity só recebe as leituras do sensor enquanto está visível; o serviço
continua com a tela apagada, com o celular no bolso ou com outro app aberto. Em troca, o
Android exige que ele mostre uma notificação fixa, "Monitorando sua atividade", que tem
um botão Parar.

- A tela liga e desliga o serviço e acompanha o resultado pelo `EstadoMonitoramento`.
- O serviço segura um *wake lock* parcial, que mantém o processador acordado com a tela
  apagada.
- No Android 13 ou mais novo, a tela pede a permissão de notificação, como no
  `askNotificationPermission` do Conteúdo 7. Sem ela a medição funciona igual, só não
  aparece a notificação.

Isto vai além do material do professor, que registra o sensor no `onResume` e o libera
no `onPause` da própria Activity. Esse jeito para de medir assim que a tela apaga.

## Dados no Firestore

| Coleção | Código do documento | Campos |
| --- | --- | --- |
| `Usuario` | uid | `uid`, `nome`, `email` (texto) |
| `Grupo` | código do grupo | `codigo`, `nome` (texto) |
| `Participacao` | código do grupo + `_` + uid | `grupoCodigo`, `grupoNome`, `uid`, `nome` (texto) |
| `RegistroAtividade` | uid + `_` + milissegundos da data/hora | `uid`, `nome` (texto), `nivel`, `duracao` em segundos (número), `dataHora` (data/hora) |
| `TotalAtividade` | uid | `uid`, `nome` (texto), `total` de pontos (número) |

## Para rodar

O projeto usa as versões dos projetos do professor: AGP 8.10.1, Kotlin 2.0.21,
Gradle 8.11.1, `compileSdk 36`, `targetSdk 35`, `minSdk 24`.

O projeto Firebase da equipe já existe (`atividade-2027b`) e o `app/google-services.json`
dele está no repositório. O login com Google e o Cloud Firestore (região de São Paulo)
já estão ativados.

1. Descubra o SHA-1 da chave de debug da sua máquina: `./gradlew signingReport`.
2. Mande o SHA-1 para o Matheus cadastrar no projeto Firebase. Sem o SHA-1 de uma
   máquina, o login com Google não funciona no app compilado nela. Não é preciso baixar
   o `google-services.json` de novo depois do cadastro.
3. Abra o projeto no Android Studio e rode em um aparelho com Google Play.

Não é preciso criar a string `default_web_client_id` à mão, como no tutorial: o plugin
`google-services` gera essa string a partir do `google-services.json`.

### Regras do Firestore

As regras publicadas estão no arquivo `firestore.rules`, na raiz do projeto. Em resumo:

- só quem fez login lê ou grava qualquer coisa;
- cada pessoa só grava em nome próprio (o `uid` do documento precisa ser o de quem está
  logado), então ninguém envia registros por outra pessoa nem mexe no total dela;
- registros enviados e grupos criados não podem ser alterados nem apagados.

Elas não vencem, ao contrário do modo de teste, que bloqueia tudo depois de 30 dias.

## Testes

```
./gradlew testDebugUnitTest
```

- `CalculadoraNivelTest`: o cálculo do nível de movimento.
- `RegistroAtividadeTest`: os pontos de cada registro (nível × minutos).
- `CalculadoraRankingTest`: a ordenação do ranking e o filtro por grupo.
