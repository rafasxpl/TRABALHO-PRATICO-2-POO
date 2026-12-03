package loja.visao.cliente;

import javax.swing.JTabbedPane;

import loja.modelo.usuario.Cliente;
import loja.servico.CalculadoraFrete;
import loja.servico.PedidoServico;
import loja.servico.ProdutoServico;
import loja.visao.comum.TelaBase;

public class TelaPrincipalCliente extends TelaBase {

    private final Cliente cliente;
    private final ProdutoServico produtoServico;
    private final PedidoServico pedidoServico;
    private final CalculadoraFrete calculadoraFrete = new CalculadoraFrete();

    private PainelCatalogo painelCatalogo;
    private PainelCarrinho painelCarrinho;
    private PainelMeusPedidos painelMeusPedidos;

    public TelaPrincipalCliente(Cliente cliente, ProdutoServico produtoServico, PedidoServico pedidoServico) {
        super("Loja Virtual - " + cliente.getNome(), 820, 520);
        this.cliente = cliente;
        this.produtoServico = produtoServico;
        this.pedidoServico = pedidoServico;
        inicializar();
    }

    @Override
    protected void montarComponentes() {
        JTabbedPane abas = new JTabbedPane();

        painelCatalogo = new PainelCatalogo(produtoServico, cliente,
                () -> painelCarrinho.atualizar());
        // apos finalizar a compra o estoque mudou: atualiza "Meus Pedidos" e o catalogo
        painelCarrinho = new PainelCarrinho(cliente, pedidoServico, calculadoraFrete,
                () -> {
                    painelMeusPedidos.atualizar();
                    painelCatalogo.carregarProdutos();
                });
        // apos cancelar um pedido o estoque foi devolvido: atualiza o catalogo
        painelMeusPedidos = new PainelMeusPedidos(cliente, pedidoServico,
                () -> painelCatalogo.carregarProdutos());

        abas.addTab("Catalogo", painelCatalogo);
        abas.addTab("Carrinho", painelCarrinho);
        abas.addTab("Meus Pedidos", painelMeusPedidos);

        // ao voltar para o catalogo, sempre mostra o estoque atual
        abas.addChangeListener(e -> {
            if (abas.getSelectedComponent() == painelCatalogo) {
                painelCatalogo.carregarProdutos();
            }
        });

        add(abas);
    }
}
