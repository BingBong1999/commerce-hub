package com.commercehub.waiting.dto;

public record MQResponse(
        boolean admitted,
        String message
) {
}