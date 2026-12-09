package com.pizzify.inventory.domain.aggregate;

import com.pizzify.inventory.domain.validator.RecipeValidator;
import com.pizzify.shared.domain.common.AggregateRoot;
import com.pizzify.shared.domain.exception.DomainException;
import com.pizzify.shared.domain.exception.NotificationException;
import com.pizzify.shared.domain.validation.ValidationHandler;
import com.pizzify.shared.domain.validation.handler.Notification;

import java.util.List;
import java.util.UUID;

/**
 * Ficha técnica (receita de consumo): vincula um produto do catálogo aos insumos que ele consome por
 * unidade. No máximo uma por produto. A referência ao produto é apenas um {@link UUID} opaco (sem FK
 * cross-context); a existência do produto e dos insumos é garantida pelo {@code RecipeDefinitionService}.
 * Aggregate Root.
 */
public final class Recipe extends AggregateRoot<RecipeId> {

    private final UUID productId;
    private List<RecipeItem> items;

    Recipe(final RecipeId id, final UUID productId, final List<RecipeItem> items) {
        super(id);
        this.productId = productId;
        this.items = items;
    }

    /**
     * Cria uma ficha técnica validando produto/itens; acumula as violações num único {@link Notification}.
     *
     * @throws DomainException quando a ficha é inválida ({@code inventory.recipe.item.invalid}).
     */
    public static Recipe define(final UUID productId, final List<RecipeItem> items) {
        final Recipe recipe = Recipe.builder()
            .id(RecipeId.newId())
            .productId(productId)
            .items(items)
            .build();
        validateOrThrow(recipe);
        return recipe;
    }

    /**
     * Ponto único de montagem do agregado. O {@link #build()} reconstitui sem validar (confia nos dados),
     * aplicando a cópia defensiva null-safe dos itens; as fábricas de negócio ({@link #define}) montam por aqui.
     */
    public static RecipeBuilder builder() {
        return new RecipeBuilder();
    }

    /**
     * Redefine os itens da ficha (mantém o produto e o id), revalidando. Usado no upsert.
     *
     * @throws DomainException quando a ficha redefinida é inválida ({@code inventory.recipe.item.invalid}).
     */
    public void redefine(final List<RecipeItem> items) {
        this.items = items == null ? List.of() : List.copyOf(items);
        validateOrThrow(this);
    }

    private static void validateOrThrow(final Recipe recipe) {
        final Notification notification = Notification.create();
        recipe.validate(notification);
        if (notification.hasErrors()) {
            throw NotificationException.with(notification.getErrors());
        }
    }

    @Override
    public void validate(final ValidationHandler handler) {
        new RecipeValidator(this, handler).validate();
    }

    public UUID getProductId() {
        return productId;
    }

    public List<RecipeItem> getItems() {
        return items;
    }
}
