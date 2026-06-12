package com.example.spring_ia_carlos.services;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.stereotype.Service;

/**
 * Clase que orquesta la interacción entre diferentes componentes para procesar código en distintos lenguajes.
 * Utiliza un cliente de chat para determinar el lenguaje del código proporcionado y luego delega su procesamiento
 * al componente correspondiente.
 */
@Service
public class OrquestadorAi {

    /**
     * Cliente de chat utilizado para interactuar con un modelo de lenguaje y determinar el lenguaje del código.
     */
    private final ChatClient chatClient;
    /**
     * Cadena de procesamiento para convertir código de Python a Java.
     */
    private final WfChainAiPythonJava pythonToJava;
    /**
     * Cadena de procesamiento para convertir código de Java a Python.
     */
    private final WfChainAi javaToPython;

    /**
     * Constructor que inicializa el orquestador con el cliente de chat y las cadenas de procesamiento.
     *
     * @param builder    Constructor del cliente de chat.
     * @param pythonToJava Cadena de procesamiento de Python a Java.
     * @param javaToPython Cadena de procesamiento de Java a Python.
     */
    public OrquestadorAi(ChatClient.Builder builder, WfChainAiPythonJava pythonToJava, WfChainAi javaToPython) {
        this.chatClient = builder.build();
        this.pythonToJava = pythonToJava;
        this.javaToPython = javaToPython;
    }

    /**
     * Registro que representa la decisión sobre el lenguaje de un código.
     *
     * @param lenguaje Lenguaje determinado del código.
     * @param razon    Razón por la cual se determinó el lenguaje.
     */
    public record DecisionLenguaje(
            String lenguaje,
            String razon
    ) {
    }

    /**
     * Prompt utilizado para solicitar al modelo de lenguaje que determine el lenguaje del código.
     */
    private static final String ROUTER_PROMPT = """
            Analiza el siguiente código fuente.
            
            Determina únicamente si está escrito en:
            
            - JAVA
            - PYTHON
            
            Responde exclusivamente en JSON:

            {
              "lenguaje":"JAVA",
              "razon":"Se detectan clases, imports y tipado explícito"
            }
            """;

    /**
     * Procesa el código proporcionado determinando su lenguaje y delegando su procesamiento al componente adecuado.
     * @param codigo Código a procesar.
     * @return Resultado del procesamiento del código.
     */
    public String procesar(String codigo) {

        DecisionLenguaje decision = chatClient.prompt()
                .user(u -> u.text(ROUTER_PROMPT + "\n\nCódigo a analizar:\n" + codigo))
                .call()
                .entity(DecisionLenguaje.class);

        System.out.println("=== DECISIÓN DEL ORQUESTADOR ===");
        System.out.println("Lenguaje: " + decision.lenguaje());
        System.out.println("Motivo: " + decision.razon());

        return switch (decision.lenguaje().toUpperCase()) {

            case "JAVA" ->
                    javaToPython.ejecutarCadena(codigo);

            case "PYTHON" ->
                    pythonToJava.ejecutarCadena(codigo);

            default ->
                    throw new IllegalArgumentException(
                            "Lenguaje no soportado: "
                                    + decision.lenguaje());
        };
    }
}
