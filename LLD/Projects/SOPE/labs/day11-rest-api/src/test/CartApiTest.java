package com.sope.api;

import com.fasterxml.jackson.databind.ObjectMapper;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet
        .AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request
        .MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result
        .MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class CartApiTest {

    private static final String BASE = "/api/v1/carts";

    @Autowired
    private MockMvc mvc;

    @Autowired
    private ObjectMapper mapper;

    private String createCart() throws Exception {

        String body = mvc.perform(post(BASE))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString();

        return mapper.readTree(body)
                .get("cartId").asText();
    }

    private void addItem(
            String id, String sku, int quantity)
            throws Exception {

        String json = mapper.writeValueAsString(
                new AddItemRequest(sku, quantity));

        mvc.perform(post(BASE + "/" + id + "/items")
                        .contentType("application/json")
                        .content(json))
                .andExpect(status().isOk());
    }

    @Test
    void returnsProductCatalog() throws Exception {

        mvc.perform(get("/api/v1/products"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(3))
                .andExpect(jsonPath("$[0].sku").value("P001"));
    }

    @Test
    void createsCartWithLocation() throws Exception {

        mvc.perform(post(BASE))
                .andExpect(status().isCreated())
                .andExpect(header().exists("Location"))
                .andExpect(jsonPath("$.cartId").exists())
                .andExpect(jsonPath("$.totalAmount").value(0));
    }

    @Test
    void calculatesExpectedTotal() throws Exception {

        String id = createCart();

        addItem(id, "P001", 1);
        addItem(id, "P002", 1);
        addItem(id, "P003", 2);

        mvc.perform(get(BASE + "/" + id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.items.length()").value(3))
                .andExpect(jsonPath("$.totalAmount").value(68500));
    }

    @Test
    void aggregatesQuantity() throws Exception {

        String id = createCart();

        addItem(id, "P003", 2);
        addItem(id, "P003", 3);

        mvc.perform(get(BASE + "/" + id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.items.length()").value(1))
                .andExpect(jsonPath("$.items[0].quantity").value(5))
                .andExpect(jsonPath("$.totalAmount").value(2500));
    }

    @Test
    void rejectsInvalidQuantity() throws Exception {

        String id = createCart();

        mvc.perform(post(BASE + "/" + id + "/items")
                        .contentType("application/json")
                        .content("""
                            {"sku":"P001","quantity":-1}
                            """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.quantity").exists());

        mvc.perform(get(BASE + "/" + id))
                .andExpect(jsonPath("$.totalAmount").value(0));
    }

    @Test
    void rejectsMissingQuantity() throws Exception {

        String id = createCart();

        mvc.perform(post(BASE + "/" + id + "/items")
                        .contentType("application/json")
                        .content("""
                            {"sku":"P001"}
                            """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.quantity").exists());
    }

    @Test
    void rejectsUnknownProduct() throws Exception {

        String id = createCart();

        mvc.perform(post(BASE + "/" + id + "/items")
                        .contentType("application/json")
                        .content("""
                            {"sku":"P999","quantity":1}
                            """))
                .andExpect(status().isNotFound());
    }

    @Test
    void rejectsUnknownCart() throws Exception {

        mvc.perform(get(BASE + "/" +
                java.util.UUID.randomUUID()))
                .andExpect(status().isNotFound());
    }

    @Test
    void removesCartItem() throws Exception {

        String id = createCart();

        addItem(id, "P003", 2);

        mvc.perform(delete(BASE + "/" + id + "/items/P003"))
                .andExpect(status().isNoContent())
                .andExpect(content().string(""));

        mvc.perform(get(BASE + "/" + id))
                .andExpect(jsonPath("$.items.length()").value(0))
                .andExpect(jsonPath("$.totalAmount").value(0));
    }

    @Test
    void rejectsMalformedJson() throws Exception {

        String id = createCart();

        mvc.perform(post(BASE + "/" + id + "/items")
                        .contentType("application/json")
                        .content("{invalid-json"))
                .andExpect(status().isBadRequest());
    }
}