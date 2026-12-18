package com.example.demo.hypermedia;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonUnwrapped;

import java.util.Map;

public record HalResource<T>(
        @JsonUnwrapped T dados,
        @JsonProperty("_links") Map<String, HalLink> links
) {}
