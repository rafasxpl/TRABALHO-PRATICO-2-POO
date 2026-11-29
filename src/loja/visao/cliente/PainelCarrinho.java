package loja.visao.cliente;

import java.awt.BorderLayout;
import java.awt.Font;
import java.awt.Window;
import java.awt.FlowLayout;

import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JTable;
import javax.swing.SpinnerNumberModel;
import javax.swing.SwingUtilities;
import javax.swing.table.DefaultTableModel;

import loja.excecao.LojaException;
import loja.modelo.pedido.Carrinho;
import loja.modelo.pedido.ItemCarrinho;
import loja.modelo.produto.Produto;
import loja.modelo.usuario.Cliente;
import loja.servico.CalculadoraFrete;
import loja.servico.PedidoServico;
import loja.visao.comum.Formatador;

public class PainelCarrinho extends JPanel {

    private final Cliente cliente;
    private final PedidoServico pedidoServico;
    private final CalculadoraFrete calculadoraFrete;
    private final Runnable aoFinalizarCompra;

    private DefaultTableModel modeloTabela;
    private JTable tabela;
    private JLabel rotuloSubtotal;
    private JSpinner spinnerNovaQuantidade;

    /**
     * @param aoFinalizarCompra e chamado apos uma compra para a tela principal atualizar o painel "Meus Pedidos".
     */
    public PainelCarrinho(Cliente cliente, PedidoServico pedidoServico,
                           CalculadoraFrete calculadoraFrete, Runnable aoFinalizarCompra) {
        super(new BorderLayout());
        this.cliente = cliente;
        this.pedidoServico = pedidoServico;
        this.calculadoraFrete = calculadoraFrete;
        this.aoFinalizarCompra = aoFinalizarCompra;
        montarComponentes();
        atualizar();
    }

    private void montarComponentes() {
        String[] colunas = {"Codigo", "Produto", "Quantidade", "Preco unitario", "Subtotal"};
        modeloTabela = new DefaultTableModel(colunas, 0) {
            @Override
            public boolean isCellEditable(int linha, int coluna) {
                return false;
            }
        };
        tabela = new JTable(modeloTabela);
        add(new JScrollPane(tabela), BorderLayout.CENTER);

        spinnerNovaQuantidade = new JSpinner(new SpinnerNumberModel(1, 1, 999, 1));
        JButton botaoAtualizarQtd = new JButton("Atualizar quantidade");
        botaoAtualizarQtd.addActionListener(e -> alterarQuantidadeSelecionado());
        JButton botaoRemover = new JButton("Remover item");
        botaoRemover.addActionListener(e -> removerSelecionado());
        JPanel painelAcoes = new JPanel(new FlowLayout(FlowLayout.LEFT));
        painelAcoes.add(new JLabel("Nova quantidade:"));
        painelAcoes.add(spinnerNovaQuantidade);
        painelAcoes.add(botaoAtualizarQtd);
        painelAcoes.add(botaoRemover);

        rotuloSubtotal = new JLabel("Subtotal: R$ 0,00");
        rotuloSubtotal.setFont(rotuloSubtotal.getFont().deriveFont(Font.BOLD, 14f));
        JButton botaoFinalizar = new JButton("Finalizar compra");
        botaoFinalizar.addActionListener(e -> finalizarCompra());
        JPanel painelFinalizar = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        painelFinalizar.add(rotuloSubtotal);
        painelFinalizar.add(botaoFinalizar);

        JPanel painelInferior = new JPanel(new BorderLayout());
        painelInferior.add(painelAcoes, BorderLayout.NORTH);
        painelInferior.add(painelFinalizar, BorderLayout.SOUTH);
        add(painelInferior, BorderLayout.SOUTH);
    }

    // Recarrega a tabela a partir do carrinho atual do cliente, chama apos qualquer alteracao externa
    public void atualizar() {
        Carrinho carrinho = cliente.getCarrinho();
        modeloTabela.setRowCount(0);
        for (ItemCarrinho item : carrinho.getItens()) {
            Produto produto = item.getProduto();
            modeloTabela.addRow(new Object[]{
                    produto.getCodigo(),
                    produto.getNome(),
                    item.getQuantidade(),
                    Formatador.formatarMoeda(produto.getPreco()),
                    Formatador.formatarMoeda(item.getSubtotal())
            });
        }
        rotuloSubtotal.setText("Subtotal: " + Formatador.formatarMoeda(carrinho.getSubtotal()));
    }

    private Produto produtoSelecionado() {
        int linha = tabela.getSelectedRow();
        if (linha == -1) {
            return null;
        }
        int codigo = (int) modeloTabela.getValueAt(linha, 0);
        for (ItemCarrinho item : cliente.getCarrinho().getItens()) {
            if (item.getProduto().getCodigo() == codigo) {
                return item.getProduto();
            }
        }
        return null;
    }

    private void alterarQuantidadeSelecionado() {
        Produto produto = produtoSelecionado();
        if (produto == null) {
            JOptionPane.showMessageDialog(this, "Selecione um item do carrinho.");
            return;
        }
        int novaQtd = (int) spinnerNovaQuantidade.getValue();
        try {
            cliente.getCarrinho().alterarQuantidade(produto, novaQtd);
            atualizar();
        } catch (LojaException e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "Erro", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void removerSelecionado() {
        Produto produto = produtoSelecionado();
        if (produto == null) {
            JOptionPane.showMessageDialog(this, "Selecione um item do carrinho.");
            return;
        }
        try {
            cliente.getCarrinho().remover(produto);
            atualizar();
        } catch (LojaException e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "Erro", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void finalizarCompra() {
        if (cliente.getCarrinho().estaVazio()) {
            JOptionPane.showMessageDialog(this, "O carrinho está vazio.");
            return;
        }
        Window janela = SwingUtilities.getWindowAncestor(this);
        TelaCheckout checkout = new TelaCheckout(janela, cliente, pedidoServico, calculadoraFrete, () -> {
            atualizar();
            if (aoFinalizarCompra != null) {
                aoFinalizarCompra.run();
            }
        });
        checkout.setVisible(true);
    }
}
