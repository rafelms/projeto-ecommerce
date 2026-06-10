// exception/ResourceNotFoundException.java
package com.example.ecommerce_api.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(HttpStatus.NOT_FOUND)
public class ResourceNotFoundException extends RuntimeException {

    // Construtor por ID numérico — ex: ("Pedido", 42L)
    public ResourceNotFoundException(String resource, Long id) {
        super(resource + " não encontrado com id: " + id);
    }

    // Construtor por identificador textual — ex: ("Produto", "meu-slug")
    // Usado quando a busca é por slug, código ou outro campo não numérico
    public ResourceNotFoundException(String resource, String identifier) {
        super(resource + " não encontrado: " + identifier);
    }
}