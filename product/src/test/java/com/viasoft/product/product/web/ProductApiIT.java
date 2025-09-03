package com.viasoft.product.product.web;

import com.viasoft.product.shared.BaseIntegrationTest;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;

import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class ProductApiIT extends BaseIntegrationTest {

    @Test
    void create_get_list_delete_product() throws Exception {
        // cria categoria
        String catJson = """
            {"name":"Café"}
        """;
        String catLocation = mvc.perform(post("/api/categories")
                .contentType(MediaType.APPLICATION_JSON)
                .content(catJson))
            .andExpect(status().isCreated())
            .andReturn().getResponse().getHeader("Location");

        // extrai id da categoria
        String[] parts = catLocation.split("/");
        String categoryId = parts[parts.length - 1];

        // cria produto
        String prodJson = """
            {"name":"Café Premium 500g","sku":"SKU-IT-001","price":45.90,"stock":10,"categoryId":%s}
        """.formatted(categoryId);

        String prodLocation = mvc.perform(post("/api/products")
                .contentType(MediaType.APPLICATION_JSON)
                .content(prodJson))
            .andExpect(status().isCreated())
            .andExpect(header().string("Location", containsString("/api/products/")))
            .andExpect(jsonPath("$.sku").value("SKU-IT-001"))
            .andReturn().getResponse().getHeader("Location");

        // consulta detalhe
        mvc.perform(get(prodLocation))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.name").value("Café Premium 500g"))
            .andExpect(jsonPath("$.categoryName").value("Café"));

        // listagem com paginação e filtro q
        mvc.perform(get("/api/products")
                .param("q", "premium")
                .param("size", "10")
                .param("sort", "price,desc"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.content[0].sku").value("SKU-IT-001"))
            .andExpect(jsonPath("$.size").value(10));

        // validação: preço inválido
        mvc.perform(post("/api/products")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {"name":"X","sku":"SKU-IT-002","price":0,"stock":1}
                """))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.title").value("Validation error"))
            .andExpect(jsonPath("$.fields.price", anyOf(notNullValue(), isA(String.class))));

        // delete
        mvc.perform(delete(prodLocation))
            .andExpect(status().isNoContent());
    }
}
