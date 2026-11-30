package loja.visao.admin;

import java.util.ArrayList;
import java.util.List;
import javax.swing.table.AbstractTableModel;
import loja.modelo.pedido.Pedido;
import loja.visao.comum.Formatador;

// Adapta uma lista de pedidos para a JTable do PainelPedidos.
// Os pedidos aparecem do mais recente para o mais antigo.
public class PedidoTableModel extends AbstractTableModel {
    private static final String[] COLUNAS = {"Nº", "Data", "Cliente", "Pagamento", "Total", "Situação"};

    private static final int COL_NUMERO = 0;
    private static final int COL_DATA = 1;
    private static final int COL_CLIENTE = 2;
    private static final int COL_PAGAMENTO = 3;
    private static final int COL_TOTAL = 4;
    private static final int COL_SITUACAO = 5;

    private List<Pedido> pedidos = new ArrayList<>();

    // Troca os dados exibidos, ordenando do número maior para o menor
    public void setPedidos(List<Pedido> novaLista) {
        List<Pedido> copia = new ArrayList<>(novaLista);
        copia.sort((a, b) -> Integer.compare(b.getNumero(), a.getNumero()));
        this.pedidos = copia;
        fireTableDataChanged();
    }

    // Pedido da linha informada
    public Pedido getPedidoAt(int linha) {
        return pedidos.get(linha);
    }

    @Override
    public int getRowCount() {
        return pedidos.size();
    }

    @Override
    public int getColumnCount() {
        return COLUNAS.length;
    }

    @Override
    public String getColumnName(int coluna) {
        return COLUNAS[coluna];
    }

    @Override
    public Object getValueAt(int linha, int coluna) {
        Pedido p = pedidos.get(linha);

        switch (coluna) {
            case COL_NUMERO:
                return p.getNumero();
            case COL_DATA:
                return Formatador.formatarData(p.getData());
            case COL_CLIENTE:
                return p.getCliente().getNome();
            case COL_PAGAMENTO:
                // Polimorfismo: cada forma de pagamento descreve a si mesma
                return p.getFormaPagamento() == null ? "-" : p.getFormaPagamento().getDescricao();
            case COL_TOTAL:
                return Formatador.formatarMoeda(p.getTotal());
            case COL_SITUACAO:
                return p.getStatus().getDescricao();
            default:
                return "";
        }
    }
}