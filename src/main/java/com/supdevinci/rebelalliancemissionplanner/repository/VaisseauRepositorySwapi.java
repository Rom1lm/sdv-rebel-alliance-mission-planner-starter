package com.supdevinci.rebelalliancemissionplanner.repository;

import com.supdevinci.rebelalliancemissionplanner.dto.MissionsDTO;
import com.supdevinci.rebelalliancemissionplanner.dto.swapi.PageStarshipsDTO;
import com.supdevinci.rebelalliancemissionplanner.dto.swapi.StarshipDTO;
import com.supdevinci.rebelalliancemissionplanner.exception.SwapiIndisponibleException;
import com.supdevinci.rebelalliancemissionplanner.model.Vaisseau;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Repository;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

import java.util.List;
import java.util.Optional;

@Repository
@ConditionalOnProperty(name = "catalogue.source", havingValue = "api")
public class VaisseauRepositorySwapi implements VaisseauRepository{

    private final RestClient client;

    public VaisseauRepositorySwapi(RestClient.Builder builder, @Value("${catalogue.swapi.url}") String url) {
        this.client = builder.baseUrl(url).build();
    }

    @Override
    public List<Vaisseau> findAll() {

        PageStarshipsDTO page;
        try {
            page = client.get()
                    .uri("/starships/")
                    .retrieve()
                    .body(PageStarshipsDTO.class);
        } catch (RestClientException e) {
            throw new SwapiIndisponibleException("SWAPI indisponible", e);
        }
        return page.versVaisseaux();
    }

    @Override
    public Optional<Vaisseau> findById(int id) {
        return findAll().stream()
                .filter(vaisseau -> vaisseau.id() == id)
                .findFirst();
    }
}
