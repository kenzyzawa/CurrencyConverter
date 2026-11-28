package com.kenzy.currencyconverter.controller;

import com.kenzy.currencyconverter.service.ExchangeRateService;
import javafx.animation.Animation;
import javafx.animation.KeyFrame;
import javafx.animation.KeyValue;
import javafx.animation.Timeline;
import javafx.animation.AnimationTimer;
import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ChoiceBox;
import javafx.scene.control.ChoiceDialog;
import javafx.scene.control.Dialog;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TextField;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.util.Duration;

import java.io.InputStream;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

public class ConverterController {

    @FXML
    private Button fromCurrencyButton;

    @FXML
    private TextField fromAmountField;

    @FXML
    private Button toCurrencyButton;

    @FXML
    private TextField toAmountField;

    @FXML
    private Button swapButton;

    // Element Carousel Live Exchange Rates
    @FXML private ScrollPane ratesScrollPane;
    @FXML private HBox cardsContainer;
    @FXML private Button scrollLeftButton;
    @FXML private Button scrollRightButton;

    // Instance service pengelola data kurs
    private final ExchangeRateService rateService = new ExchangeRateService();

    // Menyimpan kode mata uang aktif
    private String currentFromCode = "USD";
    private String currentToCode = "IDR";

    // Daftar mata uang yang tersedia untuk dipilih
    private final List<String> availableCurrencies = Arrays.asList(
        "USD", "IDR", "EUR", "GBP", "JPY", "MYR", "SGD", "SAR", "AUD", "CNY"
    );

    // Timeline untuk animasi autoscroll
    private Timeline autoScrollTimeline;

    @FXML
    public void initialize() {
        // 1. Pasang teks tombol awal secara bersih
        fromCurrencyButton.setText(currentFromCode + " ▾");
        toCurrencyButton.setText(currentToCode + " ▾");

        // 2. Muat gambar bendera awal untuk KEDUA tombol
        updateButtonFlag(fromCurrencyButton, currentFromCode);
        updateButtonFlag(toCurrencyButton, currentToCode);

        // 3. Generasi kartu untuk seluruh mata uang di bagian bawah
        updateLiveExchangeCards();

        // 4. Jalankan animasi autoscroll berputar otomatis
        setupAutoScroll();

        // 5. Listener saat pengguna mengetik nominal di kolom From
        fromAmountField.textProperty().addListener((observable, oldValue, newValue) -> {
            calculateConversion();
        });

        // 6. Jalankan kalkulasi awal saat aplikasi dibuka
        calculateConversion();
    }

    // Memuat kartu dengan duplikasi untuk seamless loop
    private javafx.animation.AnimationTimer scrollAnimationTimer;

    private void updateLiveExchangeCards() {
        if (cardsContainer != null) {
            cardsContainer.getChildren().clear();

            // Set Kartu Pertama
            for (String code : availableCurrencies) {
                if (code.equals("USD")) continue;
                cardsContainer.getChildren().add(createExchangeRateCard(code));
            }

            // Set Kartu Kedua (Duplikasi untuk Infinite Scroll)
            for (String code : availableCurrencies) {
                if (code.equals("USD")) continue;
                cardsContainer.getChildren().add(createExchangeRateCard(code));
            }
        }
    }
    
    // Helper membuat 1 komponen VBox kartu secara dinamis
    private VBox createExchangeRateCard(String currencyCode) {
        VBox card = new VBox();
        card.setAlignment(Pos.CENTER);
        card.setMinWidth(105);
        card.setPrefWidth(105);
        card.setPrefHeight(75);
        card.setSpacing(3);
        card.getStyleClass().add("exchange-rate-card");

        // Header: Ikon Bendera + Nama Pasangan USD/XYZ
        HBox header = new HBox();
        header.setAlignment(Pos.CENTER);
        header.setSpacing(4);

        ImageView flagView = new ImageView();
        flagView.setFitWidth(16);
        flagView.setFitHeight(12);
        flagView.setPreserveRatio(true);
        loadCardFlag(flagView, currencyCode);

        Label pairLabel = new Label("USD/" + currencyCode);
        pairLabel.setStyle("-fx-font-weight: bold; -fx-font-size: 11px; -fx-text-fill: #1D2939;");

        header.getChildren().addAll(flagView, pairLabel);

        // Label Angka Kurs
        double rateValue = rateService.getRateAgainstUSD(currencyCode);
        String formattedRate = (rateValue >= 100) 
            ? String.format("%,.0f", rateValue) 
            : String.format("%.2f", rateValue);
            
        Label rateLabel = new Label(formattedRate);
        rateLabel.setStyle("-fx-font-size: 12px; -fx-font-weight: bold; -fx-text-fill: #101828;");

        // Label Badge Persentase Dinamis (Hijau untuk Plus, Merah untuk Minus)
        String changePercent = rateService.getDailyChange(currencyCode);
        Label percentLabel = new Label(changePercent);

        if (changePercent.startsWith("-")) {
            // Badge Merah jika nilai mengalami penurunan
            percentLabel.setStyle("-fx-background-color: #FEE4E2; -fx-text-fill: #D92D20; -fx-padding: 1 5; -fx-background-radius: 8; -fx-font-size: 9px; -fx-font-weight: bold;");
        } else {
            // Badge Hijau jika nilai mengalami kenaikan / netral
            percentLabel.setStyle("-fx-background-color: #D1FADF; -fx-text-fill: #027A48; -fx-padding: 1 5; -fx-background-radius: 8; -fx-font-size: 9px; -fx-font-weight: bold;");
        }

        card.getChildren().addAll(header, rateLabel, percentLabel);
        return card;
    }
    
    // Helper muat gambar bendera untuk ImageView kartu bawah
    private void loadCardFlag(ImageView imageView, String currencyCode) {
        try {
            InputStream is = getClass().getResourceAsStream("/images/flags/" + currencyCode + ".png");
            if (is != null && imageView != null) {
                imageView.setImage(new Image(is));
            }
        } catch (Exception e) {
            // Mengabaikan jika gambar gagal dimuat
        }
    }

    // Variabel timer untuk animasi pergerakan frame
    private void setupAutoScroll() {
        if (ratesScrollPane == null || cardsContainer == null) return;

        ratesScrollPane.setHvalue(0.0);

        if (scrollAnimationTimer != null) {
            scrollAnimationTimer.stop();
        }

        // Kecepatan diubah dari 0.8 menjadi 0.15 agar gerakan halus dan tenang
        final double scrollSpeed = 0.4; 

        scrollAnimationTimer = new javafx.animation.AnimationTimer() {
            @Override
            public void handle(long now) {
                double totalWidth = cardsContainer.getBoundsInLocal().getWidth();
                double viewportWidth = ratesScrollPane.getViewportBounds().getWidth();
                double maxScrollPixels = totalWidth - viewportWidth;

                if (maxScrollPixels <= 0) return;

                double currentPixels = ratesScrollPane.getHvalue() * maxScrollPixels;
                double singleSetWidth = totalWidth / 2.0;

                double nextPixels = currentPixels + scrollSpeed;

                if (nextPixels >= singleSetWidth) {
                    nextPixels -= singleSetWidth;
                }

                ratesScrollPane.setHvalue(nextPixels / maxScrollPixels);
            }
        };

        scrollAnimationTimer.start();
    }    
    // Tombol manual Kiri (❮) jika pengguna ingin menggeser sendiri
    @FXML
    private void handleScrollLeft() {
        if (ratesScrollPane != null) {
            if (autoScrollTimeline != null) autoScrollTimeline.pause(); // Jeda autoscroll saat manual klik
            double currentH = ratesScrollPane.getHvalue();
            double targetH = Math.max(0.0, currentH - 0.25);
            animateManualScroll(targetH);
        }
    }

    // Tombol manual Kanan (❯) jika pengguna ingin menggeser sendiri
    @FXML
    private void handleScrollRight() {
        if (ratesScrollPane != null) {
            if (autoScrollTimeline != null) autoScrollTimeline.pause(); // Jeda autoscroll saat manual klik
            double currentH = ratesScrollPane.getHvalue();
            double targetH = Math.min(1.0, currentH + 0.25);
            animateManualScroll(targetH);
        }
    }

    private void animateManualScroll(double targetHvalue) {
        Timeline timeline = new Timeline();
        KeyValue keyValue = new KeyValue(ratesScrollPane.hvalueProperty(), targetHvalue);
        KeyFrame keyFrame = new KeyFrame(Duration.millis(300), keyValue);
        timeline.getKeyFrames().add(keyFrame);
        timeline.setOnFinished(e -> {
            if (autoScrollTimeline != null) autoScrollTimeline.play(); // Lanjutkan autoscroll
        });
        timeline.play();
    }
    
    private void updateButtonFlag(Button button, String currencyCode) {
        try {
            String flagPath = "/images/flags/" + currencyCode + ".png";
            InputStream is = getClass().getResourceAsStream(flagPath);

            if (is != null) {
                Image flagImage = new Image(is);
                ImageView imageView = new ImageView(flagImage);
                
                imageView.setFitWidth(20);
                imageView.setFitHeight(15);
                imageView.setPreserveRatio(true);

                button.setGraphic(imageView);
            } else {
                button.setGraphic(null);
            }
        } catch (Exception e) {
            button.setGraphic(null);
        }
    }

    private void calculateConversion() {
        String inputText = fromAmountField.getText().trim();
        
        if (inputText.isEmpty()) {
            toAmountField.setText("");
            return;
        }

        try {
            double amount = Double.parseDouble(inputText);
            double rate = rateService.getRate(currentFromCode, currentToCode);
            double result = amount * rate;

            if (result % 1 == 0) {
                toAmountField.setText(String.format("%.0f", result));
            } else {
                toAmountField.setText(String.format("%.2f", result));
            }
        } catch (NumberFormatException e) {
            // Mengabaikan input jika bukan angka
        }
    }

    @FXML
    private void handleSwapAction() {
        // 1. Tukar kode mata uang
        String tempCode = currentFromCode;
        currentFromCode = currentToCode;
        currentToCode = tempCode;

        // 2. Format ulang teks tombol secara bersih
        fromCurrencyButton.setText(currentFromCode + " ▾");
        toCurrencyButton.setText(currentToCode + " ▾");

        // 3. Perbarui bendera KEDUA tombol
        updateButtonFlag(fromCurrencyButton, currentFromCode);
        updateButtonFlag(toCurrencyButton, currentToCode);

        // 4. Hitung ulang hasil konversi
        calculateConversion();
    }

    @FXML
    private void handleSelectFromCurrency() {
        ChoiceDialog<String> dialog = new ChoiceDialog<>(currentFromCode, availableCurrencies);
        dialog.setTitle("Pilih Mata Uang");
        dialog.setHeaderText("Pilih Mata Uang Asal (From)");
        dialog.setContentText("Mata Uang:");

        dialog.showAndWait().ifPresent(selectedCode -> {
            currentFromCode = selectedCode;
            fromCurrencyButton.setText(selectedCode + " ▾");
            updateButtonFlag(fromCurrencyButton, selectedCode);
            calculateConversion();
        });
    }

    @FXML
    private void handleSelectToCurrency() {
        ChoiceDialog<String> dialog = new ChoiceDialog<>(currentToCode, availableCurrencies);
        dialog.setTitle("Pilih Mata Uang");
        dialog.setHeaderText("Pilih Mata Uang Tujuan (To)");
        dialog.setContentText("Mata Uang:");

        dialog.showAndWait().ifPresent(selectedCode -> {
            currentToCode = selectedCode;
            toCurrencyButton.setText(selectedCode + " ▾");
            updateButtonFlag(toCurrencyButton, selectedCode);
            calculateConversion();
        });
    }

    // Menangani aksi tombol Atur Kurs
    @FXML
    private void handleSetRateAction() {
        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle("Pengaturan Kurs Manual");
        dialog.setHeaderText("Atur nilai kurs relatif terhadap USD (Base Currency).");

        ButtonType saveButtonType = new ButtonType("Simpan", ButtonBar.ButtonData.OK_DONE);
        ButtonType resetButtonType = new ButtonType("Reset Default", ButtonBar.ButtonData.OTHER);
        ButtonType cancelButtonType = new ButtonType("Batal", ButtonBar.ButtonData.CANCEL_CLOSE);
        
        dialog.getDialogPane().getButtonTypes().addAll(saveButtonType, resetButtonType, cancelButtonType);

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(20, 50, 10, 10));

        ChoiceBox<String> currencyChoice = new ChoiceBox<>();
        currencyChoice.getItems().addAll("IDR", "EUR", "GBP", "JPY", "MYR", "SGD", "SAR", "AUD", "CNY");
        currencyChoice.setValue("IDR");

        TextField rateField = new TextField();
        rateField.setText(String.valueOf(rateService.getRateAgainstUSD("IDR")));

        // Ganti isi input saat pilihan dropdown berubah
        currencyChoice.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal != null) {
                rateField.setText(String.valueOf(rateService.getRateAgainstUSD(newVal)));
            }
        });

        grid.add(new Label("1 USD ="), 0, 0);
        grid.add(currencyChoice, 1, 0);
        grid.add(new Label("Nilai Kurs Baru:"), 0, 1);
        grid.add(rateField, 1, 1);

        dialog.getDialogPane().setContent(grid);

        Optional<ButtonType> result = dialog.showAndWait();

        if (result.isPresent()) {
            String selectedCode = currencyChoice.getValue();

            if (result.get() == saveButtonType) {
                try {
                    double newRate = Double.parseDouble(rateField.getText().trim());
                    rateService.setRateAgainstUSD(selectedCode, newRate);
                    calculateConversion();
                    updateLiveExchangeCards();
                } catch (NumberFormatException e) {
                    // Mengabaikan input bukan angka
                }
            } else if (result.get() == resetButtonType) {
                rateService.resetRateToDefault(selectedCode);
                calculateConversion();
                updateLiveExchangeCards();
            }
        }
    }
}