package loja.visao.cliente;

import java.awt.BorderLayout;
import java.awt.Font;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.Window;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JSpinner;
import javax.swing.SpinnerNumberModel;
import javax.swing.SwingConstants;

import loja.excecao.DadoInvalidoException;
import loja.excecao.LojaException;
import loja.modelo.pagamento.FormaPagamento;
import loja.modelo.pagamento.PagamentoBoleto;
import loja.modelo.pagamento.PagamentoCartao;
import loja.modelo.pagamento.PagamentoPix;
import loja.modelo.pedido.ItemCarrinho;
import loja.modelo.pedido.Pedido;
import loja.modelo.usuario.Cliente;
import loja.servico.CalculadoraFrete;
import loja.servico.PedidoServico;
import loja.visao.comum.Formatador;

public class TelaCheckout extends JDialog {

    private final Cliente cliente;
    private final PedidoServico pedidoServico;
    private final CalculadoraFrete calculadoraFrete;
    private final Runnable aoConcluir;

    private JComboBox<String> comboFormaPagamento;
    private JSpinner spinnerParcelas;
    private JLabel rotuloResumo;
    private JLabel rotuloTotal;

    public TelaCheckout(Window dono, Cliente cliente, PedidoServico pedidoServico,
                         CalculadoraFrete calculadoraFrete, Runnable aoConcluir) {
        super(dono, "Finalizar Compra", ModalityType.APPLICATION_MODAL);
        this.cliente = cliente;
        this.pedidoServico = pedidoServico;
        this.calculadoraFrete = calculadoraFrete;
        this.aoConcluir = aoConcluir;
        setSize(440, 380);
        setLocationRelativeTo(dono);
        setLayout(new BorderLayout());
        montarComponentes();
        atualizarResumo();
    }

    private void montarComponentes() {
        rotuloResumo = new JLabel();
        rotuloResumo.setVerticalAlignment(SwingConstants.TOP);
        JPanel painelResumo = new JPanel(new BorderLayout());
        painelResumo.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        painelResumo.add(rotuloResumo, BorderLayout.CENTER);
        add(painelResumo, BorderLayout.CENTER);

        JPanel painelPagamento = new JPanel(new GridBagLayout());
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(4, 8, 4, 8);
        c.fill = GridBagConstraints.HORIZONTAL;

        comboFormaPagamento = new JComboBox<>(
                new String[]{"Pix (5% de desconto)", "Cartao de credito", "Boleto bancario"});
        comboFormaPagamento.addActionListener(e -> atualizarResumo());
        spinnerParcelas = new JSpinner(new SpinnerNumberModel(1, 1, 6, 1));
        spinnerParcelas.addChangeListener(e -> atualizarResumo());

        c.gridx = 0;
        c.gridy = 0;
        painelPagamento.add(new JLabel("Forma de pagamento:"), c);
        c.gridx = 1;
        painelPagamento.add(comboFormaPagamento, c);
        c.gridx = 0;
        c.gridy = 1;
        painelPagamento.add(new JLabel("Parcelas:"), c);
        c.gridx = 1;
        painelPagamento.add(spinnerParcelas, c);

        rotuloTotal = new JLabel("Total: R$ 0,00");
        rotuloTotal.setFont(rotuloTotal.getFont().deriveFont(Font.BOLD, 14f));
        JButton botaoConfirmar = new JButton("Confirmar pedido");
        botaoConfirmar.addActionListener(e -> confirmar());

        JPanel painelTotalBotao = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        painelTotalBotao.add(rotuloTotal);
        painelTotalBotao.add(botaoConfirmar);

        JPanel painelInferior = new JPanel(new BorderLayout());
        painelInferior.add(painelPagamento, BorderLayout.NORTH);
        painelInferior.add(painelTotalBotao, BorderLayout.SOUTH);
        add(painelInferior, BorderLayout.SOUTH);
    }

    private double getSubtotal() {
        return cliente.getCarrinho().getSubtotal();
    }

    private double getFrete() {
        return calculadoraFrete.calcular(cliente.getCarrinho().getItens(), getSubtotal());
    }

    private FormaPagamento construirFormaPagamento() throws DadoInvalidoException {
        int selecionado = comboFormaPagamento.getSelectedIndex();
        switch (selecionado) {
            case 0:
                return new PagamentoPix();
            case 1:
                return new PagamentoCartao((int) spinnerParcelas.getValue());
            default:
                return new PagamentoBoleto();
        }
    }

    private void atualizarResumo() {
        boolean ehCartao = comboFormaPagamento.getSelectedIndex() == 1;
        spinnerParcelas.setEnabled(ehCartao);

        StringBuilder html = new StringBuilder("<html>");
        html.append("<b>Itens do pedido:</b><br>");
        for (ItemCarrinho item : cliente.getCarrinho().getItens()) {
            html.append(item.getQuantidade()).append("x ").append(item.getProduto().getNome())
                    .append(" &mdash; ").append(Formatador.formatarMoeda(item.getSubtotal())).append("<br>");
        }
        double subtotal = getSubtotal();
        double frete = getFrete();
        html.append("<br>Subtotal: ").append(Formatador.formatarMoeda(subtotal)).append("<br>");
        html.append("Frete: ").append(Formatador.formatarMoeda(frete)).append("<br>");

        try {
            FormaPagamento formaPagamento = construirFormaPagamento();
            double total = formaPagamento.calcularTotal(subtotal + frete);

            // DOWNCASTING: so PagamentoCartao sabe calcular o valor de cada parcela
            if (formaPagamento instanceof PagamentoCartao) {
                PagamentoCartao cartao = (PagamentoCartao) formaPagamento;
                double valorParcela = cartao.getValorParcela(subtotal + frete);
                html.append(cartao.getParcelas()).append("x de ")
                        .append(Formatador.formatarMoeda(valorParcela)).append("<br>");
            }
            html.append("</html>");
            rotuloResumo.setText(html.toString());
            rotuloTotal.setText("Total: " + Formatador.formatarMoeda(total));
        } catch (DadoInvalidoException e) {
            html.append("</html>");
            rotuloResumo.setText(html.toString());
            rotuloTotal.setText("Total: -");
        }
    }

    private void confirmar() {
        try {
            FormaPagamento formaPagamento = construirFormaPagamento();
            Pedido pedido = pedidoServico.finalizar(cliente, formaPagamento);
            JOptionPane.showMessageDialog(this,
                    "Pedido nº " + pedido.getNumero() + " confirmado!\nTotal: "
                            + Formatador.formatarMoeda(pedido.getTotal()),
                    "Compra finalizada", JOptionPane.INFORMATION_MESSAGE);
            if (aoConcluir != null) {
                aoConcluir.run();
            }
            dispose();
        } catch (LojaException e) {
            // Cobre DadoInvalidoException, EstoqueInsuficienteException,
            // OperacaoPedidoException e PersistenciaException, todas subclasses de LojaException.
            JOptionPane.showMessageDialog(this, e.getMessage(), "Erro", JOptionPane.ERROR_MESSAGE);
        }
    }
}
