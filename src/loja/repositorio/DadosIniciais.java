
package loja.repositorio;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import loja.excecao.DadoInvalidoException;
import loja.excecao.PersistenciaException;
import loja.modelo.produto.Produto;
import loja.modelo.produto.ProdutoFisico;
import loja.modelo.produto.ProdutoDigital;
import loja.modelo.usuario.Administrador;
import loja.modelo.usuario.Cliente;
import loja.modelo.usuario.Usuario;
import loja.modelo.pedido.ItemPedido;
import loja.modelo.pedido.Pedido;
import loja.modelo.pedido.StatusPedido;
import loja.modelo.pagamento.FormaPagamento;
import loja.modelo.pagamento.PagamentoPix;

public class DadosIniciais {

    private DadosIniciais() {
    }

    public static void criarSeNecessario(
            RepositorioProdutos repositorioProdutos,
            RepositorioUsuarios repositorioUsuarios,
            RepositorioPedidos repositorioPedidos)
            throws PersistenciaException {

        try {

            // Cadastra produtos iniciais caso não existam.
            if (repositorioProdutos.listar().isEmpty()) {

                ProdutoFisico notebook = new ProdutoFisico(
                    1, "Notebook", "Notebook para estudos",
                    "Eletronicos", 3500.00, 2.0, 10
                );

                ProdutoFisico mouse = new ProdutoFisico(
                    2, "Mouse", "Mouse sem fio",
                    "Acessorios", 80.00, 0.2, 30
                );

                ProdutoDigital ebook = new ProdutoDigital(
                    3, "E-book Java", "Livro digital de Java",
                    "Livros", 45.00, 15.5
                );

                repositorioProdutos.adicionar(notebook);
                repositorioProdutos.adicionar(mouse);
                repositorioProdutos.adicionar(ebook);

                repositorioProdutos.salvar();
            }

            // Cadastra usuários iniciais caso não existam.
            if (repositorioUsuarios.listar().isEmpty()) {

                Administrador administrador = new Administrador(
                    1, "Administrador", "admin", "admin123"
                );

                Cliente cliente = new Cliente(
                    2, "Cliente Teste", "cliente", "123456",
                    "12345678900", "cliente@email.com",
                    "Rua Central, 100"
                );

                repositorioUsuarios.adicionar(administrador);
                repositorioUsuarios.adicionar(cliente);

                repositorioUsuarios.salvar();
            }

            // Cria um pedido inicial pago caso não exista nenhum.
            if (repositorioPedidos.listar().isEmpty()) {

                Cliente cliente = null;
                Produto produto = null;

                for (Usuario usuario : repositorioUsuarios.listar()) {
                    if (usuario instanceof Cliente
                            && usuario.getLogin().equals("cliente")) {
                        cliente = (Cliente) usuario;
                        break;
                    }
                }

                for (Produto p : repositorioProdutos.listar()) {
                    if (p.getCodigo() == 2) {
                        produto = p;
                        break;
                    }
                }

                if (cliente == null || produto == null) {
                    throw new PersistenciaException(
                        "Não foi possível encontrar o cliente ou produto inicial."
                    );
                }

                List<ItemPedido> itens = new ArrayList<>();
                itens.add(new ItemPedido(produto, 1, produto.getPreco()));

                double subtotal = produto.getPreco();
                double frete = 5.40;

                FormaPagamento pagamento = new PagamentoPix();
                double total = pagamento.calcularTotal(subtotal + frete);

                Pedido pedido = new Pedido(
                    repositorioPedidos.proximoNumero(),
                    cliente,
                    itens,
                    subtotal,
                    frete,
                    total,
                    pagamento,
                    StatusPedido.PAGO,
                    LocalDateTime.now()
                );

                repositorioPedidos.adicionar(pedido);
                repositorioPedidos.salvar();
            }

        } catch (DadoInvalidoException e) {

            throw new PersistenciaException(
                "Erro ao criar os dados iniciais.", e
            );
        }
    }
}
