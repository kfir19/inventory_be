package com.kfir.inventory_be.controllers;

import com.kfir.inventory_be.models.Item;
import com.kfir.inventory_be.models.dto.ItemDTO;
import com.kfir.inventory_be.services.ItemsService;
import com.kfir.inventory_be.utils.ObjectMapperUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/items")
@CrossOrigin(origins = {"http://localhost:3000", "http://localhost:3001"})
@RequiredArgsConstructor
public class ItemsRestController {

    private final ItemsService itemsService;

    @GetMapping(value = "/")
    public List<ItemDTO> getAllItems() {
        return ObjectMapperUtils.mapAll(itemsService.findAll(), ItemDTO.class);
    }

    @GetMapping(value = "/byId/{id}")
    public ItemDTO getItemById(@PathVariable("id") UUID itemId) {
        return ObjectMapperUtils.map(itemsService.findItemById(itemId), ItemDTO.class);
    }

    @GetMapping(value = "/byBasicType")
    public List<ItemDTO> getAllItemsByType() {
        return ObjectMapperUtils.mapAll(itemsService.getAllItemsByType(), ItemDTO.class);
    }

    @GetMapping(value = "/getAllItemsInCategories")
    public Map<String, List<Item>> getAllItemsInCategories() {
        return ObjectMapperUtils.map(itemsService.getAllItemsInCategories(), Map.class);
    }

    @PostMapping(value = "/save")
    public ResponseEntity<ItemDTO> saveOrUpdateItem(@RequestBody ItemDTO itemDTO) {
        itemsService.saveOrUpdateItem(ObjectMapperUtils.map(itemDTO, Item.class));
        return new ResponseEntity<>(HttpStatus.CREATED);
    }

    @PostMapping(value = "/saveAll")
    public ResponseEntity<List<ItemDTO>> saveAllItems(@RequestBody List<ItemDTO> itemDTOs) {
        itemsService.saveAll(ObjectMapperUtils.mapAll(itemDTOs, Item.class));
        return new ResponseEntity<>(HttpStatus.CREATED);
    }

    @DeleteMapping(value = "/delete/{itemId}")
    public ResponseEntity<ItemDTO> deleteItemById(@PathVariable("itemId") UUID itemId) {
        itemsService.deleteItemById(itemId);
        return new ResponseEntity<>(HttpStatus.OK);
    }

    @GetMapping(value = "/byInStock/{isInStock}")
    public List<ItemDTO> getAllItemsByIsInStock(@PathVariable("isInStock") boolean itemInStock) {
        return ObjectMapperUtils.mapAll(itemsService.getAllByIsInStock(itemInStock), ItemDTO.class);
    }

    @GetMapping(value = "/byLinkedPersonNotNull")
    public List<ItemDTO> getItemsByLinkedPersonNotNull() {
        return ObjectMapperUtils.mapAll(itemsService.getAllByLinkedPersonIsNotNull(), ItemDTO.class);
    }

    @GetMapping(value = "/expiredItems")
    public List<ItemDTO> getAllExpiredItems() {
        List<Item> expiredItems = itemsService.findAllByExpirationDateIsBefore(LocalDate.now());
        return ObjectMapperUtils.mapAll(expiredItems, ItemDTO.class);
    }

    @GetMapping(value = "/aboutToBeExpiredItems")
    public List<ItemDTO> getAllAboutToBeExpiredItems() {
        List<Item> aboutToBeExpiredItems = itemsService.findAllByExpirationDateIsBetween(LocalDate.now().plusDays(1), LocalDate.now().plusMonths(1));
        return ObjectMapperUtils.mapAll(aboutToBeExpiredItems, ItemDTO.class);
    }
}
