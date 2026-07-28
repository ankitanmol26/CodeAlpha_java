import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.*;

// NLP-based Logic Engine
class ChatbotEngine {
    private Map<String, String> faq;
    private Map<String, String[]> keywords;

    public ChatbotEngine() {
        faq = new HashMap<>();
        keywords = new HashMap<>();
        setupDatabase();
    }

    private void setupDatabase() {
        faq.put("greeting", "Hello! I am your AI assistant. How can I help you today?");
        faq.put("java", "Java is a high-level, class-based, object-oriented programming language.");
        faq.put("price", "I'm sorry, I don't have real-time market data access yet.");
        faq.put("creator", "I was built by a developer using Java Swing!");
        faq.put("help", "You can ask me about Java, my origins, or just say hello.");

        keywords.put("greeting", new String[]{"hi", "hello", "hey", "greetings"});
        keywords.put("java", new String[]{"java", "programming", "code"});
        keywords.put("price", new String[]{"price", "stock", "market", "cost"});
        keywords.put("creator", new String[]{"who made you", "creator", "developer", "built"});
        keywords.put("help", new String[]{"help", "what can you do", "commands"});
    }

    // Simple NLP: Tokenization and Keyword Scoring
    public String processInput(String input) {
        String cleanedInput = input.toLowerCase().replaceAll("[^a-zA-Z ]", "");
        String[] tokens = cleanedInput.split("\\s+");

        String bestMatch = "unknown";
        int maxScore = 0;

        for (Map.Entry<String, String[]> entry : keywords.entrySet()) {
            int score = 0;
            for (String keyword : entry.getValue()) {
                for (String token : tokens) {
                    if (token.equals(keyword)) score++;
                }
            }
            if (score > maxScore) {
                maxScore = score;
                bestMatch = entry.getKey();
            }
        }

        if (maxScore > 0) {
            return faq.get(bestMatch);
        } else if (cleanedInput.contains("bye") || cleanedInput.contains("exit")) {
            return "Goodbye! It was nice talking to you.";
        } else {
            return "I'm not sure I understand. Could you rephrase that? Try asking for 'help'.";
        }
    }
}

public class AIChatbotGUI extends JFrame {
    private JTextArea chatArea;
    private JTextField inputField;
    private ChatbotEngine engine;

    public AIChatbotGUI() {
        engine = new ChatbotEngine();
        setupGUI();
    }

    private void setupGUI() {
        setTitle("AI Chatbot - Java Edition");
        setSize(500, 600);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        // Chat History Area
        chatArea = new JTextArea();
        chatArea.setEditable(false);
        chatArea.setFont(new Font("SansSerif", Font.PLAIN, 14));
        chatArea.setLineWrap(true);
        chatArea.setWrapStyleWord(true);
        JScrollPane scrollPane = new JScrollPane(chatArea);
        add(scrollPane, BorderLayout.CENTER);

        // Input Area
        JPanel bottomPanel = new JPanel(new BorderLayout());
        inputField = new JTextField();
        inputField.setFont(new Font("SansSerif", Font.PLAIN, 14));
        JButton sendButton = new JButton("Send");

        bottomPanel.add(inputField, BorderLayout.CENTER);
        bottomPanel.add(sendButton, BorderLayout.EAST);
        add(bottomPanel, BorderLayout.SOUTH);

        // Actions
        ActionListener sendAction = e -> sendMessage();
        sendButton.addActionListener(sendAction);
        inputField.addActionListener(sendAction);

        // Initial Message
        chatArea.append("System: Connection established.\n");
        chatArea.append("Bot: Hello! Type something to start chatting.\n");
    }

    private void sendMessage() {
        String text = inputField.getText().trim();
        if (!text.isEmpty()) {
            chatArea.append("You: " + text + "\n");
            inputField.setText("");

            // Artificial delay to feel more natural
            String response = engine.processInput(text);
            chatArea.append("Bot: " + response + "\n");
            chatArea.setCaretPosition(chatArea.getDocument().getLength());
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            new AIChatbotGUI().setVisible(true);
        });
    }
}
