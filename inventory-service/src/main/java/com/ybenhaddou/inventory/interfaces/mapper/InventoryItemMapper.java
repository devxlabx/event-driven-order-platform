package com.ybenhaddou.inventory.interfaces.mapper;

import com.ybenhaddou.inventory.domain.model.InventoryItem;
import com.ybenhaddou.inventory.interfaces.dto.InventoryItemDto;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.List;

/**
 * Mapper MapStruct pour la conversion entre le modèle de domaine et les DTOs REST.
 *
 * @author Yassim BEN HADDOU
 */
@Mapper(componentModel = "spring")
public interface InventoryItemMapper {

    /**
     * Convertit un article de domaine en DTO de réponse.
     *
     * @param item article du domaine
     * @return DTO de réponse
     */
    @Mapping(target = "totalQuantity", expression = "java(item.getQuantiteTotale())")
    InventoryItemDto toDto(InventoryItem item);

    /**
     * Convertit une liste d'articles de domaine en liste de DTOs.
     *
     * @param items liste d'articles du domaine
     * @return liste de DTOs
     */
    List<InventoryItemDto> toDtoList(List<InventoryItem> items);
}
