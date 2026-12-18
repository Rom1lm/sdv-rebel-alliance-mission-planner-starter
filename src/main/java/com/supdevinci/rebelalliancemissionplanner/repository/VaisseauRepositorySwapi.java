package com.supdevinci.rebelalliancemissionplanner.repository;

import com.supdevinci.rebelalliancemissionplanner.dto.swapi.PageStarshipsDTO;
import com.supdevinci.rebelalliancemissionplanner.dto.swapi.StarshipDTO;
import com.supdevinci.rebelalliancemissionplanner.exception.SwapiIndisponibleException;
import com.supdevinci.rebelalliancemissionplanner.model.Vaisseau;
import org.springframework.stereotype.Repository;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

import java.util.List;
import java.util.Optional;

@Repository
public class VaisseauRepositorySwapi implements VaisseauRepository{

    RestClient client = RestClient.builder()
            .baseUrl("https://swapi.dev/api/")
            .build();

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
        return ;

    }

    @Override
    public Optional<Vaisseau> findById(int id) {
        PageStarshipsDTO page;
        try {
            page = client.get()
                    .uri("/starships/")
                    .retrieve()
                    .body(PageStarshipsDTO.class);
        } catch (RestClientException e) {
            throw new SwapiIndisponibleException("SWAPI indisponible", e);
        }
        return
    }
}
