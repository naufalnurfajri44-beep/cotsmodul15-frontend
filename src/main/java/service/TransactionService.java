package service;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import config.ApiConfig;
import model.Transaction;

import java.io.IOException;
import java.math.BigDecimal;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.List;

public class TransactionService {

    private final HttpClient httpClient;
    private final ObjectMapper objectMapper;
    private final String baseUrl;

    public TransactionService() {
        this.httpClient = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(5))
                .build();

        this.objectMapper = new ObjectMapper();
        this.objectMapper.registerModule(new JavaTimeModule());

        this.baseUrl = ApiConfig.getBaseUrl() + "/transactions";
    }

    public List<Transaction> getAllTransactions() throws IOException, InterruptedException {
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(baseUrl))
                .timeout(Duration.ofSeconds(5))
                .header("Accept", "application/json")
                .GET()
                .build();

        HttpResponse<String> response = httpClient.send(
                request,
                HttpResponse.BodyHandlers.ofString()
        );

        if (isSuccessful(response.statusCode())) {
            return objectMapper.readValue(
                    response.body(),
                    new TypeReference<List<Transaction>>() {}
            );
        }

        throw new IOException(extractErrorMessage(response));
    }

    public Transaction addTransaction(Transaction transaction) throws IOException, InterruptedException {
        validateTransactionLocally(transaction);

        String requestBody = objectMapper.writeValueAsString(transaction);

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(baseUrl))
                .timeout(Duration.ofSeconds(5))
                .header("Content-Type", "application/json")
                .header("Accept", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(requestBody))
                .build();

        HttpResponse<String> response = httpClient.send(
                request,
                HttpResponse.BodyHandlers.ofString()
        );

        if (isSuccessful(response.statusCode())) {
            return objectMapper.readValue(response.body(), Transaction.class);
        }

        throw new IOException(extractErrorMessage(response));
    }

    private boolean isSuccessful(int statusCode) {
        return statusCode >= 200 && statusCode < 300;
    }

    private void validateTransactionLocally(Transaction transaction) {
        if (transaction == null) {
            throw new IllegalArgumentException("Transaksi tidak boleh kosong.");
        }
        if (transaction.getTransactionDate() == null) {
            throw new IllegalArgumentException("Tanggal transaksi wajib diisi.");
        }
        if (transaction.getTransactionType() == null
                || (!transaction.getTransactionType().equals("INCOME")
                && !transaction.getTransactionType().equals("EXPENSE"))) {
            throw new IllegalArgumentException("Jenis transaksi harus INCOME atau EXPENSE.");
        }
        if (transaction.getCategory() == null || transaction.getCategory().isBlank()) {
            throw new IllegalArgumentException("Kategori wajib diisi.");
        }
        BigDecimal amount = transaction.getAmount();
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Nominal harus lebih besar dari nol.");
        }
    }

    private String extractErrorMessage(HttpResponse<String> response) {
        try {
            JsonNode root = objectMapper.readTree(response.body());
            if (root.has("message")) {
                return root.get("message").asText();
            }
        } catch (Exception ignored) {
        }
        return "Request gagal (HTTP " + response.statusCode()
                + "). Pastikan Backend Spring Boot berjalan.";
    }
}
