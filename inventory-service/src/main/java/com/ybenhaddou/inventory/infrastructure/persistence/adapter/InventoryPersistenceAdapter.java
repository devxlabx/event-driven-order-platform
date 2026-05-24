package com.ybenhaddou.inventory.infrastructure.persistence.adapter;

import com.ybenhaddou.inventory.domain.model.InventoryItem;
import com.ybenhaddou.inventory.domain.port.out.InventoryRepository;
import com.ybenhaddou.inventory.infrastructure.persistence.entity.InventoryItemEntity;
import com.ybenhaddou.inventory.infrastructure.persistence.repository.JpaInventoryItemRepository;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;

/**
 * Adaptateur de persistance implémentant le port sortant {@link InventoryRepository}.
 * <p>
 * Assure la traduction entre le modèle de domaine {@link InventoryItem}
 * et les entités JPA {@link InventoryItemEntity}.
 * </p>
 *
 * @author Yassim BEN HADDOU
 */
@Component
public class InventoryPersistenceAdapter implements InventoryRepository {

    private final JpaInventoryItemRepository jpaInventoryItemRepository;

    public InventoryPersistenceAdapter(JpaInventoryItemRepository jpaInventoryItemRepository) {
        this.jpaInventoryItemRepository = jpaInventoryItemRepository;
    }

    @Override
    public InventoryItem sauvegarder(InventoryItem item) {
        InventoryItemEntity entity = toEntity(item);
        return toDomain(jpaInventoryItemRepository.save(entity));
    }

    @Override
    public List<InventoryItem> sauvegarderTous(List<InventoryItem> items) {
        List<InventoryItemEntity> entities = items.stream()
                .map(this::toEntity)
                .toList();
        return jpaInventoryItemRepository.saveAll(entities).stream()
                .map(this::toDomain)
                .toList();
    }

    @Override
    public Optional<InventoryItem> trouverParProductId(String productId) {
        return jpaInventoryItemRepository.findById(productId).map(this::toDomain);
    }

    @Override
    public List<InventoryItem> trouverParProductIds(List<String> productIds) {
        return jpaInventoryItemRepository.findAllByProductIdIn(productIds).stream()
                .map(this::toDomain)
                .toList();
    }

    @Override
    public List<InventoryItem> trouverTous() {
        return jpaInventoryItemRepository.findAll().stream()
                .map(this::toDomain)
                .toList();
    }

    @Override
    public void supprimerTous() {
        jpaInventoryItemRepository.deleteAll();
    }

    // --- Mappings Domaine → Entité ---

    private InventoryItemEntity toEntity(InventoryItem item) {
        InventoryItemEntity entity = new InventoryItemEntity();
        entity.setProductId(item.getProductId());
        entity.setProductName(item.getProductName());
        entity.setAvailableQuantity(item.getAvailableQuantity());
        entity.setReservedQuantity(item.getReservedQuantity());
        entity.setUpdatedAt(item.getUpdatedAt());
        return entity;
    }

    // --- Mappings Entité → Domaine ---

    private InventoryItem toDomain(InventoryItemEntity entity) {
        InventoryItem item = new InventoryItem();
        item.setProductId(entity.getProductId());
        item.setProductName(entity.getProductName());
        item.setAvailableQuantity(entity.getAvailableQuantity());
        item.setReservedQuantity(entity.getReservedQuantity());
        item.setUpdatedAt(entity.getUpdatedAt());
        return item;
    }
}
