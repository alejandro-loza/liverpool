package com.liverpool.orders.user.infrastructure.external;

import com.liverpool.orders.user.domain.model.Address;
import com.liverpool.orders.user.domain.port.GeoDataPort;
import com.github.benmanes.caffeine.cache.Cache;
import com.github.benmanes.caffeine.cache.Caffeine;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

@Slf4j
@Component
public class SepomexAdapter implements GeoDataPort {

    private final RestClient restClient;
    private final Cache<String, Boolean> lookupCache;
    private final Executor executor;

    public SepomexAdapter(@Value("${sepomex.api.url}") String baseUrl) {
        this.restClient = RestClient.builder()
                .baseUrl(baseUrl)
                .build();
        this.lookupCache = Caffeine.newBuilder()
                .expireAfterWrite(24, TimeUnit.HOURS)
                .build();
        this.executor = Executors.newFixedThreadPool(3);
    }

    /**
     * Retorna Address INMEDIATAMENTE sin bloquear.
     * El lookup a SEPOMEX ocurre en background usando CompletableFuture.
     */
    @Override
    public Address enrichAddress(String postalCode, String street) {
        CompletableFuture.runAsync(() -> lookupSepomex(postalCode), executor);
        return new Address(street, postalCode, null, null, null);
    }

    private void lookupSepomex(String postalCode) {
        try {
            log.debug("🔄 SEPOMEX lookup para CP {}", postalCode);
            SepomexResponse response = restClient.get()
                    .uri("/query/info_cp/{cp}", postalCode)
                    .retrieve()
                    .body(SepomexResponse.class);

            if (response != null && !response.error() && response.response() != null) {
                log.info("✓ SEPOMEX éxito para CP {}", postalCode);
                lookupCache.put(postalCode, true);
            }
        } catch (RestClientException e) {
            log.debug("SEPOMEX offline para CP {}", postalCode);
        } catch (Exception e) {
            log.debug("SEPOMEX error: {}", e.getClass().getSimpleName());
        }
    }
}
