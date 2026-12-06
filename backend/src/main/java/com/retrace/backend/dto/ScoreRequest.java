package com.retrace.backend.dto;

/** userId TIDAK dikirim client; diambil dari token supaya tidak bisa dipalsukan. */
public record ScoreRequest(String gameType, Integer stage, Integer point, String difficulty) { }
