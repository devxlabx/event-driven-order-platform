package com.ybenhaddou.notification.interfaces.dto;

import java.util.List;

/**
 * DTO de réponse paginée générique.
 *
 * @param <T> type des éléments de la page
 * @author Yassim BEN HADDOU
 */
public record PagedResponseDto<T>(
        List<T> contenu,
        int page,
        int taille,
        long totalElements,
        int totalPages,
        boolean dernierePage
) {
}
