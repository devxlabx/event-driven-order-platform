package com.ybenhaddou.inventory.infrastructure.persistence.repository;

import com.ybenhaddou.inventory.infrastructure.persistence.entity.InventoryItemEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

/**
 * Repository JPA pour la table des articles d'inventaire.
 *
 * @author Yassim BEN HADDOU
 */
public interface JpaInventoryItemRepository extends JpaRepository<InventoryItemEntity, String> {

    /**
     * Recherche plusieurs articles par leurs identifiants produit.
     *
     * @param productIds liste des identifiants produit
     * @return liste des entités trouvées
     */
    List<InventoryItemEntity> findAllByProductIdIn(List<String> productIds);
}
