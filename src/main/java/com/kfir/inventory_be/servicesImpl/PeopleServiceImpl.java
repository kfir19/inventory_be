package com.kfir.inventory_be.servicesImpl;

import com.kfir.inventory_be.data.PeopleToItems;
import com.kfir.inventory_be.data.PersonToItems;
import com.kfir.inventory_be.models.Item;
import com.kfir.inventory_be.models.Person;
import com.kfir.inventory_be.repositories.PeopleRepository;
import com.kfir.inventory_be.services.ItemsService;
import com.kfir.inventory_be.services.PeopleService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class PeopleServiceImpl implements PeopleService {

    private final PeopleRepository repo;

    private final ItemsService itemsService;

    @Override
    public List<Person> findAll() {
        return repo.findAll();
    }

    @Override
    public Optional<Person> findById(UUID id) {
        return repo.findById(id);
    }

    @Override
    public Person saveOrUpdatePerson(Person person) {
        keepNotes(person);
        return repo.save(person);
    }

    @Override
    public List<Person> saveAll(List<Person> people) {
        if (people != null) {
            people.forEach(this::keepNotes);
        }
        return repo.saveAll(people);
    }

    // A save that does not send notes keeps the ones already stored.
    // An empty list is an explicit clear.
    private void keepNotes(Person person) {
        if (person == null || person.getNotes() != null || person.getId() == null) {
            return;
        }
        repo.findById(person.getId()).ifPresent(existing -> person.setNotes(existing.getNotes()));
    }

    @Override
    public void deleteById(UUID id) {
        repo.deleteById(id);
    }

    @Override
    public List<Person> getAllByLinkedItemsIsNotNull() {
        return repo.getAllByLinkedItemsIsNotNull();
    }

    @Override
    public List<Person> getAllByLinkedItemsNotEmpty(){
        List<Person> people = repo.getAllByLinkedItemsIsNotNull();
        return people.stream().filter(person -> !person.getLinkedItems().isEmpty()).collect(Collectors.toList());
    }

    public List<Person> getAllBySuggestedItemsIsNotNull() {
        return repo.getAllBySuggestedItemsIsNotNull();
    }

    @Override
    public PeopleToItems findAllPeopleWithLinkedItems() {

        PeopleToItems peopleToItems = new PeopleToItems();

        List<Person> peopleWithItems = getAllByLinkedItemsIsNotNull();

        for (Person person : peopleWithItems) {

            Iterable<Item> personItems = itemsService.findAllById(person.getLinkedItems());

            PersonToItems personToItems = new PersonToItems(person.getId(), personItems);

            peopleToItems.getPeopleToItems().add(personToItems);
        }

        return peopleToItems;
    }

    @Override
    public Person findPersonWithSuggestedItem(UUID itemId){

        List<Person> peopleWithSuggestedItems = getAllBySuggestedItemsIsNotNull();

        if(peopleWithSuggestedItems != null && peopleWithSuggestedItems.size() > 0){
            return peopleWithSuggestedItems.stream().filter(person -> person.getSuggestedItems().contains(itemId)).findFirst().orElse(null);
        }

        return null;
    }

}
