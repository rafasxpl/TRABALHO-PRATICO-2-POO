
package loja.repositorio;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import loja.excecao.LojaException;
import loja.excecao.PersistenciaException;

public abstract class Repositorio<T> {

    protected List<T> itens = new ArrayList<>();
    private final String caminhoArquivo;

    protected Repositorio(String caminhoArquivo) {
        this.caminhoArquivo = caminhoArquivo;
    }

    // Converte uma linha do arquivo em um objeto.
    protected abstract T deLinha(String linha) throws PersistenciaException;

    // Converte um objeto em uma linha para salvar no arquivo.
    protected abstract String paraLinha(T item);

    // Carrega os dados do arquivo para a memória.
    public void carregar() throws PersistenciaException {
        itens.clear();

        List<String> linhas = ArquivoTexto.lerLinhas(caminhoArquivo);

        for (String linha : linhas) {
            if (linha == null || linha.isBlank()) {
                continue;
            }

            itens.add(deLinha(linha));
        }
    }

    // Salva os dados da memória no arquivo.
    public void salvar() throws PersistenciaException {
        List<String> linhas = new ArrayList<>();

        for (T item : itens) {
            linhas.add(paraLinha(item));
        }

        ArquivoTexto.gravarLinhas(caminhoArquivo, linhas);
    }

    // Adiciona um item ao repositório.
    public void adicionar(T item) throws LojaException {
        itens.add(item);
    }

    // Remove um item do repositório.
    public void remover(T item) {
        itens.remove(item);
    }

    // Retorna uma lista não modificável.
    public List<T> listar() {
        return Collections.unmodifiableList(itens);
    }
}
