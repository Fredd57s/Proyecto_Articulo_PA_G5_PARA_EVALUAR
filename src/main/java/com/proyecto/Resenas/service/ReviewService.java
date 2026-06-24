package com.proyecto.Resenas.service;

import com.proyecto.Resenas.dto.AnalysisResponse;
import com.proyecto.Resenas.model.Review;
import com.proyecto.Resenas.repository.ReviewRepository;
import dev.langchain4j.model.chat.ChatLanguageModel;
import dev.langchain4j.service.AiServices;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.time.Duration;

@Service
public class ReviewService {

    private final ReviewAnalyzerAgent agent;
    private final ReviewRepository repository;

    public ReviewService(ChatLanguageModel chatLanguageModel, ReviewRepository repository) {
        this.agent = AiServices.create(ReviewAnalyzerAgent.class, chatLanguageModel);
        this.repository = repository;
    }

    // Cambiamos el retorno clásico por un Mono (una promesa de que el dato llegará en el futuro)
    public Mono<Review> analyzeAndSave(String reviewText) {

        // --- MOCK REACTIVO PARA EL EXPERIMENTO ---
        // Mono.delay pausa el flujo, ¡pero libera el hilo para que el servidor siga trabajando!
        return Mono.delay(Duration.ofMillis(800))
                .map(delay -> {
                    // Después de los 800ms, generamos la respuesta falsa
                    return new AnalysisResponse("IA", "Neutral", "Simulación para prueba de estrés Reactiva");
                })
                .flatMap(response -> {
                    // Construimos la entidad
                    Review review = new Review();
                    review.setText(reviewText);
                    review.setAuthorType(response.authorType());
                    review.setSentiment(response.sentiment());
                    review.setAnalysisJustification(response.justification());

                    // repository.save() devuelve un Mono<Review>, usamos flatMap para encadenarlo
                    return repository.save(review);
                });
    }

    // Cambiamos List por Flux (un río constante de datos asíncronos)
    public Flux<Review> getAllHistory() {
        return repository.findAllByOrderByCreatedAtDesc();
    }
}