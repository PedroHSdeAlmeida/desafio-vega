package com.example.demo.hypermedia;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;
import java.util.Map;

public record HalCollection<T>(
        @JsonProperty("_embedded") Map<String, List<HalResource<T>>> embedded,
        @JsonProperty("_links") Map<String, HalLink> links
) {}
