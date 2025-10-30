package ma.emsi.zougagh.TP2Web_ZougaghMasters.llm;

import dev.langchain4j.memory.ChatMemory;
import dev.langchain4j.memory.chat.MessageWindowChatMemory;
import dev.langchain4j.model.chat.ChatModel;
import dev.langchain4j.model.googleai.GoogleAiGeminiChatModel;
import dev.langchain4j.service.AiServices;
import dev.langchain4j.data.message.SystemMessage;

import jakarta.enterprise.context.ApplicationScoped; // Pour l'injection


/**
 * Classe métier pour interagir avec l'API du LLM (Gemini) via LangChain4j.
 * Utilise @ApplicationScoped pour être injectable dans le Backing Bean.
 */
@ApplicationScoped
public class LlmClient {

    private String systemRole;
    private final Assistant assistant;
    private final ChatMemory chatMemory;

    /**
     * Constructeur de LlmClient.
     * Initialise le modèle (Gemini), la mémoire et l'assistant (AIService).
     */
    public LlmClient() {
        // 1. Récupérer la clé API depuis les variables d'environnement
        // Note : Le TP mentionne "clé OpenAI" par habitude, mais nous utilisons Gemini.
        // Assurez-vous de définir GEMINI_API_KEY dans votre environnement.
        String apiKey = System.getenv("TP2_ZougaghMounsif");
        if (apiKey == null || apiKey.isEmpty()) {
            throw new RuntimeException("La variable d'environnement GEMINI_API_KEY n'est pas définie.");
        }

        // 2. Créer l'instance du modèle de chat (Gemini)
        ChatModel model = GoogleAiGeminiChatModel.builder()
                .apiKey(apiKey)
                .modelName("gemini-2.5-flash") // Utilisation du modèle flash
                .build();

        // 3. Créer la mémoire (garde les 10 derniers messages)
        this.chatMemory = MessageWindowChatMemory.withMaxMessages(10);

        // 4. Créer l'assistant (service IA)
        this.assistant = AiServices.builder(Assistant.class)
                .chatModel(model)
                .chatMemory(this.chatMemory)
                .build();
    }

    /**
     * Définit le rôle système de l'assistant.
     * Vide la mémoire avant d'ajouter le nouveau rôle.
     *
     * @param systemRole Le message système (ex: "Tu es un poète...")
     */
    public void setSystemRole(String systemRole) {
        this.systemRole = systemRole;
        // Vider la mémoire pour changer de contexte
        this.chatMemory.clear();
        // Ajouter le nouveau rôle système
        this.chatMemory.add(new SystemMessage(systemRole));
    }

    /**
     * Envoie la question de l'utilisateur au LLM et retourne la réponse.
     *
     * @param prompt La question de l'utilisateur.
     * @return La réponse de l'assistant IA.
     */
    public String chat(String prompt) {
        return assistant.chat(prompt);
    }
}
