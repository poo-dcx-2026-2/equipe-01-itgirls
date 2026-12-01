
package br.ufpb.dcx.poo.biblioteca.inicial;

import java.nio.file.Path;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

import br.ufpb.dcx.poo.biblioteca.contrato.ItemView;
import br.ufpb.dcx.poo.biblioteca.contrato.RelatorioService;
import br.ufpb.dcx.poo.biblioteca.contrato.UsuarioView;
import br.ufpb.dcx.poo.biblioteca.contrato.excecoes.PersistenciaException;

public class RelatoriosNaoImplementados implements RelatorioService {

    private final AcervoEmMemoria acervo;
    private final EmprestimosEmMemoria emprestimos;
    private final UsuariosEmMemoria usuarios;

    public RelatoriosNaoImplementados(AcervoEmMemoria acervo, EmprestimosEmMemoria emprestimos, UsuariosEmMemoria usuarios) {

        this.acervo = acervo;
        this.emprestimos = emprestimos;
        this.usuarios = usuarios;
    }


    @Override
    public List<ItemView> itensMaisEmprestados(int n) {

        if (n <= 0) {
            return List.of();
        }

        Map<String, Long> contagem = new java.util.HashMap<>();

        for (Emprestimo emprestimo : emprestimos.todosEmprestimos()) {

            String codigo = emprestimo.getExemplar().getCodigoDoItem();

            contagem.merge(codigo, 1L, Long::sum);
        }

        List<ItemView> resultado = new java.util.ArrayList<>();

        for (Item item : acervo.itens()) {

            long quantidade = contagem.getOrDefault(item.getCodigo(), 0L);

            if (quantidade > 0) {
                resultado.add(new ItemView(
                        item.getCodigo(),
                        item.getTitulo(),
                        item.getAutoria(),
                        item.getCategoria(),
                        item.getAno(),
                        item.totalDeExemplares(),
                        item.exemplaresDisponiveis()
                ));
            }
        }

        resultado.sort(
                java.util.Comparator
                        .comparingLong((ItemView item) ->
                                contagem.get(item.codigo()))
                        .reversed()
                        .thenComparing(
                                ItemView::titulo,
                                String.CASE_INSENSITIVE_ORDER
                        )
        );

        return resultado.subList(
                0,
                Math.min(n, resultado.size())
        );
    }



    @Override
    public Map<String, Long> emprestimosPorCategoria() {

        Map<String, String> categoriasPorCodigo = new java.util.HashMap<>();

        for (Item item : acervo.itens()) {
            categoriasPorCodigo.put(
                    item.getCodigo(),
                    item.getCategoria()
            );
        }

        Map<String, Long> resultado = new java.util.HashMap<>();

        for (Emprestimo emprestimo : emprestimos.todosEmprestimos()) {

            String codigo = emprestimo.getExemplar().getCodigoDoItem();
            String categoria = categoriasPorCodigo.get(codigo);

            resultado.merge(categoria, 1L, Long::sum);
        }

        return resultado;
    }


    @Override
    public List<UsuarioView> usuariosComAtraso(LocalDate data) {

        if (data == null) {
            throw new IllegalArgumentException("A data não pode ser nula.");
        }

        java.util.Set<String> matriculasComAtraso = new java.util.HashSet<>();

        for (Emprestimo emprestimo : emprestimos.todosEmprestimos()) {

            if (emprestimo.estaAtrasadoEm(data)) {
                matriculasComAtraso.add(
                        emprestimo.getUsuario().getMatricula()
                );
            }
        }

        List<UsuarioView> resultado = new java.util.ArrayList<>();

        for (Usuario usuario : usuarios.todosUsuarios()) {

            if (matriculasComAtraso.contains(usuario.getMatricula())) {

                resultado.add(new UsuarioView(
                        usuario.getMatricula(),
                        usuario.getNome(),
                        usuario.isAtivo(),
                        usuario.getEmprestimosAtivos()
                ));
            }
        }

        resultado.sort(
                java.util.Comparator.comparing(
                        UsuarioView::nome,
                        String.CASE_INSENSITIVE_ORDER
                )
        );

        return resultado;
    }



    @Override
    public double taxaDeOcupacaoDoAcervo() {

        List<Exemplar> exemplares = acervo.exemplares();

        if (exemplares.isEmpty()) {
            return 0.0;
        }

        int ocupados = 0;

        for (Exemplar exemplar : exemplares) {

            if (exemplar.getStatus() == br.ufpb.dcx.poo.biblioteca.contrato.StatusExemplar.EMPRESTADO
                    || exemplar.getStatus() == br.ufpb.dcx.poo.biblioteca.contrato.StatusExemplar.RESERVADO) {
                ocupados++;
            }
        }

        return (double) ocupados / exemplares.size();
    }


    @Override
    public int importarItensEmLote(Path arquivo) throws PersistenciaException {
        throw new UnsupportedOperationException(
                "Entrega 3: importarItensEmLote não faz parte da implementação obrigatória");
    }
}
