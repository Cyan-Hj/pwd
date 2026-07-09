package com.delta.system.dto;

public record ReviewTagRequest(String tagName, Integer sortOrder, Boolean enabled) {
}
