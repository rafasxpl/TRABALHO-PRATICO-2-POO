package loja.visao.admin;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.ListSelectionModel;
import loja.excecao.LojaException;
import loja.modelo.pedido.ItemPedido;
import loja.modelo.pedido.Pedido;
import loja.servico.PedidoServico;
import loja.visao.comum.Formatador;

// Aba de pedidos do administrador: consulta, confirma boleto e cancela.
// As regras de cada mudança de situação ficam no PedidoServico; aqui só se chama e se mostra o erro.
public class PainelPedidos extends JPanel {
    private final PedidoServico servico;
    private final PedidoTableModel modeloTabela = new PedidoTableModel();
    private final JTable tabela = new JTable(modeloTabela);

    private final JButton botaoDetalhes = new JButton("Detalhes");
    private final JButton botaoConfirmar = new JButton("Confirmar pagamento");
    private final JButton botaoCancelar = new JButton("Cancelar pedido");
    private final JButton botaoAtualizar = new JButton("Atualizar");

    // Recebe o serviço de pedidos e já mostra a tabela preenchida
    public PainelPedidos(PedidoServico servico) {
        if (servico == null) {
            throw new IllegalArgumentException("PedidoServico não pode ser nulo.");
        }
        this.servico = servico;

        montarComponentes();
        configurarEventos();
        atualizarTabela();
    }

    // Recarrega a tabela com os pedidos atuais
    public void atualizarTabela() {
        modeloTabela.setPedidos(servico.listar());
        atualizarEstadoBotoes();
    }

    // Monta a tabela com rolagem e a barra de botões
    private void montarComponentes() {
        setLayout(new BorderLayout(8, 8));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        tabela.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabela.setFillsViewportHeight(true);
        tabela.getTableHeader().setReorderingAllowed(false);

        JPanel botoes = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        botoes.add(botaoAtualizar);
        botoes.add(botaoDetalhes);
        botoes.add(botaoConfirmar);
        botoes.add(botaoCancelar);

        add(new JScrollPane(tabela), BorderLayout.CENTER);
        add(botoes, BorderLayout.SOUTH);

        atualizarEstadoBotoes();
    }

    // Liga cada botão à sua ação e atualiza os botões quando a seleção muda
    private void configurarEventos() {
        botaoAtualizar.addActionListener(e -> atualizarTabela());
        botaoDetalhes.addActionListener(e -> mostrarDetalhes());
        botaoConfirmar.addActionListener(e -> confirmarPagamento());
        botaoCancelar.addActionListener(e -> cancelarPedido());

        tabela.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                atualizarEstadoBotoes();
            }
        });
    }

    // Os botões de ação só ficam ativos com um pedido selecionado.
    // Se a ação não for permitida para a situação do pedido, o serviço recusa e a mensagem aparece
    private void atualizarEstadoBotoes() {
        boolean temSelecao = tabela.getSelectedRow() != -1;
        botaoDetalhes.setEnabled(temSelecao);
        botaoConfirmar.setEnabled(temSelecao);
        botaoCancelar.setEnabled(temSelecao);
    }

    // Pedido da linha selecionada, ou null se não houver seleção (esta tabela não é reordenada)
    private Pedido obterPedidoSelecionado() {
        int linha = tabela.getSelectedRow();
        if (linha == -1) {
            return null;
        }
        return modeloTabela.getPedidoAt(linha);
    }

    // Mostra numa janela os itens, os valores e a forma de pagamento do pedido selecionado
    private void mostrarDetalhes() {
        Pedido pedido = obterPedidoSelecionado();
        if (pedido == null) {
            avisarSemSelecao();
            return;
        }

        StringBuilder texto = new StringBuilder();
        texto.append("Pedido nº ").append(pedido.getNumero()).append('\n');
        texto.append("Data: ").append(Formatador.formatarData(pedido.getData())).append('\n');
        texto.append("Cliente: ").append(pedido.getCliente().getNome()).append('\n');
        texto.append("Situação: ").append(pedido.getStatus().getDescricao()).append("\n\n");

        texto.append("Itens:\n");
        for (ItemPedido item : pedido.getItens()) {
            texto.append("  ").append(item.getQuantidade()).append("x ")
                    .append(item.getProduto().getNome())
                    .append(" (").append(Formatador.formatarMoeda(item.getPrecoUnitario())).append(" cada) = ")
                    .append(Formatador.formatarMoeda(item.getSubtotal())).append('\n');
        }

        texto.append("\nSubtotal: ").append(Formatador.formatarMoeda(pedido.getSubtotal())).append('\n');
        texto.append("Frete: ").append(Formatador.formatarMoeda(pedido.getFrete())).append('\n');
        if (pedido.getFormaPagamento() != null) {
            texto.append("Pagamento: ").append(pedido.getFormaPagamento().getDescricao()).append('\n');
        }
        texto.append("Total: ").append(Formatador.formatarMoeda(pedido.getTotal()));

        JOptionPane.showMessageDialog(this, texto.toString(), "Detalhes do pedido", JOptionPane.INFORMATION_MESSAGE);
    }

    // Boleto pago: pede ao serviço para passar o pedido de AGUARDANDO_PAGAMENTO para PAGO
    private void confirmarPagamento() {
        Pedido pedido = obterPedidoSelecionado();
        if (pedido == null) {
            avisarSemSelecao();
            return;
        }

        try {
            servico.confirmarPagamento(pedido);
            atualizarTabela();
        } catch (LojaException e) {
            mostrarErro(e.getMessage());
        }
    }

    // Cancela o pedido selecionado depois de confirmar; o serviço devolve o estoque
    private void cancelarPedido() {
        Pedido pedido = obterPedidoSelecionado();
        if (pedido == null) {
            avisarSemSelecao();
            return;
        }

        int resposta = JOptionPane.showConfirmDialog(this,
                "Cancelar o pedido nº " + pedido.getNumero() + "? O estoque será devolvido.",
                "Confirmar cancelamento", JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE);
        if (resposta != JOptionPane.YES_OPTION) {
            return;
        }

        try {
            servico.cancelar(pedido);
            atualizarTabela();
        } catch (LojaException e) {
            mostrarErro(e.getMessage());
        }
    }

    // Aviso para quando uma ação é pedida sem pedido selecionado
    private void avisarSemSelecao() {
        JOptionPane.showMessageDialog(this, "Selecione um pedido na tabela.", "Aviso",
                JOptionPane.WARNING_MESSAGE);
    }

    // Mostra a mensagem de uma exceção do sistema
    private void mostrarErro(String mensagem) {
        JOptionPane.showMessageDialog(this, mensagem, "Erro", JOptionPane.ERROR_MESSAGE);
    }
}