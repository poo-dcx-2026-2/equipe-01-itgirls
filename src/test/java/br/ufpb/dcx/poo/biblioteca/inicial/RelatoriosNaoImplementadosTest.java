package br.ufpb.dcx.poo.biblioteca.inicial;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import br.ufpb.dcx.poo.biblioteca.contrato.ItemView;
import br.ufpb.dcx.poo.biblioteca.contrato.UsuarioView;

class RelatoriosNaoImplementadosTest {

    private BibliotecaInicial biblioteca;

    private static final LocalDate DATA =
            LocalDate.of(2026, 11, 2);

    @BeforeEach
    void configurar() throws Exception {
        biblioteca = new BibliotecaInicial();

        biblioteca.usuarios().cadastrarUsuario("U1", "Ana");
        biblioteca.usuarios().cadastrarUsuario("U2", "Bruno");

        biblioteca.acervo().cadastrarItem(
                "A", "Java", "Autor A", "livro", 2020
        );
        biblioteca.acervo().cadastrarItem(
                "B", "Zebra", "Autor B", "revista", 2021
        );
        biblioteca.acervo().cadastrarItem(
                "C", "Abacaxi", "Autor C", "livro", 2022
        );

        biblioteca.acervo().adicionarExemplar("A", "T1");
        biblioteca.acervo().adicionarExemplar("A", "T2");
        biblioteca.acervo().adicionarExemplar("B", "T3");
        biblioteca.acervo().adicionarExemplar("C", "T4");
    }

    @Test
    void emprestimosPorCategoriaContaEmprestimosRealizados()
            throws Exception {

        biblioteca.emprestimos().emprestar("T1", "U1", DATA);
        biblioteca.emprestimos().devolver("T1", DATA.plusDays(1));

        biblioteca.emprestimos().emprestar(
                "T3", "U2", DATA.plusDays(2)
        );

        Map<String, Long> resultado =
                biblioteca.relatorios().emprestimosPorCategoria();

        assertEquals(1L, resultado.get("livro"));
        assertEquals(1L, resultado.get("revista"));
    }

    @Test
    void taxaDeOcupacaoDoAcervoConsideraExemplaresEmprestados()
            throws Exception {

        biblioteca.emprestimos().emprestar("T1", "U1", DATA);

        assertEquals(
                0.25,
                biblioteca.relatorios().taxaDeOcupacaoDoAcervo(),
                0.0001
        );
    }

    @Test
    void taxaDeOcupacaoRetornaZeroQuandoAcervoEstaVazio() {

        BibliotecaInicial bibliotecaVazia = new BibliotecaInicial();

        assertEquals(
                0.0,
                bibliotecaVazia.relatorios().taxaDeOcupacaoDoAcervo()
        );
    }

    @Test
    void itensMaisEmprestadosRetornaOrdemDecrescente()
            throws Exception {

        biblioteca.emprestimos().emprestar("T1", "U1", DATA);
        biblioteca.emprestimos().emprestar("T2", "U2", DATA);

        biblioteca.emprestimos().emprestar(
                "T3", "U1", DATA.plusDays(1)
        );

        List<ItemView> resultado =
                biblioteca.relatorios().itensMaisEmprestados(2);

        assertEquals(2, resultado.size());
        assertEquals("A", resultado.get(0).codigo());
        assertEquals("B", resultado.get(1).codigo());
    }

    @Test
    void itensMaisEmprestadosRetornaListaVaziaQuandoNForInvalido() {

        assertEquals(
                List.of(),
                biblioteca.relatorios().itensMaisEmprestados(0)
        );

        assertEquals(
                List.of(),
                biblioteca.relatorios().itensMaisEmprestados(-1)
        );
    }

    @Test
    void usuariosComAtrasoRetornaSomenteUsuariosComEmprestimosAtrasados()
            throws Exception {

        biblioteca.emprestimos().emprestar("T1", "U1", DATA);

        biblioteca.emprestimos().emprestar(
                "T3", "U2", DATA.plusDays(1)
        );

        biblioteca.emprestimos().devolver(
                "T3", DATA.plusDays(2)
        );

        List<UsuarioView> resultado =
                biblioteca.relatorios().usuariosComAtraso(
                        LocalDate.of(2026, 11, 20)
                );

        assertEquals(1, resultado.size());
        assertEquals("U1", resultado.get(0).matricula());
        assertEquals("Ana", resultado.get(0).nome());
    }

    @Test
    void usuariosComAtrasoRejeitaDataNula() {

        assertThrows(
                IllegalArgumentException.class,
                () -> biblioteca.relatorios().usuariosComAtraso(null)
        );
    }
}
