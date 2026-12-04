
package br.ufpb.dcx.poo.biblioteca;

import br.ufpb.dcx.poo.biblioteca.contrato.Biblioteca;
import br.ufpb.dcx.poo.biblioteca.contrato.ItemView;
import br.ufpb.dcx.poo.biblioteca.contrato.UsuarioView;
import br.ufpb.dcx.poo.biblioteca.contrato.excecoes.DadosInvalidosException;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class RelatoriosTest {

    private Biblioteca biblioteca;

    @BeforeEach
    void criarBiblioteca() {
        biblioteca = Fabrica.novaBiblioteca();
    }

    @Test
    @DisplayName("agrupa empréstimos de categorias iguais ignorando maiúsculas")
    void agrupaEmprestimosPorCategoria() throws Exception {

        // Cadastra dois itens com a mesma categoria,
        // mas escritos de formas diferentes.
        biblioteca.acervo().cadastrarItem(
                "L001", "Clean Code", "Robert Martin", "Programação", 2008
        );

        biblioteca.acervo().cadastrarItem(
                "L002", "Java Efetivo", "Joshua Bloch", "PROGRAMAÇÃO", 2018
        );

        // Adiciona um exemplar para cada item.
        biblioteca.acervo().adicionarExemplar("L001", "T001");
        biblioteca.acervo().adicionarExemplar("L002", "T002");

        // Cadastra um usuário.
        biblioteca.usuarios().cadastrarUsuario("U001", "Maria");

        // Realiza os dois empréstimos.
        biblioteca.emprestimos().emprestar("T001", "U001",
                LocalDate.of(2026, 12, 1));

        biblioteca.emprestimos().emprestar("T002", "U001",
                LocalDate.of(2026, 12, 1));

        // Executa o relatório.
        Map<String, Long> resultado =
                biblioteca.relatorios().emprestimosPorCategoria();

        // Verifica o resultado esperado.
        assertEquals(Map.of("programação", 2L), resultado);
    }

    @Test
    @DisplayName("separa empréstimos de categorias diferentes")
    void separaEmprestimosPorCategoriasDiferentes() throws Exception {

        // Cadastra dois itens de categorias diferentes.
        biblioteca.acervo().cadastrarItem(
                "L003", "Algoritmos", "Cormen", "Programação", 2009
        );

        biblioteca.acervo().cadastrarItem(
                "L004", "História do Brasil", "Boris Fausto", "História", 2012
        );

        // Adiciona um exemplar para cada item.
        biblioteca.acervo().adicionarExemplar("L003", "T003");
        biblioteca.acervo().adicionarExemplar("L004", "T004");

        // Cadastra um usuário.
        biblioteca.usuarios().cadastrarUsuario("U002", "João");

        // Realiza os empréstimos.
        biblioteca.emprestimos().emprestar(
                "T003", "U002", LocalDate.of(2026, 12, 2)
        );

        biblioteca.emprestimos().emprestar(
                "T004", "U002", LocalDate.of(2026, 12, 2)
        );

        // Executa o relatório.
        Map<String, Long> resultado =
                biblioteca.relatorios().emprestimosPorCategoria();

        // Verifica o resultado esperado.
        assertEquals(
                Map.of("programação", 1L, "história", 1L),
                resultado
        );
    }

    @Test
    @DisplayName("ordena itens pela quantidade de empréstimos")
    void ordenaItensMaisEmprestados() throws Exception {

        // Cadastra os itens.
        biblioteca.acervo().cadastrarItem(
                "L005", "Clean Code", "Robert Martin", "Programação", 2008
        );

        biblioteca.acervo().cadastrarItem(
                "L006", "Algoritmos", "Cormen", "Programação", 2009
        );

        // Adiciona dois exemplares ao primeiro item
        // e um exemplar ao segundo.
        biblioteca.acervo().adicionarExemplar("L005", "T005");
        biblioteca.acervo().adicionarExemplar("L005", "T006");
        biblioteca.acervo().adicionarExemplar("L006", "T007");

        // Cadastra três usuários.
        biblioteca.usuarios().cadastrarUsuario("U005", "Maria");
        biblioteca.usuarios().cadastrarUsuario("U006", "João");
        biblioteca.usuarios().cadastrarUsuario("U007", "Ana");

        // Realiza os empréstimos.
        biblioteca.emprestimos().emprestar(
                "T005", "U005", LocalDate.of(2026, 12, 3)
        );

        biblioteca.emprestimos().emprestar(
                "T006", "U006", LocalDate.of(2026, 12, 3)
        );

        biblioteca.emprestimos().emprestar(
                "T007", "U007", LocalDate.of(2026, 12, 3)
        );

        // Executa o relatório, solicitando os dois primeiros itens.
        List<ItemView> resultado =
                biblioteca.relatorios().itensMaisEmprestados(2);

        // Verifica a ordem dos itens.
        assertEquals(
                List.of("L005", "L006"),
                resultado.stream().map(ItemView::codigo).toList()
        );
    }

    @Test
    @DisplayName("desempata itens pela ordem alfabética do título")
    void desempataItensPeloTitulo() throws Exception {

        // Cadastra dois itens com títulos diferentes.
        biblioteca.acervo().cadastrarItem(
                "L008", "Java Efetivo", "Joshua Bloch", "Programação", 2018
        );

        biblioteca.acervo().cadastrarItem(
                "L009", "algoritmos", "Cormen", "Programação", 2009
        );

        // Adiciona um exemplar para cada item.
        biblioteca.acervo().adicionarExemplar("L008", "T008");
        biblioteca.acervo().adicionarExemplar("L009", "T009");

        // Cadastra dois usuários.
        biblioteca.usuarios().cadastrarUsuario("U008", "Maria");
        biblioteca.usuarios().cadastrarUsuario("U009", "João");

        // Realiza um empréstimo de cada item.
        biblioteca.emprestimos().emprestar(
                "T008", "U008", LocalDate.of(2026, 12, 3)
        );

        biblioteca.emprestimos().emprestar(
                "T009", "U009", LocalDate.of(2026, 12, 3)
        );

        // Executa o relatório.
        List<ItemView> resultado =
                biblioteca.relatorios().itensMaisEmprestados(2);

        // Verifica a ordem alfabética.
        assertEquals(
                List.of("L009", "L008"),
                resultado.stream().map(ItemView::codigo).toList()
        );
    }

    @Test
    @DisplayName("retorna somente a quantidade de itens solicitada")
    void limitaQuantidadeDeItensRetornados() throws Exception {

        // Cadastra três itens.
        biblioteca.acervo().cadastrarItem(
                "L010", "Clean Code", "Robert Martin", "Programação", 2008
        );

        biblioteca.acervo().cadastrarItem(
                "L011", "Algoritmos", "Cormen", "Programação", 2009
        );

        biblioteca.acervo().cadastrarItem(
                "L012", "Java Efetivo", "Joshua Bloch", "Programação", 2018
        );

        // Adiciona um exemplar para cada item.
        biblioteca.acervo().adicionarExemplar("L010", "T010");
        biblioteca.acervo().adicionarExemplar("L011", "T011");
        biblioteca.acervo().adicionarExemplar("L012", "T012");

        // Cadastra usuários.
        biblioteca.usuarios().cadastrarUsuario("U010", "Maria");
        biblioteca.usuarios().cadastrarUsuario("U011", "João");
        biblioteca.usuarios().cadastrarUsuario("U012", "Ana");

        // Realiza um empréstimo de cada item.
        biblioteca.emprestimos().emprestar(
                "T010", "U010", LocalDate.of(2026, 12, 3)
        );

        biblioteca.emprestimos().emprestar(
                "T011", "U011", LocalDate.of(2026, 12, 3)
        );

        biblioteca.emprestimos().emprestar(
                "T012", "U012", LocalDate.of(2026, 12, 3)
        );

        // Solicita somente dois resultados.
        List<ItemView> resultado =
                biblioteca.relatorios().itensMaisEmprestados(2);

        // Verifica a quantidade retornada.
        assertEquals(2, resultado.size());
    }

    @ParameterizedTest
    @ValueSource(ints = {0, -1})
    void rejeitaQuantidadeInvalida(int n) {
        assertThrows(
                DadosInvalidosException.class,
                () -> biblioteca.relatorios().itensMaisEmprestados(n)
        );
    }

    @ParameterizedTest
    @CsvSource({
            "2026-12-03, 0",
            "2026-12-04, 0",
            "2026-12-05, 1"
    })
    @DisplayName("identifica usuários com atraso conforme a data de consulta")
    void identificaAtrasoConformeData(String data, int quantidadeEsperada)
            throws Exception {

        biblioteca.acervo().cadastrarItem(
                "L030", "Clean Code", "Robert Martin", "Programação", 2008
        );

        biblioteca.acervo().adicionarExemplar("L030", "T030");

        biblioteca.usuarios().cadastrarUsuario("U030", "Maria");

        // Empréstimo realizado em 20/11/2026.
        // Com prazo de 14 dias, vence em 04/12/2026.
        biblioteca.emprestimos().emprestar(
                "T030", "U030", LocalDate.of(2026, 11, 20)
        );

        List<UsuarioView> resultado =
                biblioteca.relatorios().usuariosComAtraso(
                        LocalDate.parse(data)
                );

        assertEquals(quantidadeEsperada, resultado.size());
    }

    @Test
    @DisplayName("não retorna itens que nunca foram emprestados")
    void naoRetornaItensSemEmprestimos() throws Exception {

        // Cadastra três itens.
        biblioteca.acervo().cadastrarItem(
                "L013", "Clean Code", "Robert Martin", "Programação", 2008
        );

        biblioteca.acervo().cadastrarItem(
                "L014", "Algoritmos", "Cormen", "Programação", 2009
        );

        biblioteca.acervo().cadastrarItem(
                "L015", "Java Efetivo", "Joshua Bloch", "Programação", 2018
        );

        // Adiciona um exemplar para cada item.
        biblioteca.acervo().adicionarExemplar("L013", "T013");
        biblioteca.acervo().adicionarExemplar("L014", "T014");
        biblioteca.acervo().adicionarExemplar("L015", "T015");

        // Cadastra dois usuários.
        biblioteca.usuarios().cadastrarUsuario("U013", "Maria");
        biblioteca.usuarios().cadastrarUsuario("U014", "João");

        // Realiza empréstimos de apenas dois itens.
        biblioteca.emprestimos().emprestar(
                "T013", "U013", LocalDate.of(2026, 12, 3)
        );

        biblioteca.emprestimos().emprestar(
                "T014", "U014", LocalDate.of(2026, 12, 3)
        );

        // Executa o relatório.
        List<ItemView> resultado =
                biblioteca.relatorios().itensMaisEmprestados(10);

        // Verifica se somente dois itens foram retornados.
        assertEquals(
                List.of("L014", "L013"),
                resultado.stream().map(ItemView::codigo).toList()
        );
    }

    @Test
    @DisplayName("retorna usuário que possui empréstimo atrasado")
    void retornaUsuarioComEmprestimoAtrasado() throws Exception {

        // Cadastra um item.
        biblioteca.acervo().cadastrarItem(
                "L020", "Clean Code", "Robert Martin", "Programação", 2008
        );

        // Adiciona um exemplar.
        biblioteca.acervo().adicionarExemplar("L020", "T020");

        // Cadastra um usuário.
        biblioteca.usuarios().cadastrarUsuario("U020", "Maria");

        // Realiza o empréstimo.
        biblioteca.emprestimos().emprestar(
                "T020", "U020", LocalDate.of(2026, 11, 1)
        );

        // Consulta o relatório depois da data prevista de devolução.
        List<UsuarioView> resultado =
                biblioteca.relatorios().usuariosComAtraso(
                        LocalDate.of(2026, 12, 4)
                );

        // Verifica se Maria aparece no resultado.
        assertEquals(
                List.of("U020"),
                resultado.stream().map(UsuarioView::matricula).toList()
        );
    }

    @Test
    @DisplayName("não retorna usuário cujo empréstimo está dentro do prazo")
    void naoRetornaUsuarioSemAtraso() throws Exception {

        // Cadastra um item.
        biblioteca.acervo().cadastrarItem(
                "L021", "Java Efetivo", "Joshua Bloch", "Programação", 2018
        );

        // Adiciona um exemplar.
        biblioteca.acervo().adicionarExemplar("L021", "T021");

        // Cadastra um usuário.
        biblioteca.usuarios().cadastrarUsuario("U021", "João");

        // Realiza o empréstimo.
        biblioteca.emprestimos().emprestar(
                "T021", "U021", LocalDate.of(2026, 12, 2)
        );

        // Consulta o relatório antes da data prevista de devolução.
        List<UsuarioView> resultado =
                biblioteca.relatorios().usuariosComAtraso(
                        LocalDate.of(2026, 12, 3)
                );

        // Verifica se nenhum usuário foi retornado.
        assertEquals(0, resultado.size());
    }

    @Test
    @DisplayName("não repete usuário com mais de um empréstimo atrasado")
    void naoRepeteUsuarioComMultiplosAtrasos() throws Exception {

        // Cadastra dois itens.
        biblioteca.acervo().cadastrarItem(
                "L022", "Clean Code", "Robert Martin", "Programação", 2008
        );

        biblioteca.acervo().cadastrarItem(
                "L023", "Java Efetivo", "Joshua Bloch", "Programação", 2018
        );

        // Adiciona os exemplares.
        biblioteca.acervo().adicionarExemplar("L022", "T022");
        biblioteca.acervo().adicionarExemplar("L023", "T023");

        // Cadastra um único usuário.
        biblioteca.usuarios().cadastrarUsuario("U022", "Maria");

        // Realiza dois empréstimos para a mesma pessoa.
        biblioteca.emprestimos().emprestar(
                "T022", "U022", LocalDate.of(2026, 11, 1)
        );

        biblioteca.emprestimos().emprestar(
                "T023", "U022", LocalDate.of(2026, 11, 1)
        );

        // Consulta o relatório.
        List<UsuarioView> resultado =
                biblioteca.relatorios().usuariosComAtraso(
                        LocalDate.of(2026, 12, 4)
                );

        // O usuário deve aparecer apenas uma vez.
        assertEquals(1, resultado.size());
        assertEquals("U022", resultado.get(0).matricula());
    }

    @Test
    @DisplayName("ordena usuários com atraso pela matrícula")
    void ordenaUsuariosComAtrasoPorMatricula() throws Exception {

        // Cadastra três itens.
        biblioteca.acervo().cadastrarItem(
                "L024", "Livro A", "Autor A", "Programação", 2020
        );

        biblioteca.acervo().cadastrarItem(
                "L025", "Livro B", "Autor B", "História", 2021
        );

        biblioteca.acervo().cadastrarItem(
                "L026", "Livro C", "Autor C", "Matemática", 2022
        );

        // Adiciona os exemplares.
        biblioteca.acervo().adicionarExemplar("L024", "T024");
        biblioteca.acervo().adicionarExemplar("L025", "T025");
        biblioteca.acervo().adicionarExemplar("L026", "T026");

        // Cadastra os usuários fora da ordem alfabética das matrículas.
        biblioteca.usuarios().cadastrarUsuario("U030", "Maria");
        biblioteca.usuarios().cadastrarUsuario("U010", "João");
        biblioteca.usuarios().cadastrarUsuario("U020", "Ana");

        // Realiza os empréstimos.
        biblioteca.emprestimos().emprestar(
                "T024", "U030", LocalDate.of(2026, 11, 1)
        );

        biblioteca.emprestimos().emprestar(
                "T025", "U010", LocalDate.of(2026, 11, 1)
        );

        biblioteca.emprestimos().emprestar(
                "T026", "U020", LocalDate.of(2026, 11, 1)
        );

        // Executa o relatório.
        List<UsuarioView> resultado =
                biblioteca.relatorios().usuariosComAtraso(
                        LocalDate.of(2026, 12, 4)
                );

        // Verifica a ordem das matrículas.
        assertEquals(
                List.of("U010", "U020", "U030"),
                resultado.stream().map(UsuarioView::matricula).toList()
        );
    }

    @Test
    @DisplayName("não aceita data nula no relatório de atrasos")
    void rejeitaDataNula() {

        assertThrows(
                DadosInvalidosException.class,
                () -> biblioteca.relatorios().usuariosComAtraso(null)
        );
    }

    @Test
    @DisplayName("retorna zero quando todos os exemplares estão disponíveis")
    void retornaZeroQuandoTodosExemplaresEstaoDisponiveis() throws Exception {

        biblioteca.acervo().cadastrarItem(
                "L010", "Java Básico", "Autor A", "Programação", 2020
        );

        biblioteca.acervo().adicionarExemplar("L010", "T010");

        double resultado = biblioteca.relatorios().taxaDeOcupacaoDoAcervo();

        assertEquals(0.0, resultado);
    }

    @Test
    @DisplayName("calcula corretamente a taxa de ocupação do acervo")
    void calculaTaxaDeOcupacaoDoAcervo() throws Exception {

        biblioteca.acervo().cadastrarItem(
                "L011", "Java Básico", "Autor A", "Programação", 2020
        );

        biblioteca.acervo().adicionarExemplar("L011", "T011");
        biblioteca.acervo().adicionarExemplar("L011", "T012");
        biblioteca.acervo().adicionarExemplar("L011", "T013");
        biblioteca.acervo().adicionarExemplar("L011", "T014");

        biblioteca.usuarios().cadastrarUsuario("U010", "Maria");

        biblioteca.emprestimos().emprestar(
                "T011", "U010", LocalDate.of(2026, 12, 1)
        );

        biblioteca.emprestimos().emprestar(
                "T012", "U010", LocalDate.of(2026, 12, 1)
        );

        double resultado = biblioteca.relatorios().taxaDeOcupacaoDoAcervo();

        assertEquals(0.5, resultado);
    }

    @Test
    @DisplayName("ignora exemplares indisponíveis no cálculo da ocupação")
    void ignoraExemplaresIndisponiveis() throws Exception {

        biblioteca.acervo().cadastrarItem(
                "L012", "Estrutura de Dados", "Autor B", "Computação", 2022
        );

        biblioteca.acervo().adicionarExemplar("L012", "T015");
        biblioteca.acervo().adicionarExemplar("L012", "T016");
        biblioteca.acervo().adicionarExemplar("L012", "T017");
        biblioteca.acervo().adicionarExemplar("L012", "T018");

        biblioteca.acervo().baixarExemplar("T018");

        biblioteca.usuarios().cadastrarUsuario("U011", "João");

        biblioteca.emprestimos().emprestar(
                "T015", "U011", LocalDate.of(2026, 12, 1)
        );

        double resultado = biblioteca.relatorios().taxaDeOcupacaoDoAcervo();

        assertEquals(1.0 / 3.0, resultado, 0.0001);
    }

    @Test
    @DisplayName("retorna mapa vazio quando não existem empréstimos")
    void retornaMapaVazioSemEmprestimos() {

        Map<String, Long> resultado =
                biblioteca.relatorios().emprestimosPorCategoria();

        assertEquals(Map.of(), resultado);
    }

    @Test
    @DisplayName("retorna zero quando o acervo não possui exemplares")
    void retornaZeroComAcervoVazio() {

        double resultado =
                biblioteca.relatorios().taxaDeOcupacaoDoAcervo();

        assertEquals(0.0, resultado);
    }
}