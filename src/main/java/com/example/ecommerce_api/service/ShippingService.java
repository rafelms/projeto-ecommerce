package com.example.ecommerce_api.service;

import com.example.ecommerce_api.dto.response.ShippingQuoteResponse;
import com.example.ecommerce_api.exception.BusinessException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.math.BigDecimal;
import java.util.Map;

@Slf4j
@Service
@RequiredArgsConstructor
public class ShippingService {

    private static final String VIA_CEP_URL = "https://viacep.com.br/ws/{cep}/json/";
    private final RestTemplate restTemplate;

    // Tabela de frete por região (UF → valor base)
    private static final Map<String, BigDecimal> SHIPPING_TABLE = Map.ofEntries(
            Map.entry("SP", new BigDecimal("15.00")),
            Map.entry("RJ", new BigDecimal("18.00")),
            Map.entry("MG", new BigDecimal("18.00")),
            Map.entry("ES", new BigDecimal("20.00")),
            Map.entry("PR", new BigDecimal("22.00")),
            Map.entry("SC", new BigDecimal("22.00")),
            Map.entry("RS", new BigDecimal("25.00")),
            Map.entry("GO", new BigDecimal("28.00")),
            Map.entry("DF", new BigDecimal("28.00")),
            Map.entry("MT", new BigDecimal("30.00")),
            Map.entry("MS", new BigDecimal("30.00")),
            Map.entry("TO", new BigDecimal("35.00")),
            Map.entry("BA", new BigDecimal("32.00")),
            Map.entry("SE", new BigDecimal("34.00")),
            Map.entry("AL", new BigDecimal("35.00")),
            Map.entry("PE", new BigDecimal("35.00")),
            Map.entry("PB", new BigDecimal("37.00")),
            Map.entry("RN", new BigDecimal("37.00")),
            Map.entry("CE", new BigDecimal("38.00")),
            Map.entry("PI", new BigDecimal("40.00")),
            Map.entry("MA", new BigDecimal("40.00")),
            Map.entry("PA", new BigDecimal("45.00")),
            Map.entry("AP", new BigDecimal("50.00")),
            Map.entry("AM", new BigDecimal("50.00")),
            Map.entry("RR", new BigDecimal("55.00")),
            Map.entry("AC", new BigDecimal("55.00")),
            Map.entry("RO", new BigDecimal("50.00"))
    );

    private static final BigDecimal FREE_SHIPPING_THRESHOLD = new BigDecimal("299.00");
    private static final BigDecimal DEFAULT_RATE = new BigDecimal("45.00");

    public ShippingQuoteResponse calculateShipping(String cep, BigDecimal orderSubtotal) {
        String cleanCep = cep.replaceAll("[^0-9]", "");

        if (cleanCep.length() != 8) {
            throw new BusinessException("CEP inválido: " + cep);
        }

        // Frete grátis acima do threshold
        if (orderSubtotal != null && orderSubtotal.compareTo(FREE_SHIPPING_THRESHOLD) >= 0) {
            return ShippingQuoteResponse.builder()
                    .cep(cleanCep)
                    .cost(BigDecimal.ZERO)
                    .freeShipping(true)
                    .estimatedDays(calculateDeliveryDays("SP")) // fallback
                    .build();
        }

        // Consulta ViaCEP
        ViaCepResponse viaCep = fetchAddressFromViaCep(cleanCep);
        String state = viaCep.uf();

        BigDecimal shippingCost = SHIPPING_TABLE.getOrDefault(state, DEFAULT_RATE);
        int estimatedDays = calculateDeliveryDays(state);

        return ShippingQuoteResponse.builder()
                .cep(cleanCep)
                .city(viaCep.localidade())
                .state(state)
                .cost(shippingCost)
                .freeShipping(false)
                .estimatedDays(estimatedDays)
                .build();
    }

    private ViaCepResponse fetchAddressFromViaCep(String cep) {
        try {
            Map<?, ?> response = restTemplate.getForObject(VIA_CEP_URL, Map.class, cep);

            if (response == null || response.containsKey("erro")) {
                throw new BusinessException("CEP não encontrado: " + cep);
            }

            return new ViaCepResponse(
                    (String) response.get("uf"),
                    (String) response.get("localidade")
            );
        } catch (BusinessException e) {
            throw e;
        } catch (Exception e) {
            log.error("[ShippingService] Erro ao consultar ViaCEP para CEP {}: {}", cep, e.getMessage());
            throw new BusinessException("Não foi possível calcular o frete. Tente novamente.");
        }
    }

    private int calculateDeliveryDays(String state) {
        return switch (state) {
            case "SP" -> 2;
            case "RJ", "MG", "ES" -> 3;
            case "PR", "SC", "RS", "GO", "DF", "MT", "MS" -> 5;
            case "BA", "SE", "AL", "PE", "PB", "RN", "CE", "PI", "MA" -> 7;
            default -> 10;
        };
    }

    private record ViaCepResponse(String uf, String localidade) {}
}