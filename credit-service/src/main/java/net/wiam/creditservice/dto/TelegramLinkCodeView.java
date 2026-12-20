package net.wiam.creditservice.dto;

public record TelegramLinkCodeView(String code, String expiresAt, String instruction) {
}
