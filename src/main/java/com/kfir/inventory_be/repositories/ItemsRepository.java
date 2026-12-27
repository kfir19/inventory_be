package com.kfir.inventory_be.repositories;

import com.kfir.inventory_be.models.Item;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.mongodb.repository.Query;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

public interface ItemsRepository extends MongoRepository<Item, UUID> {

    List<Item> findAll();

    Iterable<Item> findAllById(Iterable<UUID> ids);

    // Match on the id only: comparing the whole embedded type misses items saved
    // before a field was added to ItemType.
    @Query("{ 'type._id': ?0 }")
    List<Item> findAllByEmbeddedTypeId(UUID typeId);

    Item findItemById(UUID id);

    Item save(Item item);

    void deleteItemById(UUID id);

    List<Item> getAllByIsInStock(boolean isInStock);

    List<Item> getAllByLinkedPersonIsNotNull();

    List<Item> findAllByExpirationDateIsBefore(LocalDate today);

    List<Item> findAllByExpirationDateIsBetween(LocalDate today, LocalDate todayPlus1Month);
    @Override
    <S extends Item> List<S> saveAll(Iterable<S> entities);
}
