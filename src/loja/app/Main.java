package loja.app;

import javax.swing.SwingUtilities;

import loja.excecao.PersistenciaException;
import loja.repositorio.DadosIniciais;
import loja.repositorio.RepositorioPedidos;
import loja.repositorio.RepositorioProdutos;
import loja.repositorio.RepositorioUsuarios;
import loja.servico.AutenticacaoServico;
import loja.servico.CalculadoraFrete;
import loja.servico.PedidoServico;
import loja.servico.ProdutoServico;
import loja.servico.Sessao;
import loja.visao.comum.TelaLogin;

public class Main {

    private static final String CAMINHO_PRODUTOS = "dados/produtos.txt";
    private static final String CAMINHO_USUARIOS = "dados/usuarios.txt";
    private static final String CAMINHO_PEDIDOS = "dados/pedidos.txt";

    public static void main(String[] args) {
        try {
            RepositorioProdutos repositorioProdutos = new RepositorioProdutos(CAMINHO_PRODUTOS);
            RepositorioUsuarios repositorioUsuarios = new RepositorioUsuarios(CAMINHO_USUARIOS);
            RepositorioPedidos repositorioPedidos = new RepositorioPedidos(
                    CAMINHO_PEDIDOS, repositorioProdutos, repositorioUsuarios);

            repositorioProdutos.carregar();
            repositorioUsuarios.carregar();
            repositorioPedidos.carregar();

            DadosIniciais.criarSeNecessario(repositorioProdutos, repositorioUsuarios, repositorioPedidos);

            Sessao sessao = new Sessao();
            ProdutoServico produtoServico = new ProdutoServico(repositorioProdutos);
            AutenticacaoServico autenticacaoServico = new AutenticacaoServico(repositorioUsuarios, sessao);
            CalculadoraFrete calculadoraFrete = new CalculadoraFrete();
            PedidoServico pedidoServico = new PedidoServico(repositorioPedidos, calculadoraFrete);

            SwingUtilities.invokeLater(() -> {
                TelaLogin telaLogin = new TelaLogin(autenticacaoServico, produtoServico, pedidoServico);
                telaLogin.setVisible(true);
            });
        } catch (PersistenciaException e) {
            System.err.println("Erro ao carregar os dados da loja: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
