package com.kfir.inventory_be;

import com.kfir.inventory_be.models.ItemType;
import com.kfir.inventory_be.models.dto.ItemTypeDTO;
import com.kfir.inventory_be.services.ItemTypesService;
import com.kfir.inventory_be.utils.ObjectMapperUtils;
import org.bson.Document;
import org.bson.UuidRepresentation;
import org.bson.internal.UuidHelper;
import org.bson.types.Binary;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.UUID;

import static org.hamcrest.Matchers.hasSize;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class ItemTypeKitTests {

    @Autowired
    private MongoTemplate mongo;
    @Autowired
    private ItemTypesService itemTypesService;
    @Autowired
    private MockMvc mvc;

    @BeforeEach
    void cleanTestDatabase() {
        // This class drops collections, so refuse to run anywhere else.
        assertEquals("inventory_test", mongo.getDb().getName());
        mongo.dropCollection("items");
        mongo.dropCollection("item_types");
    }

    @Test
    void kitSurvivesDtoToModelToDtoMapping() {
        ItemTypeDTO dto = new ItemTypeDTO();
        dto.setId(UUID.randomUUID());
        dto.setKit(true);

        ItemType model = ObjectMapperUtils.map(dto, ItemType.class);
        assertTrue(model.isKit());
        assertEquals(dto, ObjectMapperUtils.map(model, ItemTypeDTO.class));
    }

    @Test
    void itemTypeEndpointsRoundTripKit() throws Exception {
        UUID saved = UUID.randomUUID();
        UUID savedInBulk = UUID.randomUUID();
        mvc.perform(post("/item_types/save").contentType(MediaType.APPLICATION_JSON)
                .content(kitTypeJson(saved))).andExpect(status().isCreated());
        mvc.perform(post("/item_types/saveAll").contentType(MediaType.APPLICATION_JSON)
                .content("[" + kitTypeJson(savedInBulk) + "]")).andExpect(status().isCreated());

        for (UUID id : new UUID[]{saved, savedInBulk}) {
            mvc.perform(get("/item_types/byId/" + id)).andExpect(jsonPath("$.kit").value(true));
        }
        for (String url : new String[]{"/item_types/", "/item_types/byBasic/true"}) {
            mvc.perform(get(url))
                    .andExpect(jsonPath("$", hasSize(2)))
                    .andExpect(jsonPath("$[0].kit").value(true))
                    .andExpect(jsonPath("$[1].kit").value(true));
        }
    }

    @Test
    void itemTypeWithoutKitReadsAsFalse() throws Exception {
        UUID id = UUID.randomUUID();
        mongo.getCollection("item_types").insertOne(typeWithoutKit(id, true));

        assertFalse(itemTypesService.findItemTypeById(id).isKit());
        mvc.perform(get("/item_types/byId/" + id)).andExpect(jsonPath("$.kit").value(false));
    }

    @Test
    void basicItemsIncludeItemsWhoseEmbeddedTypeHasNoKit() throws Exception {
        UUID basicType = UUID.randomUUID();
        UUID otherType = UUID.randomUUID();
        UUID basicItem = UUID.randomUUID();
        mongo.getCollection("item_types").insertOne(typeWithoutKit(basicType, true));
        mongo.getCollection("item_types").insertOne(typeWithoutKit(otherType, false));
        mongo.getCollection("items").insertOne(item(basicItem, typeWithoutKit(basicType, true)));
        mongo.getCollection("items").insertOne(item(UUID.randomUUID(), typeWithoutKit(otherType, false)));

        mvc.perform(get("/items/byBasicType"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].id").value(basicItem.toString()));
    }

    private static String kitTypeJson(UUID id) {
        return String.format(
                "{\"id\":\"%s\",\"typeId\":\"001\",\"displayName\":\"Bag\",\"basic\":true,\"kit\":true}", id);
    }

    private static Document typeWithoutKit(UUID id, boolean basic) {
        return new Document("_id", standardUuid(id))
                .append("typeId", "001").append("displayName", "Camera").append("basic", basic);
    }

    private static Document item(UUID id, Document type) {
        return new Document("_id", standardUuid(id)).append("serialNumber", "1").append("type", type);
    }

    // Written as explicit "standard" (subtype 4) binary, so these tests fail if
    // the application encodes a UUID query parameter any other way.
    private static Binary standardUuid(UUID id) {
        return new Binary((byte) 4, UuidHelper.encodeUuidToBinary(id, UuidRepresentation.STANDARD));
    }
}
