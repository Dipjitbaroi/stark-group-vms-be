package com.starkgroup.vms.dto;

public record DocumentSummaryResponse(
        long totalDocuments,
        long expiredDocuments,
        long expiringSoonDocuments,
        long validDocuments,
        long permanentDocuments
) {
}
