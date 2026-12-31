package serverest.model;

import java.util.List;

/** Corpo enviado na criação do carrinho. */
public record Carrinho(List<Item> produtos) {

    public record Item(String idProduto, int quantidade) {
    }

    public static Carrinho com(String idProduto, int quantidade) {
        return new Carrinho(List.of(new Item(idProduto, quantidade)));
    }
}
