package com.pokergame;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.Spinner;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.Stage;
import logic.Deck;
import logic.Evaluator;
import logic.HandType;
import logic.CardGame;

public class App extends Application {

    private static final int HAND_SIZE = 5;
    private static final double CARD_W = 100;
    private static final double CARD_H = 150;

    private enum Phase { IDLE, DEALT, DRAWN }

    private final CardGame game = new CardGame();
    private final Set<Integer> selected = new HashSet<>();
    private final List<StackPane> slots = new ArrayList<>();
    private Phase phase = Phase.IDLE;

    private final Label creditLabel = new Label();
    private final Label betLabel = new Label();
    private final Label handLabel = new Label("-");
    private final Label messageLabel = new Label("Set your bet and press Start.");

    private final Spinner<Integer> betSpinner = new Spinner<>(1, 100, 1);
    private final Button setBetBtn = new Button("Set bet");
    private final Button startBtn = new Button("Start");
    private final Button discardBtn = new Button("Discard");
    private final Button finishBtn = new Button("Finish");
    private final Button sortRankBtn = new Button("Sort by rank");
    private final Button sortSuitBtn = new Button("Sort by suit");

    @Override
    public void start(Stage stage) {
        // Table with five card slots
        HBox cardRow = new HBox(15);
        cardRow.setAlignment(Pos.CENTER);
        for (int i = 0; i < HAND_SIZE; i++) {
            StackPane slot = createSlot(i);
            slots.add(slot);
            cardRow.getChildren().add(slot);
        }
        StackPane table = new StackPane(cardRow);
        table.setPadding(new Insets(40));
        table.setStyle("-fx-background-color: radial-gradient(center 50% 50%, radius 70%, #2e8b57, #0b3d20);");

        // Info panel on the right
        messageLabel.setWrapText(true);
        messageLabel.setMaxWidth(200);
        VBox info = new VBox(12,
                title("Credit"), creditLabel,
                title("Bet"), betLabel,
                title("Hand"), handLabel,
                title("Info"), messageLabel);
        info.setPadding(new Insets(20));
        info.setPrefWidth(230);
        info.setStyle("-fx-background-color: #1b1b1b;");
        for (Label l : List.of(creditLabel, betLabel, handLabel, messageLabel)) {
            l.setTextFill(Color.WHITE);
            l.setFont(Font.font("System", 16));
        }

        // Controls at the bottom
        betSpinner.setEditable(false);
        betSpinner.setPrefWidth(90);
        HBox controls = new HBox(10, betSpinner, setBetBtn, startBtn, discardBtn, finishBtn, sortRankBtn, sortSuitBtn);
        controls.setAlignment(Pos.CENTER);
        controls.setPadding(new Insets(15));
        controls.setStyle("-fx-background-color: #1b1b1b;");

        setBetBtn.setOnAction(e -> {
            game.setBet(betSpinner.getValue());
            updateInfo();
        });
        startBtn.setOnAction(e -> onStart());
        discardBtn.setOnAction(e -> onDiscard());
        finishBtn.setOnAction(e -> onFinish());
        sortRankBtn.setOnAction(e -> sortHand(true));
        sortSuitBtn.setOnAction(e -> sortHand(false));

        BorderPane root = new BorderPane();
        root.setCenter(table);
        root.setRight(info);
        root.setBottom(controls);

        updateInfo();
        updateUi();

        stage.setTitle("Poker");
        stage.setScene(new Scene(root, 920, 520));
        stage.show();
    }

    // ---------- Button actions ----------

    private void onStart() {
        if (!game.canPlay()) {
            messageLabel.setText("Not enough credit for this bet. Lower the bet.");
            return;
        }
        game.startRound();
        selected.clear();
        phase = Phase.DEALT;
        handLabel.setText("-");
        messageLabel.setText("Click cards to select them, then Discard. Or press Finish to keep your hand.");
        refreshCards();
        updateInfo();
        updateUi();
    }

    private void onDiscard() {
        game.discard(new ArrayList<>(selected));
        selected.clear();
        phase = Phase.DRAWN;
        messageLabel.setText("Cards replaced. Press Finish.");
        refreshCards();
        updateUi();
    }

    private void onFinish() {
        int payout = game.finishRound();
        HandType type = Evaluator.evaluate(game.getHand());
        selected.clear();
        phase = Phase.IDLE;
        handLabel.setText(type.name().replace('_', ' '));
        messageLabel.setText(payout > 0
                ? "You won " + payout + " credits. Press Start for a new round."
                : "No win. Press Start for a new round.");
        refreshCards();
        updateInfo();
        updateUi();
    }

    private void sortHand(boolean byRank) {
        List<Deck.Card> before = game.getHand();
        List<Deck.Card> keep = new ArrayList<>();
        for(int i : selected) keep.add(before.get(i));
        if (byRank) game.sortHandByRank();
        else game.sortHandBySuit();

        List<Deck.Card> after = game.getHand();
        selected.clear();
        for(Deck.Card c : keep) selected.add(after.indexOf(c));
        refreshCards();
    }

    // ---------- Cards ----------

    private StackPane createSlot(int index) {
        StackPane slot = new StackPane();
        slot.setPrefSize(CARD_W + 10, CARD_H + 10);
        slot.setMinSize(CARD_W + 10, CARD_H + 10);
        slot.setMaxSize(CARD_W + 10, CARD_H + 10);
        slot.setStyle("-fx-border-color: white; -fx-border-width: 2; -fx-border-radius: 12;");
        slot.setOnMouseClicked(e -> toggleSelect(index));
        return slot;
    }

    private void toggleSelect(int index) {
        if (phase != Phase.DEALT) return;
        if (!selected.remove(index)) selected.add(index);
        refreshCards();
    }

    private void refreshCards() {
        List<Deck.Card> hand = game.getHand();
        for (int i = 0; i < slots.size(); i++) {
            StackPane slot = slots.get(i);
            slot.getChildren().clear();
            if (i < hand.size()) {
                boolean sel = selected.contains(i);
                Node card = createCardNode(hand.get(i), sel);
                card.setTranslateY(sel ? -20 : 0);
                slot.getChildren().add(card);
            }
        }
    }

    private VBox createCardNode(Deck.Card card, boolean isSelected) {
        boolean red = card.suit() == Deck.Suit.HEARTS || card.suit() == Deck.Suit.DIAMONDS;
        Color color = red ? Color.web("#c62828") : Color.web("#212121");

        Label rank = new Label(rankText(card.rank()));
        rank.setFont(Font.font("System", FontWeight.BOLD, 26));
        rank.setTextFill(color);
        Label suit = new Label(suitSymbol(card.suit()));
        suit.setFont(Font.font("System", 52));
        suit.setTextFill(color);

        VBox box = new VBox(2, rank, suit);
        box.setAlignment(Pos.CENTER);
        box.setPrefSize(CARD_W, CARD_H);
        box.setMinSize(CARD_W, CARD_H);
        box.setMaxSize(CARD_W, CARD_H);
        box.setStyle("-fx-background-color: white; -fx-background-radius: 10;"
                + "-fx-border-radius: 10; -fx-border-width: 3;"
                + "-fx-border-color: " + (isSelected ? "#ffd600" : "#9e9e9e") + ";");
        return box;
    }

    private static String rankText(Deck.Value v) {
        return switch (v) {
            case TWO -> "2";
            case THREE -> "3";
            case FOUR -> "4";
            case FIVE -> "5";
            case SIX -> "6";
            case SEVEN -> "7";
            case EIGHT -> "8";
            case NINE -> "9";
            case TEN -> "10";
            case JACK -> "J";
            case QUEEN -> "Q";
            case KING -> "K";
            case ACE -> "A";
        };
    }

    private static String suitSymbol(Deck.Suit s) {
        return switch (s) {
            case HEARTS -> "\u2665";
            case DIAMONDS -> "\u2666";
            case CLUBS -> "\u2663";
            case SPADES -> "\u2660";
        };
    }

    // ---------- UI state ----------

    private void updateInfo() {
        creditLabel.setText(String.valueOf(game.getCredit()));
        betLabel.setText(String.valueOf(game.getBet()));
    }

    private void updateUi() {
        betSpinner.setDisable(phase != Phase.IDLE);
        setBetBtn.setDisable(phase != Phase.IDLE);
        startBtn.setDisable(phase != Phase.IDLE);
        discardBtn.setDisable(phase != Phase.DEALT);
        finishBtn.setDisable(phase == Phase.IDLE);
        boolean hasCards = !game.getHand().isEmpty();
        sortRankBtn.setDisable(!hasCards);
        sortSuitBtn.setDisable(!hasCards);
    }

    private static Label title(String text) {
        Label l = new Label(text.toUpperCase());
        l.setTextFill(Color.web("#9e9e9e"));
        l.setFont(Font.font("System", FontWeight.BOLD, 12));
        return l;
    }

    public static void main(String[] args) {
        launch();
    }
}