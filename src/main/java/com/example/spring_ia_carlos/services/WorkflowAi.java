package com.example.spring_ia_carlos.services;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

/**
 * Servicio que implementa un flujo de trabajo de inteligencia artificial para generar y evaluar código.
 */
@Service
public class WorkflowAi {

    /**
     * Cliente de chat utilizado para interactuar con el modelo de lenguaje.
     */
    private final ChatClient chatClient;

    /**
     * Registro que representa la generación de código, incluyendo los pensamientos y la respuesta.
     */
    public record Generation(String thoughts, String response) {}

    /**
     * Registro que representa la respuesta de evaluación, incluyendo la evaluación y el feedback.
     */
    public record EvaluationResponse(Evaluation evaluation, String feedback) {
        /**
         * Enumeración que representa los posibles resultados de la evaluación.
         */
        public enum Evaluation { PASS, NEEDS_IMPROVEMENT, FAIL }
    }

    /**
     * Prompt utilizado para guiar al modelo de lenguaje en la generación de código.
     */
    private static final String PROMPT_CREADOR = """
            Tu objetivo es completar la tarea solicitada. 
            Si hay feedback de intentos anteriores, reflexiona sobre él para mejorar tu solución.
            
            CRÍTICO: Tu respuesta debe ser UN SOLO JSON válido, sin saltos de línea reales.
            Usa exactamente este formato:
            {"thoughts":"Breve descripción de lo que vas a hacer","response":"El código Java completo aquí"}
            """;

    /**
     * Prompt utilizado para guiar al modelo de lenguaje en la evaluación de código.
     */
    private static final String PROMPT_EVALUADOR = """
            Evalúa esta implementación de código considerando corrección, complejidad y buenas prácticas.
            
            Responde EXACTAMENTE con este formato JSON:
            {"evaluation":"PASS, NEEDS_IMPROVEMENT, o FAIL", "feedback":"Tu feedback detallado aquí"}
            
            Usa "PASS" solo si cumple todos los criterios perfectamente.
            """;

    /**
     * Constructor que inicializa el servicio con el cliente de chat.
     * @param builder Constructor del cliente de chat.
     */
    public WorkflowAi(ChatClient.Builder builder) {
        // Inicializamos el cliente una sola vez. No le ponemos "defaultSystem" porque le cambiaremos la personalidad dinámicamente.
        this.chatClient = builder.build();
    }

    /**
     * Ejecuta el flujo de trabajo de inteligencia artificial para generar y evaluar código.
     * @param tareaUsuario Tarea a realizar.
     * @return Resultado del flujo de trabajo.
     */
    public String ejecutar(String tareaUsuario) {
        int maxIntentos = 6;
        String contextoFeedback = "";
        List<String> historial = new ArrayList<>();

        for (int intento = 1; intento <= maxIntentos; intento++) {
            System.out.println("\n=== INTENTO " + intento + " ===");
            String contextoActual = contextoFeedback.isEmpty() ? "Ninguno (es el primer intento)" : contextoFeedback;

            try {
                // --- TURNO 1: HABLA EL CREADOR ---
                Generation generacion = chatClient.prompt()
                        .user(u -> u.text("{prompt}\nHistorial de feedback:\n{contexto}\nTarea:\n{tarea}")
                                .param("prompt", PROMPT_CREADOR)
                                .param("contexto", contextoActual)
                                .param("tarea", tareaUsuario))
                        .call()
                        .entity(Generation.class);

                System.out.println("Pensamientos del Creador: " + generacion.thoughts());
                historial.add(generacion.response()); //añadimos al historial

                // --- TURNO 2: HABLA EL EVALUADOR ---
                EvaluationResponse evaluacion = chatClient.prompt()
                        .user(u -> u.text("{prompt}\nTarea original: {tarea}\nCódigo a evaluar:\n{codigo}")
                                .param("prompt", PROMPT_EVALUADOR)
                                .param("tarea", tareaUsuario)
                                .param("codigo", generacion.response()))
                        .call()
                        .entity(EvaluationResponse.class);

                System.out.println("Evaluación: " + evaluacion.evaluation());
                System.out.println("Feedback del Evaluador: " + evaluacion.feedback());

                // --- TURNO 3: EL ÁRBITRO ---
                if (evaluacion.evaluation() == EvaluationResponse.Evaluation.PASS) {
                    return "✅ ¡Aprobado en el intento " + intento + "!\n\n" + generacion.response();
                } else {
                    contextoFeedback += "\n- Intento " + intento + " falló. Feedback del revisor: " + evaluacion.feedback();
                    System.out.println("⚠️ El código necesita mejoras. Devolviendo al creador...");
                }

            } catch (Exception e) {
                System.out.println("⚠️ ¡La IA ha roto el formato JSON en el intento " + intento + "! Activando auto-curación...");
                contextoFeedback += "\n- El intento " + intento + " falló porque enviaste un JSON incompleto o mal cerrado (Error: " + e.getMessage() + "). " +
                        "Por favor, asegúrate de cerrar bien todas las llaves {} y comillas, y terminar el JSON correctamente.";
            }
        }
        return "Se superó el límite de " + maxIntentos + " intentos sin lograr un JSON válido.";
    }
}