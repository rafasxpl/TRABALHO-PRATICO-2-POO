package loja.visao.admin;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Insets;
import java.util.List;
import java.util.Map;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import loja.modelo.pedido.StatusPedido;
import loja.modelo.produto.Produto;
import loja.modelo.produto.ProdutoFisico;
import loja.servico.RelatorioServico;
import loja.visao.comum.Formatador;

// Aba de relatórios: só exibe o que o RelatorioServico calcula.
public class PainelRelatorios extends JPanel {
    private static final int TOP_MAIS_VENDIDOS = 5;

    private final RelatorioServico servico;
    private final JTextArea areaTexto = new JTextArea();
    private final JButton botaoAtualizar = new JButton("Atualizar");

    // Recebe o serviço de relatórios e já mostra os dados
    public PainelRelatorios(RelatorioServico servico) {
        if (servico == null) {
            throw new IllegalArgumentException("RelatorioServico não pode ser nulo.");
        }
        this.servico = servico;

        montarComponentes();
        atualizarRelatorios();
    }

    // Recalcula e mostra os relatórios com os dados atuais
    public void atualizarRelatorios() {
        areaTexto.setText(montarTexto());
        areaTexto.setCaretPosition(0);
    }

    // Área de texto só de leitura e botão para recalcular
    private void montarComponentes() {
        setLayout(new BorderLayout(8, 8));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        areaTexto.setEditable(false);
        areaTexto.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 13));
        areaTexto.setMargin(new Insets(8, 8, 8, 8));

        botaoAtualizar.addActionListener(e -> atualizarRelatorios());

        JPanel botoes = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        botoes.add(botaoAtualizar);

        add(new JScrollPane(areaTexto), BorderLayout.CENTER);
        add(botoes, BorderLayout.SOUTH);
    }

    // Monta o texto dos quatro relatórios: faturamento, situações, mais vendidos e estoque baixo
    private String montarTexto() {
        StringBuilder texto = new StringBuilder();

        texto.append("FATURAMENTO\n");
        texto.append("  Total faturado: ").append(Formatador.formatarMoeda(servico.faturamentoTotal())).append('\n');
        texto.append("  (não conta pedidos cancelados nem aguardando pagamento)\n\n");

        texto.append("PEDIDOS POR SITUAÇÃO\n");
        for (Map.Entry<StatusPedido, Integer> linha : servico.pedidosPorSituacao().entrySet()) {
            texto.append(String.format("  %-24s %d%n", linha.getKey().getDescricao() + ":", linha.getValue()));
        }
        texto.append('\n');

        texto.append("PRODUTOS MAIS VENDIDOS (top ").append(TOP_MAIS_VENDIDOS).append(")\n");
        Map<Produto, Integer> vendidos = servico.maisVendidos(TOP_MAIS_VENDIDOS);
        if (vendidos.isEmpty()) {
            texto.append("  Nenhuma venda registrada.\n");
        }
        int posicao = 1;
        for (Map.Entry<Produto, Integer> linha : vendidos.entrySet()) {
            texto.append(String.format("  %d. %-28s %d un.%n", posicao, linha.getKey().getNome(), linha.getValue()));
            posicao++;
        }
        texto.append('\n');

        texto.append("PRODUTOS FÍSICOS COM ESTOQUE BAIXO (até ")
                .append(RelatorioServico.LIMITE_ESTOQUE_BAIXO).append(" un.)\n");
        List<ProdutoFisico> baixos = servico.produtosComEstoqueBaixo();
        if (baixos.isEmpty()) {
            texto.append("  Nenhum produto com estoque baixo.\n");
        }
        for (ProdutoFisico produto : baixos) {
            texto.append(String.format("  %-30s %d un.%n", produto.getNome(), produto.getEstoque()));
        }

        return texto.toString();
    }
}