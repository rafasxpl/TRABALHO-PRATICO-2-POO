package loja.visao.admin;

import java.awt.BorderLayout;
import java.awt.Component;
import javax.swing.JTabbedPane;
import loja.servico.PedidoServico;
import loja.servico.ProdutoServico;
import loja.servico.RelatorioServico;
import loja.visao.comum.TelaBase;

// Janela do administrador: uma aba para produtos, uma para pedidos e uma para relatórios.
public class TelaPrincipalAdmin extends TelaBase {
    private final PainelProdutos painelProdutos;
    private final PainelPedidos painelPedidos;
    private final PainelRelatorios painelRelatorios;
    private final JTabbedPane abas = new JTabbedPane();

    // Recebe os serviços usados pelas abas; o RelatorioServico é criado aqui a partir deles
    public TelaPrincipalAdmin(ProdutoServico produtoServico, PedidoServico pedidoServico) {
        super("Loja Virtual - Área do Administrador", 950, 600);

        this.painelProdutos = new PainelProdutos(produtoServico);
        this.painelPedidos = new PainelPedidos(pedidoServico);
        this.painelRelatorios = new PainelRelatorios(new RelatorioServico(pedidoServico, produtoServico));

        inicializar(); // chama montarComponentes() da TelaBase
    }

    @Override
    protected void montarComponentes() {
        abas.addTab("Produtos", painelProdutos);
        abas.addTab("Pedidos", painelPedidos);
        abas.addTab("Relatórios", painelRelatorios);

        // Ao trocar de aba, recarrega os dados dela (os pedidos podem ter mudado)
        abas.addChangeListener(e -> atualizarAbaSelecionada());

        add(abas, BorderLayout.CENTER);
    }

    // Recarrega os dados da aba que acabou de ser aberta
    private void atualizarAbaSelecionada() {
        Component aba = abas.getSelectedComponent();

        if (aba == painelProdutos) {
            painelProdutos.atualizarTabela();
        } else if (aba == painelPedidos) {
            painelPedidos.atualizarTabela();
        } else if (aba == painelRelatorios) {
            painelRelatorios.atualizarRelatorios();
        }
    }
}