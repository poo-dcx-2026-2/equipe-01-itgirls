
package br.ufpb.dcx.poo.biblioteca.inicial;

import java.nio.file.Path;
import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

import br.ufpb.dcx.poo.biblioteca.contrato.ItemView;
import br.ufpb.dcx.poo.biblioteca.contrato.RelatorioService;
import br.ufpb.dcx.poo.biblioteca.contrato.StatusExemplar;
import br.ufpb.dcx.poo.biblioteca.contrato.UsuarioView;
import br.ufpb.dcx.poo.biblioteca.contrato.excecoes.DadosInvalidosException;
import br.ufpb.dcx.poo.biblioteca.contrato.excecoes.PersistenciaException;

public class RelatoriosNaoImplementados implements RelatorioService {

    private final AcervoEmMemoria acervo;
    private final EmprestimosEmMemoria emprestimos;
    private final UsuariosEmMemoria usuarios;

    public RelatoriosNaoImplementados(
            AcervoEmMemoria acervo,
            EmprestimosEmMemoria emprestimos,
            UsuariosEmMemoria usuarios) {

        this.acervo = acervo;
        this.emprestimos = emprestimos;
        this.usuarios = usuarios;
    }

    @Override
    public List<ItemView> itensMaisEmprestados(int n) {

        if (n <= 0) {
            throw new DadosInvalidosException(
                    "O valor de n deve ser maior que zero."
            );
        }

        Map<String, Long> contagem = emprestimos.todosEmprestimos()
                .stream()
                .collect(Collectors.groupingBy(
                        emprestimo -> emprestimo.getExemplar().getCodigoDoItem(),
                        Collectors.counting()
                ));

        return acervo.itens()
                .stream()
                .filter(item -> contagem.getOrDefault(item.getCodigo(), 0L) > 0)
                .sorted(
                        Comparator.comparingLong(
                                        (Item item) -> contagem.getOrDefault(
                                                item.getCodigo(), 0L
                                        )
                                )
                                .reversed()
                                .thenComparing(
                                        Item::getTitulo,
                                        String.CASE_INSENSITIVE_ORDER
                                )
                )
                .limit(n)
                .map(item -> new ItemView(
                        item.getCodigo(),
                        item.getTitulo(),
                        item.getAutoria(),
                        item.getCategoria(),
                        item.getAno(),
                        item.totalDeExemplares(),
                        item.exemplaresDisponiveis()
                ))
                .toList();
    }

    @Override
    public Map<String, Long> emprestimosPorCategoria() {

        Map<String, String> categoriasPorCodigo = acervo.itens()
                .stream()
                .collect(Collectors.toMap(
                        Item::getCodigo,
                        Item::getCategoria
                ));

        return emprestimos.todosEmprestimos()
                .stream()
                .collect(Collectors.groupingBy(
                        emprestimo -> categoriasPorCodigo.get(
                                emprestimo.getExemplar().getCodigoDoItem()
                        ).toLowerCase(Locale.ROOT),
                        Collectors.counting()
                ));
    }

    @Override
    public List<UsuarioView> usuariosComAtraso(LocalDate data) {

        if (data == null) {
            throw new DadosInvalidosException(
                    "A data nao pode ser nula."
            );
        }

        Set<String> matriculasComAtraso = emprestimos.todosEmprestimos()
                .stream()
                .filter(emprestimo -> emprestimo.estaAtrasadoEm(data))
                .map(emprestimo -> emprestimo.getUsuario().getMatricula())
                .collect(Collectors.toSet());

        return usuarios.todosUsuarios()
                .stream()
                .filter(usuario -> matriculasComAtraso.contains(
                        usuario.getMatricula()
                ))
                .sorted(Comparator.comparing(Usuario::getMatricula))
                .map(usuario -> new UsuarioView(
                        usuario.getMatricula(),
                        usuario.getNome(),
                        usuario.isAtivo(),
                        usuario.getEmprestimosAtivos()
                ))
                .toList();
    }

    @Override
    public double taxaDeOcupacaoDoAcervo() {

        List<Exemplar> exemplares = acervo.exemplares();

        long total = exemplares.stream()
                .filter(exemplar ->
                        exemplar.getStatus() != StatusExemplar.INDISPONIVEL
                )
                .count();

        if (total == 0) {
            return 0.0;
        }

        long ocupados = exemplares.stream()
                .filter(exemplar ->
                        exemplar.getStatus() == StatusExemplar.EMPRESTADO
                )
                .count();

        return (double) ocupados / total;
    }

    @Override
    public int importarItensEmLote(Path arquivo) throws PersistenciaException {
        throw new UnsupportedOperationException(
                "Entrega 3: importarItensEmLote nao faz parte da implementacao obrigatoria"
        );
    }
}
