package com.kfir.inventory_be.servicesImpl;

import com.kfir.inventory_be.models.Item;
import com.kfir.inventory_be.models.ItemType;
import com.kfir.inventory_be.repositories.ItemsRepository;
import com.kfir.inventory_be.services.ItemTypesService;
import com.kfir.inventory_be.services.ItemsService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.*;

@Service
@RequiredArgsConstructor
public class ItemsServiceImpl implements ItemsService {

    private final ItemsRepository repo;

    private final ItemTypesService itService;


    @Override
    public List<Item> findAll() {
        return repo.findAll();
    }

    @Override
    public Iterable<Item> findAllById(Iterable<UUID> ids) {
        return repo.findAllById(ids);
    }

    @Override
    public Item findItemById(UUID id) {
        return repo.findItemById(id);
    }


    @Override
    public List<Item> getAllItemsByType(){
        List<ItemType> basicTypes = itService.findAllByBasic(true);

        List<Item> foundItems = new ArrayList<>();

        for(ItemType type: basicTypes){
            foundItems.addAll(repo.findAllByEmbeddedTypeId(type.getId()));
        }

        return foundItems;
    }

    @Override
    public Item saveOrUpdateItem(Item item) {
        keepNotes(item);
        return repo.save(item);
    }

    @Override
    public void deleteItemById(UUID id) {
        repo.deleteItemById(id);
    }

    @Override
    public List<Item> getAllByIsInStock(boolean isInStock) {
        return repo.getAllByIsInStock(isInStock);
    }

    @Override
    public List<Item> getAllByLinkedPersonIsNotNull() {
        return repo.getAllByLinkedPersonIsNotNull();
    }

    @Override
    public List<Item> saveAll(List<Item> items) {
        if (items != null) {
            items.forEach(this::keepNotes);
        }
        return repo.saveAll(items);
    }

    // A save that does not send notes keeps the ones already stored.
    // An empty list is an explicit clear.
    private void keepNotes(Item item) {
        if (item == null || item.getNotes() != null || item.getId() == null) {
            return;
        }
        Item existing = repo.findItemById(item.getId());
        if (existing != null) {
            item.setNotes(existing.getNotes());
        }
    }

    @Override
    public List<Item> findAllByExpirationDateIsBefore(LocalDate today){
        return repo.findAllByExpirationDateIsBefore(today);
    }

    public List<Item> findAllByExpirationDateIsBetween(LocalDate today, LocalDate todayPlus1Month){
        return repo.findAllByExpirationDateIsBetween(today,todayPlus1Month);
    }

    @Override
    public Map<String,List<Item>> getAllItemsInCategories() {

        Map<String ,List<Item>> categorizedItems = new HashMap<>();

        List<Item> allItems = findAll();

        for (Item item : allItems) {
            if (item.getType().getTypeId().contains("-")) {
                continue;
            }

            String itemDisplayName = item.getType().getDisplayName();
            categorizedItems.computeIfAbsent(itemDisplayName, k -> new ArrayList<>()).add(item);
        }

        return categorizedItems;
    }
}
