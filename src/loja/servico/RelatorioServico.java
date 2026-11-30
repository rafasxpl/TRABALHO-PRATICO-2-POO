package loja.servico;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import loja.modelo.pedido.ItemPedido;
import loja.modelo.pedido.Pedido;
import loja.modelo.pedido.StatusPedido;
import loja.modelo.produto.Produto;
import loja.modelo.produto.ProdutoFisico;

// Calcula os relatórios do administrador a partir dos pedidos e dos produtos.
// Só lê os dados: não altera pedido nem estoque.
public class RelatorioServico {
    // Um produto físico com esta quantidade (ou menos) em estoque entra no relatório de estoque baixo
    public static final int LIMITE_ESTOQUE_BAIXO = 5;

    private final PedidoServico pedidoServico;
    private final ProdutoServico produtoServico;

    // Recebe os serviços de onde os relatórios tiram os pedidos e os produtos
    public RelatorioServico(PedidoServico pedidoServico, ProdutoServico produtoServico) {
        this.pedidoServico = pedidoServico;
        this.produtoServico = produtoServico;
    }

    // Soma o total dos pedidos que geraram receita:
    // fica de fora o que foi cancelado e o que ainda aguarda pagamento
    public double faturamentoTotal() {
        double soma = 0;
        for (Pedido pedido : pedidoServico.listar()) {
            StatusPedido status = pedido.getStatus();
            if (status != StatusPedido.CANCELADO && status != StatusPedido.AGUARDANDO_PAGAMENTO) {
                soma += pedido.getTotal();
            }
        }
        return soma;
    }

    // Quantos pedidos existem em cada situação (inclui as situações com zero pedidos)
    public Map<StatusPedido, Integer> pedidosPorSituacao() {
        Map<StatusPedido, Integer> contagem = new EnumMap<>(StatusPedido.class);
        for (StatusPedido status : StatusPedido.values()) {
            contagem.put(status, 0);
        }
        for (Pedido pedido : pedidoServico.listar()) {
            contagem.put(pedido.getStatus(), contagem.get(pedido.getStatus()) + 1);
        }
        return contagem;
    }

    // Produtos mais vendidos (soma das quantidades dos pedidos não cancelados),
    // do maior para o menor, limitado a "limite" produtos
    public Map<Produto, Integer> maisVendidos(int limite) {
        // O agrupamento é pelo código do produto, para não depender de equals/hashCode
        Map<Integer, Produto> produtosPorCodigo = new HashMap<>();
        Map<Integer, Integer> quantidades = new HashMap<>();

        for (Pedido pedido : pedidoServico.listar()) {
            if (pedido.getStatus() == StatusPedido.CANCELADO) {
                continue;
            }
            for (ItemPedido item : pedido.getItens()) {
                int codigo = item.getProduto().getCodigo();
                produtosPorCodigo.put(codigo, item.getProduto());
                quantidades.merge(codigo, item.getQuantidade(), Integer::sum);
            }
        }

        List<Map.Entry<Integer, Integer>> ordenados = new ArrayList<>(quantidades.entrySet());
        ordenados.sort((a, b) -> b.getValue().compareTo(a.getValue()));

        // LinkedHashMap mantém a ordem decrescente
        Map<Produto, Integer> resultado = new LinkedHashMap<>();
        for (Map.Entry<Integer, Integer> entrada : ordenados) {
            if (resultado.size() >= limite) {
                break;
            }
            resultado.put(produtosPorCodigo.get(entrada.getKey()), entrada.getValue());
        }
        return resultado;
    }

    // Produtos físicos com pouco estoque, do menor para o maior
    public List<ProdutoFisico> produtosComEstoqueBaixo() {
        List<ProdutoFisico> baixos = new ArrayList<>();
        for (Produto produto : produtoServico.listar()) {
            // Downcast: só o produto físico tem estoque a controlar
            if (produto instanceof ProdutoFisico) {
                ProdutoFisico fisico = (ProdutoFisico) produto;
                if (fisico.getEstoque() <= LIMITE_ESTOQUE_BAIXO) {
                    baixos.add(fisico);
                }
            }
        }
        baixos.sort((a, b) -> Integer.compare(a.getEstoque(), b.getEstoque()));
        return baixos;
    }
}