package com.example.spring_ia_carlos.services;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.stereotype.Service;

/**
 * Clase que representa una cadena de procesamiento de código utilizando un modelo de lenguaje.
 * Permite migrar código Java a Python a través de una serie de pasos definidos.
 */
@Service
public class WfChainAi {

    /**
     * Cliente de chat utilizado para interactuar con el modelo de lenguaje.
     */
    private final ChatClient chatClient;

    /**
     * Constructor que inicializa la cadena de procesamiento con el cliente de chat.
     *
     * @param builder Constructor del cliente de chat.
     */
    public WfChainAi(ChatClient.Builder builder) {
        this.chatClient = builder.build();
    }

    /**
     * Conjunto de prompts que guían el proceso de migración de código Java a Python.
     * Cada prompt representa un paso en la cadena de procesamiento.
     */
    private static final String[] PASOS_MIGRACION = {

            // CAJA 1: Analizar el código
            """
            Eres un Arquitecto de Software. Analiza el siguiente código Java.
            Explica paso a paso qué hace, cuál es su lógica principal y qué variables utiliza.
            Devuelve SOLO la explicación detallada de la lógica, no escribas código nuevo.""",

            // CAJA 2: Migrar a Python
            """
            Eres un programador Senior de Python.
            Basándote EXCLUSIVAMENTE en el análisis lógico que vas a recibir a continuación, escribe el código equivalente en Python.
            Utiliza código idiomático y librerías nativas de Python.
            Devuelve SOLO el código Python.""",

            // CAJA 3: Control de calidad (Tu caja vacía)
            """
            Eres un Revisor de Código Estricto.
            Revisa el código Python que vas a recibir. Añade docstrings (comentarios de documentación) profesionales explicando cada función.
            Asegúrate de que la sintaxis sea perfecta.
            
            REGLA CRÍTICA Y ABSOLUTA: Está terminantemente prohibido usar lenguaje conversacional. NO digas "Entendido", ni "Aquí tienes el código". 
            Devuelve ÚNICA Y EXCLUSIVAMENTE el código Python final listo para producción. Nada más.
            """
    };

    /**
     * Ejecuta la cadena de procesamiento para migrar el código Java proporcionado a Python.
     * @param codigoJavaInput Código Java a migrar.
     * @return Código Python resultante después de la migración.
     */
    public String ejecutarCadena(String codigoJavaInput) {

        int paso = 1;
        //el código Java que metes por la web
        String respuestaActual = codigoJavaInput;

        System.out.println("\n=== INICIANDO MIGRACIÓN EN CADENA ===");

        for (String promptCaja : PASOS_MIGRACION) {
            System.out.println("-> Ejecutando Caja " + paso + "...");

            // las instrucciones de cada ciclo del for, mas la respuesta del anterior
            String inputCombinado = promptCaja + "\n\nTexto a procesar:\n" + respuestaActual;

            // llamamos a la ia para que haga su fucnion
            respuestaActual = chatClient.prompt(inputCombinado).call().content();

            System.out.println("✅ Caja " + paso + " completada.");
            System.out.println("Resultado temporal:\n" + respuestaActual + "\n-----------------");

            paso++;
        }
        // se deveulve el codigo python final
        return respuestaActual;
    }
}