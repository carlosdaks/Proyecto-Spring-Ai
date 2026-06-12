package com.example.spring_ia_carlos.services;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.MessageChatMemoryAdvisor;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.ai.chat.memory.MessageWindowChatMemory;
import org.springframework.stereotype.Service;

/**
 * Servicio que proporciona funcionalidades de inteligencia artificial a través de un cliente de chat.
 */
@Service
public class AiService {

    /**
     * Cliente de chat utilizado para interactuar con el modelo de lenguaje.
     */
    private final ChatClient chatClient;

    /**
     * Constructor que inicializa el servicio con el cliente de chat configurado.
     * @param builder Constructor del cliente de chat.
     */
    public AiService(ChatClient.Builder builder) {
        // Creamos la memoria vacía para almacenar el contexto de la conversación.
        ChatMemory memoria = MessageWindowChatMemory.builder().build();

        this.chatClient = builder
                .defaultSystem("Eres un asistente útil y directo. Hoy es 9 de junio de 2026.")
                .defaultAdvisors(MessageChatMemoryAdvisor.builder(memoria).build())
                .build();
    }

    /**
     * Obtiene la respuesta del modelo de lenguaje a una pregunta del usuario.
     * @param preguntaUsuario Pregunta realizada por el usuario.
     * @return Respuesta del modelo de lenguaje.
     */
    public String obtenerRespuesta(String preguntaUsuario) {
        return this.chatClient.prompt()
                .user(preguntaUsuario)
                .advisors(a -> a.param("chat_memory_conversation_id", "miprimer-chat"))
                .call()
                .content();
    }
}