package serverest.factory;

import serverest.model.Produto;

import java.util.UUID;

/** Cria produtos com nome único, porque a API não aceita nomes repetidos. */
public final class ProdutoFactory {

    private ProdutoFactory() {
    }

    public static Produto comEstoque(int quantidade) {
        return criar(150, quantidade);
    }

    public static Produto comPrecoEEstoque(int preco, int quantidade) {
        return criar(preco, quantidade);
    }

    private static Produto criar(int preco, int quantidade) {
        return new Produto("Produto qa-" + UUID.randomUUID(), preco, "Produto de teste", quantidade);
    }
}
