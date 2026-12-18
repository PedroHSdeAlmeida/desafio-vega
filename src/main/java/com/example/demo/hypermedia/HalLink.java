package com.example.demo.hypermedia;

import com.fasterxml.jackson.annotation.JsonInclude;

@JsonInclude(JsonInclude.Include.NON_NULL)
public record HalLink(String href, Boolean templated) {
    public HalLink(String href) {
        this(href, null);
    }
}
