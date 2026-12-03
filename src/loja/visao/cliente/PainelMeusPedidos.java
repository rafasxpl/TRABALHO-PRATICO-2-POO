package loja.visao.cliente;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

import javax.swing.JButton;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;

import loja.excecao.LojaException;
import loja.modelo.pedido.Pedido;
import loja.modelo.usuario.Cliente;
import loja.servico.PedidoServico;
import loja.visao.comum.Formatador;


public class PainelMeusPedidos extends JPanel {

    private final Cliente cliente;
    private final PedidoServico pedidoServico;
    private final Runnable aoCancelarPedido;

    private DefaultTableModel modeloTabela;
    private JTable tabela;

    /**
     * @param aoCancelarPedido chamado apos um cancelamento com sucesso (o estoque foi devolvido),
     *                         para a tela principal atualizar o catalogo
     */
    public PainelMeusPedidos(Cliente cliente, PedidoServico pedidoServico, Runnable aoCancelarPedido) {
        super(new BorderLayout());
        this.cliente = cliente;
        this.pedidoServico = pedidoServico;
        this.aoCancelarPedido = aoCancelarPedido;
        montarComponentes();
        atualizar();
    }

    private void montarComponentes() {
        String[] colunas = {"Numero", "Data", "Qtde. de itens", "Total", "Situacao"};
        modeloTabela = new DefaultTableModel(colunas, 0) {
            @Override
            public boolean isCellEditable(int linha, int coluna) {
                return false;
            }
        };
        tabela = new JTable(modeloTabela);
        add(new JScrollPane(tabela), BorderLayout.CENTER);

        JButton botaoCancelar = new JButton("Cancelar pedido selecionado");
        botaoCancelar.addActionListener(e -> cancelarSelecionado());
        JPanel painelInferior = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        painelInferior.add(botaoCancelar);
        add(painelInferior, BorderLayout.SOUTH);
    }

    private List<Pedido> listarPedidosDoCliente() {
        List<Pedido> doCliente = new ArrayList<>();
        for (Pedido pedido : pedidoServico.listar()) {
            if (pedido.getCliente().getLogin().equals(cliente.getLogin())) {
                doCliente.add(pedido);
            }
        }
        // os pedidos devem aparecer do mais recente para o mais
        // antigo, ordena aqui pela data, do mais novo para o mais velho.
        doCliente.sort(Comparator.comparing(Pedido::getData).reversed());
        return doCliente;
    }

    // Recarrega a tabela com os pedidos atuais do cliente. Chama apos finalizar ou cancelar uma compra
    public void atualizar() {
        List<Pedido> pedidos = listarPedidosDoCliente();
        modeloTabela.setRowCount(0);
        for (Pedido pedido : pedidos) {
            modeloTabela.addRow(new Object[]{
                    pedido.getNumero(),
                    Formatador.formatarData(pedido.getData()),
                    pedido.getItens().size(),
                    Formatador.formatarMoeda(pedido.getTotal()),
                    pedido.getStatus().getDescricao()
            });
        }
    }

    private void cancelarSelecionado() {
        int linha = tabela.getSelectedRow();
        if (linha == -1) {
            JOptionPane.showMessageDialog(this, "Selecione um pedido.");
            return;
        }
        int numero = (int) modeloTabela.getValueAt(linha, 0);
        Pedido pedido = listarPedidosDoCliente().stream()
                .filter(p -> p.getNumero() == numero)
                .findFirst()
                .orElse(null);
        if (pedido == null) {
            return;
        }
        try {
            pedidoServico.cancelar(pedido);
            JOptionPane.showMessageDialog(this, "Pedido cancelado.");
            atualizar();
            if (aoCancelarPedido != null) {
                aoCancelarPedido.run();
            }
        } catch (LojaException e) {
            // Cobre OperacaoPedidoException (ex.: pedido ja enviado) e PersistenciaException.
            JOptionPane.showMessageDialog(this, e.getMessage(), "Erro", JOptionPane.ERROR_MESSAGE);
        }
    }
}
