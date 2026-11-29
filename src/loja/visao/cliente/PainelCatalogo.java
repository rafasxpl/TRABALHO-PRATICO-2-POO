package loja.visao.cliente;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.util.List;

import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JTable;
import javax.swing.SpinnerNumberModel;
import javax.swing.table.DefaultTableModel;

import loja.excecao.LojaException;
import loja.modelo.produto.Produto;
import loja.modelo.produto.ProdutoDigital;
import loja.modelo.produto.ProdutoFisico;
import loja.modelo.usuario.Cliente;
import loja.servico.ProdutoServico;
import loja.visao.comum.Formatador;


public class PainelCatalogo extends JPanel {

    private final ProdutoServico produtoServico;
    private final Cliente cliente;
    private final Runnable aoAdicionarAoCarrinho;

    private DefaultTableModel modeloTabela;
    private JTable tabela;
    private JComboBox<String> filtroCategoria;
    private JSpinner spinnerQuantidade;

    /**
     * @param aoAdicionarAoCarrinho chamado apos adicionar um item com sucesso para a tela principal atualizar o painel do carrinho
     */
    public PainelCatalogo(ProdutoServico produtoServico, Cliente cliente, Runnable aoAdicionarAoCarrinho) {
        super(new BorderLayout());
        this.produtoServico = produtoServico;
        this.cliente = cliente;
        this.aoAdicionarAoCarrinho = aoAdicionarAoCarrinho;
        montarComponentes();
        carregarProdutos();
    }

    private void montarComponentes() {
        String[] colunas = {"Codigo", "Nome", "Categoria", "Preco", "Tipo", "Disponibilidade"};
        modeloTabela = new DefaultTableModel(colunas, 0) {
            @Override
            public boolean isCellEditable(int linha, int coluna) {
                return false;
            }
        };
        tabela = new JTable(modeloTabela);
        add(new JScrollPane(tabela), BorderLayout.CENTER);

        filtroCategoria = new JComboBox<>();
        filtroCategoria.addItem("Todas as categorias");
        filtroCategoria.addActionListener(e -> carregarProdutos());
        JPanel painelTopo = new JPanel(new FlowLayout(FlowLayout.LEFT));
        painelTopo.add(new JLabel("Categoria:"));
        painelTopo.add(filtroCategoria);
        add(painelTopo, BorderLayout.NORTH);

        spinnerQuantidade = new JSpinner(new SpinnerNumberModel(1, 1, 999, 1));
        JButton botaoAdicionar = new JButton("Adicionar ao carrinho");
        botaoAdicionar.addActionListener(e -> adicionarSelecionado());
        JPanel painelInferior = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        painelInferior.add(new JLabel("Quantidade:"));
        painelInferior.add(spinnerQuantidade);
        painelInferior.add(botaoAdicionar);
        add(painelInferior, BorderLayout.SOUTH);
    }

    // Recarrega a tabela a partir do catalogo atual. Util para chamar depois de um cadastro no painel do admin
    public void carregarProdutos() {
        List<Produto> produtos = produtoServico.listar();

        // mantem o filtro de categorias atualizado sem perder a selecao atual
        String categoriaAtual = (String) filtroCategoria.getSelectedItem();
        filtroCategoria.removeAllItems();
        filtroCategoria.addItem("Todas as categorias");
        produtos.stream().map(Produto::getCategoria).distinct().sorted()
                .forEach(filtroCategoria::addItem);
        if (categoriaAtual != null) {
            filtroCategoria.setSelectedItem(categoriaAtual);
        }
        String filtro = (String) filtroCategoria.getSelectedItem();

        modeloTabela.setRowCount(0);
        for (Produto produto : produtos) {
            boolean passaNoFiltro = filtro == null || filtro.equals("Todas as categorias")
                    || filtro.equals(produto.getCategoria());
            if (!passaNoFiltro) {
                continue;
            }
            modeloTabela.addRow(new Object[]{
                    produto.getCodigo(),
                    produto.getNome(),
                    produto.getCategoria(),
                    Formatador.formatarMoeda(produto.getPreco()),
                    produto.getTipo(),
                    descreverDisponibilidade(produto)
            });
        }
    }

    private String descreverDisponibilidade(Produto produto) {
        if (produto instanceof ProdutoFisico) {
            ProdutoFisico fisico = (ProdutoFisico) produto; // DOWNCASTING
            return fisico.getEstoque() + " un. em estoque";
        } else if (produto instanceof ProdutoDigital) {
            ProdutoDigital digital = (ProdutoDigital) produto; // DOWNCASTING
            return digital.getTamanhoArquivoMb() + " MB (download imediato)";
        }
        return "-";
    }

    private void adicionarSelecionado() {
        int linha = tabela.getSelectedRow();
        if (linha == -1) {
            JOptionPane.showMessageDialog(this, "Selecione um produto na tabela.",
                    "Aviso", JOptionPane.WARNING_MESSAGE);
            return;
        }
        int codigo = (int) modeloTabela.getValueAt(linha, 0);
        int quantidade = (int) spinnerQuantidade.getValue();
        try {
            Produto produto = produtoServico.buscarPorCodigo(codigo);
            cliente.getCarrinho().adicionar(produto, quantidade);
            JOptionPane.showMessageDialog(this, "Produto adicionado ao carrinho!");
            if (aoAdicionarAoCarrinho != null) {
                aoAdicionarAoCarrinho.run();
            }
        } catch (LojaException e) {
            // Cobre tanto ProdutoNaoEncontradoException quanto EstoqueInsuficienteException.
            JOptionPane.showMessageDialog(this, e.getMessage(), "Erro", JOptionPane.ERROR_MESSAGE);
        }
    }
}
