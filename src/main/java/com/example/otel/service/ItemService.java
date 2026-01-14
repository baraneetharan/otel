package com.example.otel.service;

import com.example.otel.entity.Item;
import com.example.otel.repository.ItemRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class ItemService {
    private final ItemRepository itemRepository;

    public List<Item> getAllItems() {
        log.info("Fetching all items from service");
        return itemRepository.findAll();
    }
    
    public Item createItem(Item item) {
        log.info("Creating item: {}", item);
        return itemRepository.save(item);
    }
    
    public Item getItem(Long id) {
        log.info("Getting item by id: {}", id);
        return itemRepository.findById(id).orElse(null);
    }
    
    public Item updateItem(Long id, Item item) {
        log.info("Updating item: {}", item);
        return itemRepository.findById(id)
                .map(savedItem -> {
                    savedItem.setName(item.getName());
                    return itemRepository.save(savedItem);
                }).orElse(null);
    }
    
    public void deleteItem(Long id) {
        log.info("Deleting item by id: {}", id);
        itemRepository.deleteById(id);
    }
    

}
