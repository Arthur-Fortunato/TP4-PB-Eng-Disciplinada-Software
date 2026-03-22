package com.infnet.produtos.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.infnet.produtos.dto.ProdutoRequest;
import com.infnet.produtos.entity.Produto;
import com.infnet.produtos.service.ProdutoService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(ProdutoController.class)
class ProdutoControllerTest {
    @Autowired
    private MockMvc mockMvc;
    @MockBean
    private ProdutoService service;
    @Autowired
    private ObjectMapper objectMapper;

    private ProdutoRequest criar(String nome, Double preco) {
        ProdutoRequest request = new ProdutoRequest();
        request.setNome(nome);
        request.setPreco(preco);
        return request;
    }

    @Test
    void deveCriarProduto() throws Exception {
        Produto produto = new Produto(1L, "Mouse", 100.0);

        when(service.criarProduto(any())).thenReturn(produto);

        mockMvc.perform(post("/produtos").contentType("application/json")
                        .content(objectMapper.writeValueAsString(criar("Mouse", 100.0))))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.nome").value("Mouse"));
    }

    @Test
    void deveFalharComNomeVazio() throws Exception {
        mockMvc.perform(post("/produtos").contentType("application/json")
                        .content(objectMapper.writeValueAsString(criar("", 100.0))))
                .andExpect(status().isBadRequest());
    }

    @Test
    void deveListarProdutos() throws Exception {
        when(service.listarProdutos()).thenReturn(List.of(
                new Produto(1L, "A", 10.0),
                new Produto(2L, "B", 20.0)
        ));

        mockMvc.perform(get("/produtos")).andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2));
    }

    @Test
    void deveBuscarProdutoPorId() throws Exception {
        when(service.buscarPorId(1L)).thenReturn(new Produto(1L, "Mouse", 100.0));

        mockMvc.perform(get("/produtos/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nome").value("Mouse"));
    }

    @Test
    void deveFalharAoBuscarProdutoInexistente() throws Exception {
        when(service.buscarPorId(999L)).thenThrow(new IllegalArgumentException("Produto não encontrado."));

        mockMvc.perform(get("/produtos/999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.erro").exists());
    }

    @Test
    void deveAtualizarProduto() throws Exception {

        when(service.atualizarProduto(eq(1L), any()))
                .thenReturn(new Produto(1L, "Novo", 200.0));

        mockMvc.perform(put("/produtos/1")
                        .contentType("application/json")
                        .content(objectMapper.writeValueAsString(criar("Novo", 200.0))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nome").value("Novo"));
    }

    @Test
    void deveFalharAoAtualizarProdutoInexistente() throws Exception {
        when(service.atualizarProduto(eq(999L), any()))
                .thenThrow(new IllegalArgumentException("Produto não encontrado."));

        mockMvc.perform(put("/produtos/999")
                        .contentType("application/json")
                        .content(objectMapper.writeValueAsString(criar("X", 10.0))))
                .andExpect(status().isNotFound());
    }

    @Test
    void deveDeletarProduto() throws Exception {
        doNothing().when(service).deletarProduto(1L);

        mockMvc.perform(delete("/produtos/1"))
                .andExpect(status().isNoContent());
    }

    @Test
    void deveFalharAoDeletarProdutoInexistente() throws Exception {
        doThrow(new IllegalArgumentException("Produto não encontrado.")).when(service).deletarProduto(999L);

        mockMvc.perform(delete("/produtos/999"))
                .andExpect(status().isNotFound());
    }
}