package com.example.spring_ia_carlos.controllers;

import com.example.spring_ia_carlos.services.AiService;
import com.example.spring_ia_carlos.services.OrquestadorAi;
import com.example.spring_ia_carlos.services.WorkflowAi;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * Controlador REST que proporciona endpoints para interactuar con diferentes servicios de inteligencia artificial.
 */
@RestController
public class AiController {

    /**
     * Servicio de inteligencia artificial utilizado para obtener respuestas a mensajes.
     */
    private final AiService aiService;
    /**
     * Servicio de workflow de inteligencia artificial utilizado para ejecutar procesos de auto-corrección.
     */
    private final WorkflowAi workflowAi;
    /**
     * Orquestador de inteligencia artificial utilizado para procesar y traducir código.
     */
    private final OrquestadorAi orquestadorAi;

    /**
     * Constructor que inicializa el controlador con los servicios de inteligencia artificial necesarios.
     * @param aiService     Servicio de inteligencia artificial.
     * @param workflowAi    Servicio de workflow de inteligencia artificial.
     * @param orquestadorAi Orquestador de inteligencia artificial.
     */
    public AiController(AiService aiService, WorkflowAi workflowAi, OrquestadorAi orquestadorAi) {
        this.aiService = aiService;
        this.workflowAi = workflowAi;
        this.orquestadorAi = orquestadorAi;
    }

    /**
     * Endpoint para interactuar con el chatbot básico
     * @param mensaje Mensaje a enviar al chatbot.
     * @return Respuesta del chatbot.
     */
    @GetMapping("/chat/basico")
    public String hablarBasico(@RequestParam String mensaje) {
        return aiService.obtenerRespuesta(mensaje);
    }

    /**
     * Endpoint para interactuar con el bucle auto-corrector.
     * @param mensaje Mensaje a procesar por el bucle auto-corrector.
     * @return Resultado del procesamiento.
     **/
    @GetMapping("/chat/bucle")
    public String hablarBucle(@RequestParam String mensaje) {
        return workflowAi.ejecutar(mensaje);
    }

    /**
     * Endpoint para traducir código
     * @param mensaje Código a traducir.
     * @return Código traducido.
     */
    @GetMapping("/chat/traducir")
    public String hablarTraducir(@RequestParam String mensaje) {
        return orquestadorAi.procesar(mensaje);
    }
}