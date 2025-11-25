package com.storytail.story.service;

import com.storytail.story.model.dto.ChildDto;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.client.HttpClientErrorException;

@Service
@Slf4j
public class UserServiceClient {

    private final RestTemplate restTemplate;
    private final String userServiceUrl;

    public UserServiceClient(
            RestTemplate restTemplate,
            @Value("${user-service.url}") String userServiceUrl) {
        this.restTemplate = restTemplate;
        this.userServiceUrl = userServiceUrl;
    }

    public ChildDto getChild(Long userId, Long childId) {
        String url = userServiceUrl + "/api/users/" + userId + "/children/" + childId;

        log.debug("Buscando child no UserService: {}", url);

        try {
            ChildDto child = restTemplate.getForObject(url, ChildDto.class);

            if (child == null) {
                log.error("Child não encontrado: userId={}, childId={}", userId, childId);
                throw new RuntimeException("Criança não encontrada");
            }

            log.info("Child encontrado: childId={}, nome={}", childId, child.getNome());
            return child;

        } catch (HttpClientErrorException.NotFound e) {
            log.error("Child não encontrado no UserService: userId={}, childId={}", userId, childId);
            throw new RuntimeException("Criança não encontrada ou não pertence ao usuário");

        } catch (Exception e) {
            log.error("Erro ao buscar child do UserService: {}", e.getMessage(), e);
            throw new RuntimeException("Não foi possível comunicar com o User Service");
        }
    }
}