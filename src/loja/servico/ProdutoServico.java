package loja.servico;

import java.util.List;
import loja.excecao.DadoInvalidoException;
import loja.excecao.PersistenciaException;
import loja.excecao.OperacaoPedidoException;
import loja.excecao.ProdutoNaoEncontradoException;
import loja.modelo.produto.Produto;
import loja.repositorio.RepositorioProdutos;
import loja.modelo.pedido.ItemPedido;
import loja.modelo.pedido.Pedido;
import loja.repositorio.RepositorioPedidos;

public class ProdutoServico {

// Regras do CRUD de produtos. As telas apenas chamam estes métodos.
// Delega para o RepositorioProdutos: é ele quem guarda a lista de verdade
// (em memória e em dados/produtos.txt), então tudo que passa por aqui já
// fica salvo em disco e visível tanto no catálogo do cliente quanto no
// painel do administrador.
private final RepositorioProdutos repositorio;
private final RepositorioPedidos repositorioPedidos;

public ProdutoServico(
        RepositorioProdutos repositorio,
        RepositorioPedidos repositorioPedidos) {

    this.repositorio = repositorio;
    this.repositorioPedidos = repositorioPedidos;
}

    public void cadastrar(Produto produto) throws DadoInvalidoException, PersistenciaException {
        // RepositorioProdutos.adicionar já valida produto nulo e código duplicado
        repositorio.adicionar(produto);
        repositorio.salvar();
    }

    // Altera o produto de mesmo código (RepositorioProdutos.alterar já copia os campos
    // mantendo o mesmo objeto em memória, então pedidos antigos continuam consistentes)
    public void alterar(Produto produto) throws DadoInvalidoException, ProdutoNaoEncontradoException, PersistenciaException {
        repositorio.alterar(produto);
        repositorio.salvar();
    }

    public void remover(int codigo)
            throws ProdutoNaoEncontradoException,
            PersistenciaException,
            OperacaoPedidoException {
    
        // Verifica se o produto existe
        repositorio.buscarPorCodigo(codigo);
    
        // Verifica se o produto está associado a algum pedido
        for (Pedido pedido : repositorioPedidos.listar()) {
    
            for (ItemPedido item : pedido.getItens()) {
    
                if (item.getProduto().getCodigo() == codigo) {
    
                    throw new OperacaoPedidoException(
                        "Não é possível excluir este produto! "
                        + "Ele está associado ao pedido nº "
                        + pedido.getNumero() + "."
                    );
                }
            }
        }
    
        // Somente remove se não estiver em nenhum pedido
        repositorio.remover(codigo);
        repositorio.salvar();
    }

    public Produto buscarPorCodigo(int codigo) throws ProdutoNaoEncontradoException {
        return repositorio.buscarPorCodigo(codigo);
    }

    // Lista somente leitura: quem chama não consegue alterar a coleção interna
    public List<Produto> listar() {
        return repositorio.listar();
    }

    public List<Produto> listarPorCategoria(String categoria) {
        return repositorio.listarPorCategoria(categoria);
    }

    // Próximo código livre (maior código existente + 1)
    public int proximoCodigo() {
        int maior = 0;
        for (Produto p : repositorio.listar()) {
            maior = Math.max(maior, p.getCodigo());
        }
        return maior + 1;
    }
}
