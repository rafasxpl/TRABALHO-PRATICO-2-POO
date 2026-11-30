
package loja.repositorio;

import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;

import loja.modelo.produto.Produto;
import loja.modelo.produto.ProdutoFisico;
import loja.modelo.produto.ProdutoDigital;

import loja.excecao.DadoInvalidoException;
import loja.excecao.PersistenciaException;
import loja.excecao.ProdutoNaoEncontradoException;

public class RepositorioProdutos extends Repositorio<Produto> {

    public RepositorioProdutos() {
        this(Paths.get("dados", "produtos.txt"));
    }

    public RepositorioProdutos(Path arquivo) {
        super(arquivo.toString());
    }

    @Override
    public void adicionar(Produto produto) throws DadoInvalidoException {

        if (produto == null) {
            throw new DadoInvalidoException("Produto não informado.");
        }

        for (Produto p : itens) {
            if (p.getCodigo() == produto.getCodigo()) {
                throw new DadoInvalidoException(
                    "Já existe um produto com esse código."
                );
            }
        }

        itens.add(produto);
    }

    public Produto buscarPorCodigo(int codigo)
            throws ProdutoNaoEncontradoException {

        for (Produto p : itens) {
            if (p.getCodigo() == codigo) {
                return p;
            }
        }

        throw new ProdutoNaoEncontradoException(
            "Produto de código " + codigo + " não encontrado."
        );
    }

    public void remover(int codigo)
            throws ProdutoNaoEncontradoException {

        Produto produto = buscarPorCodigo(codigo);
        super.remover(produto);
    }

    public void alterar(Produto produto)
            throws DadoInvalidoException, ProdutoNaoEncontradoException {

        if (produto == null) {
            throw new DadoInvalidoException("Produto não informado.");
        }

        Produto atual = buscarPorCodigo(produto.getCodigo());

        if (atual instanceof ProdutoFisico
                && produto instanceof ProdutoFisico) {

            ProdutoFisico atualFisico = (ProdutoFisico) atual;
            ProdutoFisico novoFisico = (ProdutoFisico) produto;

            atual.setNome(novoFisico.getNome());
            atual.setDescricao(novoFisico.getDescricao());
            atual.setCategoria(novoFisico.getCategoria());
            atual.setPreco(novoFisico.getPreco());

            atualFisico.setPesoKg(novoFisico.getPesoKg());
            atualFisico.setEstoque(novoFisico.getEstoque());

        } else if (atual instanceof ProdutoDigital
                && produto instanceof ProdutoDigital) {

            ProdutoDigital atualDigital = (ProdutoDigital) atual;
            ProdutoDigital novoDigital = (ProdutoDigital) produto;

            atual.setNome(novoDigital.getNome());
            atual.setDescricao(novoDigital.getDescricao());
            atual.setCategoria(novoDigital.getCategoria());
            atual.setPreco(novoDigital.getPreco());

            atualDigital.setTamanhoArquivoMb(
                novoDigital.getTamanhoArquivoMb()
            );

        } else {
            throw new DadoInvalidoException(
                "Não é possível alterar o tipo de um produto existente."
            );
        }
    }

    @Override
    protected Produto deLinha(String linha) throws PersistenciaException {

        String[] dados = linha.split(";", -1);

        if (dados.length < 7) {
            throw new PersistenciaException(
                "Linha incompleta no arquivo: " + linha
            );
        }

        try {
            String tipo = dados[0];

            int codigo = Integer.parseInt(dados[1]);
            String nome = dados[2];
            String descricao = dados[3];
            String categoria = dados[4];
            double preco = Double.parseDouble(dados[5]);

            if (tipo.equals("FISICO") && dados.length == 8) {

                double peso = Double.parseDouble(dados[6]);
                int estoque = Integer.parseInt(dados[7]);

                return new ProdutoFisico(
                    codigo,
                    nome,
                    descricao,
                    categoria,
                    preco,
                    peso,
                    estoque
                );

            } else if (tipo.equals("DIGITAL") && dados.length == 7) {

                double tamanho = Double.parseDouble(dados[6]);

                return new ProdutoDigital(
                    codigo,
                    nome,
                    descricao,
                    categoria,
                    preco,
                    tamanho
                );

            } else {
                throw new IllegalArgumentException(
                    "Tipo ou quantidade de campos inválidos."
                );
            }

        } catch (IllegalArgumentException | DadoInvalidoException e) {

            throw new PersistenciaException(
                "Erro ao interpretar a linha: " + linha, e
            );
        }
    }

    @Override
    protected String paraLinha(Produto produto) {
        return produto.paraLinha();
    }

    public List<Produto> listarPorCategoria(String categoria) {

        List<Produto> resultado = new ArrayList<>();

        for (Produto produto : itens) {
            if (produto.getCategoria().equalsIgnoreCase(categoria)) {
                resultado.add(produto);
            }
        }

        return resultado;
    }
}
