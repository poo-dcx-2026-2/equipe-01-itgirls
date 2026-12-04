# Sistema de Gestao de Biblioteca / Acervo

Projeto incremental da disciplina de Programacao Orientada a Objetos - DCX/CCAE/UFPB.
Equipe 01 - itgirls

---

## Equipe

| Nome | Matricula | GitHub |
|---|---|---|
| Ana Livia Patricio Santos | 20250114384 | anasantos029 |
| Anny Beatriz Lima Gaiao | 20250114366 | annygaiao |
| Bianca Vitoria de Almeida Felix | 20250114007 | biancavitoriaf |

---

## Mapa do Projeto

```
equipe-01-itgirls/
├── docs/
│   ├── modelo.puml
│   └── modelo.png
│
├── src/
│   ├── main/
│   │   └── java/
│   │       └── br/ufpb/dcx/poo/biblioteca/
│   │           ├── Fabrica.java
│   │           │
│   │           ├── contrato/
│   │           │   ├── Interfaces, Views e enumerações
│   │           │   └── excecoes/
│   │           │       └── Exceções do sistema
│   │           │
│   │           ├── inicial/
│   │           │   ├── AcervoEmMemoria.java
│   │           │   ├── BibliotecaInicial.java
│   │           │   ├── ClassificacaoEtaria.java
│   │           │   ├── Emprestimo.java
│   │           │   ├── EmprestimoPorIdadeService.java
│   │           │   ├── EmprestimosEmMemoria.java
│   │           │   ├── EmprestimosNaoImplementados.java
│   │           │   ├── Exemplar.java
│   │           │   ├── FilaDeReservas.java
│   │           │   ├── Item.java
│   │           │   ├── RelatoriosNaoImplementados.java
│   │           │   ├── Reserva.java
│   │           │   ├── Usuario.java
│   │           │   └── UsuariosEmMemoria.java
│   │           │
│   │           └── persistencia/
│   │               ├── ArquivoDeEmprestimos.java
│   │               ├── ArquivoDeExemplares.java
│   │               ├── ArquivoDeItens.java
│   │               ├── ArquivoDeReservas.java
│   │               ├── ArquivoDeUsuarios.java
│   │               ├── DiretorioDeDados.java
│   │               └── Classes auxiliares de leitura e escrita
│   │
│   └── test/
│       └── java/
│           └── br/ufpb/dcx/poo/biblioteca/
│               ├── AcervoTest.java
│               ├── ArquivoDeItensTest.java
│               ├── BuscarPorCodigoTest.java
│               ├── EmprestimosEmMemoriaTest.java
│               ├── FabricaTest.java
│               ├── NovosTestesAcervoTest.java
│               ├── UsuarioTest.java
│               ├── RelatoriosTest.java
│               │
│               └── inicial/
│                   ├── EmprestimoPorIdadeServiceTest.java
│                   └── RelatoriosNaoImplementadosTest.java
│
└── pom.xml
```

---

## Como Executar os Testes

### Pre-requisitos
* Java JDK 17 ou superior.
* Maven instalado (ou suporte a Maven na IDE).

### Linha de Comando (Terminal)
No diretorio raiz do projeto, execute:

```Bash
# Executar todos os testes da suite
mvn test
```


**Status da Suíte:** Todos os 87 testes automatizados foram executados com sucesso, sem falhas, erros ou testes ignorados. A suíte contempla os testes legados da Entrega 1 e os testes desenvolvidos nas entregas seguintes.

### Pela IDE (IntelliJ IDEA)
1. Abra o projeto no IntelliJ IDEA.
2. Navegue ate a pasta src/test/java.
3. Clique com o botao direito sobre a pasta e selecione "Run 'All Tests'".

---

## Justificativa das Colecoes Utilizadas

A escolha das colecoes na classe AcervoEmMemoria considerou a eficiencia das operacoes, a unicidade e a complexidade de busca:

1. **Map<String, Item> itens (HashMap)**:
   - Justificativa: Permite a busca direta de itens pelo seu codigo unico com complexidade O(1) em media, alem de evitar duplicidade no cadastro utilizando o codigo do item como chave.

2. **Map<String, Usuario> usuarios (HashMap)**:
   - Justificativa: Garante acesso instantaneo O(1) aos dados do usuario atraves da sua matricula, facilitando validacoes de cadastro e consultas sem iteracoes desnecessarias.

3. **Map<String, Exemplar> tombosGlobais (HashMap)**:
   - Justificativa: Permite controle e busca direta de exemplares por tombo, tornando a verificacao de duplicidade e o processo de baixa de exemplares mais eficientes.

4. **List<Exemplar> exemplares (ArrayList) dentro de Item**:
   - Justificativa: Utilizado para armazenar a sequencia de exemplares pertencentes a um item especifico. Garante iteracao rapida para contagem de exemplares disponiveis e preserva a ordem de insercao.

---


## Nossa extensão — Restrição por classificação etária

A extensão implementa uma regra de restrição de empréstimos baseada na classificação etária dos exemplares do acervo.

O objetivo é impedir que usuários realizem empréstimos de livros cuja idade mínima recomendada seja superior à idade que possuem. Para isso, o sistema utiliza a data de nascimento cadastrada para calcular a idade do usuário na data do empréstimo e compará-la com a idade mínima exigida pelo exemplar.

### Como utilizar



Para utilizar a extensão, é necessário:

1. Cadastrar o usuário informando sua data de nascimento.
2. Definir a classificação etária do exemplar que será emprestado.
3. Criar e utilizar o serviço `EmprestimoPorIdadeService`, responsável por aplicar a regra de restrição etária.
4. Solicitar o empréstimo informando o tombo do exemplar, a matrícula do usuário e a data do empréstimo.

Antes de realizar o empréstimo, o serviço calcula a idade do usuário na data informada e compara esse valor com a idade mínima exigida pela classificação do exemplar.

Caso o usuário não tenha idade suficiente, o empréstimo é impedido. Caso atenda ao requisito, a solicitação é encaminhada ao serviço original de empréstimos, preservando as regras definidas pelo contrato.


### Classificações disponíveis

- LIVRE — sem idade mínima.
- IDADE_10 — a partir de 10 anos.
- IDADE_12 — a partir de 12 anos.
- IDADE_14 — a partir de 14 anos.
- IDADE_16 — a partir de 16 anos.
- IDADE_18 — a partir de 18 anos.

### Localização da implementação

A extensão foi implementada fora do pacote `contrato`, sem modificar o funcionamento dos métodos definidos pelas interfaces originais.

Principais classes envolvidas:

- `ClassificacaoEtaria.java`: define as classificações e respectivas idades mínimas.
- `EmprestimoPorIdadeService.java`: realiza a validação da idade antes de encaminhar o empréstimo ao serviço original.
- `Usuario.java`: armazena a data de nascimento e calcula a idade.
- `Exemplar.java`: armazena a classificação etária do exemplar.

### Testes

Foram implementados testes automatizados com JUnit 5 para verificar duas situações:

- Bloqueio do empréstimo quando o usuário possui idade inferior à idade mínima exigida.
- Permissão do empréstimo quando o usuário possui idade igual ou superior à idade mínima exigida.

Os testes foram executados com sucesso.

## Relatórios Implementados — Entrega 3

Foram implementados quatro relatórios para permitir a consulta e análise das informações do acervo e dos empréstimos.

### 1. Itens mais emprestados

Método: `itensMaisEmprestados(int n)`

Retorna os itens que possuem a maior quantidade de empréstimos, em ordem decrescente. Em caso de empate, os títulos são organizados em ordem alfabética, desconsiderando diferenças entre letras maiúsculas e minúsculas.

O parâmetro `n` determina a quantidade máxima de itens retornados. Valores menores ou iguais a zero são rejeitados.

### 2. Empréstimos por categoria

Método: `emprestimosPorCategoria()`

Agrupa os empréstimos de acordo com a categoria dos itens, contabilizando a quantidade de empréstimos em cada categoria.

A comparação das categorias desconsidera diferenças entre letras maiúsculas e minúsculas, evitando que categorias escritas de formas diferentes sejam contabilizadas separadamente.

### 3. Usuários com empréstimos atrasados

Método: `usuariosComAtraso(LocalDate data)`

Retorna os usuários que possuem pelo menos um empréstimo em atraso na data informada.

Cada usuário aparece apenas uma vez no resultado, mesmo que possua mais de um empréstimo atrasado. A listagem é organizada pela matrícula do usuário.

A data de consulta não pode ser nula.

### 4. Taxa de ocupação do acervo

Método: `taxaDeOcupacaoDoAcervo()`

Calcula a proporção de exemplares emprestados em relação ao total de exemplares considerados disponíveis para circulação.

Exemplares com status `INDISPONIVEL` não participam do cálculo.

O resultado é retornado como um valor decimal entre 0 e 1. Quando não existem exemplares considerados no cálculo, o método retorna `0.0`.

### Testes dos relatórios

Foram desenvolvidos testes automatizados com JUnit 5 para verificar os resultados dos relatórios, incluindo:

- Agrupamento de categorias iguais e separação de categorias diferentes.
- Ordenação dos itens por quantidade de empréstimos e desempate alfabético.
- Limitação da quantidade de itens retornados.
- Rejeição de parâmetros inválidos.
- Identificação de usuários com empréstimos atrasados.
- Ordenação dos usuários por matrícula e ausência de duplicidades.
- Cálculo da taxa de ocupação, incluindo exemplares indisponíveis e acervo vazio.

Os testes foram executados com sucesso.

## Regras do Projeto

1. **Pacote Contrato**: Mantido congelado conforme diretrizes da disciplina.
2. **Fabrica.novaBiblioteca()**: Mantido para prover instancias limpas do sistema para a execucao das suites de teste.

## Relato do defeito

| Sintoma | Como reproduzir | Causa                                | Teste/Proteção          |
|---------|----------|--------------------------------------|--------------------------------------|
| Quebra de compilação ao restaurar o pacote contrato oficial.   | Sobrescrever a interface `AcervoService` pelo contrato original e executar `mvn test`.  | Métodos de usuários dentro de AcervoEmMemoria que não pertenciam ao contrato oficial. | Separação para UsuariosEmMemoria, remoção dos métodos extras e validação via NovosTestesAcervoTest                           |

