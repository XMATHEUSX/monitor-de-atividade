# Monitor de Atividade

Projeto 2 de Tópicos Avançados em Programação para Dispositivos Móveis (UTFPR, PM46S).
App Android que mede o nível de atividade física durante o dia do desafio.

## O que o app faz

| Requisito do enunciado | Onde está |
| --- | --- |
| Acesso só por login com rede social | Login com Google (Firebase Authentication e Credential Manager) |
| Iniciar o monitoramento, lendo sensores | Tela de monitoramento, com o acelerômetro |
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
| 3. Ranking | dev 3 | #14 a #17 | `ui/ranking/`, `listarRegistros` em `data/AtividadeRepository.kt` |

Feito em conjunto (Dia 0): a configuração do Gradle, o `AndroidManifest.xml`,
`data/model/` e `data/FirestoreSchema.kt`.

O histórico do Git segue a mesma divisão: um commit para cada parte.

## Como o código está organizado

- `ui/<tela>/`: uma Activity e um ViewModel por tela. A Activity mostra os dados e
  repassa os cliques; o ViewModel guarda o estado, que assim sobrevive à rotação.
- `data/`: os repositórios, únicos lugares que falam com o Firebase, e
  `FirestoreSchema.kt`, com os nomes de coleções e campos.
- `data/model/`: `Usuario`, `Grupo` e `RegistroAtividade`.
- `sensor/`: a leitura do acelerômetro e o cálculo do nível.

## Como o nível de movimento é calculado

Parado, o acelerômetro mede só a gravidade (9,81 m/s²), dividida entre os eixos conforme
a posição do aparelho. O movimento de cada leitura é o quanto a intensidade total se
afasta desse valor:

```
movimento = | raiz(x² + y² + z²) - 9,81 |
```

O nível é a média do movimento das leituras de um intervalo de 10 segundos. Ao fim de
cada intervalo, e ao parar, o app envia um registro com o nível, o nome do usuário e a
data/hora. O ranking soma os níveis de cada pessoa, então conta tanto a intensidade
quanto o tempo de monitoramento.

Faixas mostradas na tela: Parado (menos de 0,3), Leve (até 1,5), Moderado (até 4,0) e
Intenso (acima disso).

O monitoramento funciona com a tela de monitoramento aberta; ela mantém a tela do
aparelho ligada enquanto mede.

## Dados no Firestore

| Coleção | Código do documento | Campos |
| --- | --- | --- |
| `Usuario` | uid | `uid`, `nome`, `email` (texto) |
| `Grupo` | código do grupo | `codigo`, `nome` (texto) |
| `Participacao` | código do grupo + `_` + uid | `grupoCodigo`, `grupoNome`, `uid`, `nome` (texto) |
| `RegistroAtividade` | uid + `_` + milissegundos da data/hora | `uid`, `nome` (texto), `nivel` (número), `dataHora` (data/hora) |

## Para rodar

O projeto usa as versões dos projetos do professor: AGP 8.10.1, Kotlin 2.0.21,
Gradle 8.11.1, `compileSdk 36`, `targetSdk 35`, `minSdk 24`.

1. Criar um projeto no [console do Firebase](https://console.firebase.google.com) e
   adicionar um app Android com o pacote `com.example.monitordeatividade`.
2. Cadastrar o SHA-1 da chave de debug de cada pessoa da equipe
   (`./gradlew signingReport`). Sem o SHA-1 de uma máquina, o login com Google não
   funciona no app compilado nela.
3. Em Authentication, ativar o provedor Google. Em Firestore Database, criar o banco.
4. Baixar o `google-services.json` **depois** dos passos 2 e 3 e colocar na pasta `app/`.
5. Abrir o projeto no Android Studio e rodar em um aparelho com Google Play.

Não é preciso criar a string `default_web_client_id` à mão: o plugin `google-services`
gera essa string a partir do `google-services.json`.

### Regras do Firestore

O banco criado em modo de teste libera leitura e escrita por 30 dias e depois bloqueia
tudo. Como todo acesso do app é feito por usuário logado, a regra abaixo não vence e
ainda fecha o banco para quem não fez login:

```
rules_version = '2';
service cloud.firestore {
  match /databases/{database}/documents {
    match /{document=**} {
      allow read, write: if request.auth != null;
    }
  }
}
```

## Testes

```
./gradlew testDebugUnitTest
```

- `CalculadoraNivelTest`: o cálculo do nível de movimento.
- `CalculadoraRankingTest`: a soma por usuário, a ordenação e o filtro por grupo.
